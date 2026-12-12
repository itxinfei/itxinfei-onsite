/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端商户合同服务实现（08 §5.30 B11，M1 Mock 电子签/MSS）。
 */
package com.itxinfei.onsite.modules.merchant.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.modules.admin.api.AuditLogApi;
import com.itxinfei.onsite.modules.merchant.dto.ContractDetailResp;
import com.itxinfei.onsite.modules.merchant.dto.ContractDraftReq;
import com.itxinfei.onsite.modules.merchant.dto.ContractPdfResp;
import com.itxinfei.onsite.modules.merchant.dto.ContractVersionItem;
import com.itxinfei.onsite.modules.merchant.entity.Merchant;
import com.itxinfei.onsite.modules.merchant.entity.MerchantContract;
import com.itxinfei.onsite.modules.merchant.mapper.MerchantContractMapper;
import com.itxinfei.onsite.modules.merchant.mapper.MerchantMapper;
import com.itxinfei.onsite.modules.merchant.service.AdminContractService;
import com.itxinfei.onsite.modules.merchant.support.ContractPiiCipher;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RAtomicLong;
import org.redisson.api.RedissonClient;

import cn.dev33.satoken.stp.StpUtil;

/**
 * 运营端商户合同服务实现（08 §5.30 B11）。
 *
 * <p>M1 口径：
 * <ul>
 *   <li>电子签/MSS 无真实通道（15 §8）：sign 直接落 status=1 + mock-mss:// 占位 URL，
 *       真实电子签平台对接 = M2；</li>
 *   <li>甲方名称 M1 固定值（08 原文「甲方-心飞平台」），M2 走 sys_config 登记后切换；</li>
 *   <li>party_b_id_card M1 未采集（07 merchant 表无该列）为 null；party_b_phone 取
 *       merchant.mobile（07 一期明文口径）加密 + SHA-256 索引写入；</li>
 *   <li>合同编号 XF-CT-YYYYMMDD-NNN：Redis 当日原子序列（itxinfei-onsite: 前缀，10 §5）。</li>
 * </ul>
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Slf4j
@Service
public class AdminContractServiceImpl implements AdminContractService {

    /** 甲方名称（M1 固定值，08 §5.30 原文「甲方-心飞平台」；M2 走 sys_config）。 */
    private static final String PARTY_A_NAME = "心飞平台";

    /** M1 Mock 电子签 URL 前缀（无真实电子签/MSS 通道，15 §8）。 */
    private static final String MOCK_SIGNATURE_URL_PREFIX = "mock-mss://contract/";

    /** 合同编号当日序列 Redis key 前缀（itxinfei-onsite: 前缀，10 §5）。 */
    private static final String CONTRACT_NO_SEQ_KEY = "itxinfei-onsite:contract:no:";

    /** 平台抽佣默认快照（commission_tier_rule 一档 50%；运营未提交条款时取）。 */
    private static final BigDecimal DEFAULT_PLATFORM_RATE = new BigDecimal("0.50");

    /** 默认接单半径 KM（07 merchant_contract.radius_km 默认 5.0）。 */
    private static final BigDecimal DEFAULT_RADIUS_KM = new BigDecimal("5.0");

    /** 默认合同期限天数（08：首次签约=入驻通过日+1年）。 */
    private static final int DEFAULT_CONTRACT_DAYS = 365;

    /** 合同编号序列 TTL（小时）：跨日 key 自动回收。 */
    private static final int SEQ_TTL_HOURS = 48;

    /** PDF URL 有效期秒数（08：30min）。 */
    private static final int PDF_EXPIRES_SECONDS = 1800;

    /** 合同状态：0 草稿 / 1 生效 / 2 待续签 / 3 到期 / 4 解约（07 merchant_contract.status）。 */
    private static final int STATUS_DRAFT = 0;
    private static final int STATUS_ACTIVE = 1;
    private static final int STATUS_RENEWAL = 2;
    private static final int STATUS_EXPIRED = 3;

    private final MerchantContractMapper contractMapper;
    private final MerchantMapper merchantMapper;
    private final ContractPiiCipher piiCipher;
    private final AuditLogApi auditLogApi;
    private final RedissonClient redissonClient;

    public AdminContractServiceImpl(MerchantContractMapper contractMapper, MerchantMapper merchantMapper,
                                    ContractPiiCipher piiCipher, AuditLogApi auditLogApi,
                                    RedissonClient redissonClient) {
        this.contractMapper = contractMapper;
        this.merchantMapper = merchantMapper;
        this.piiCipher = piiCipher;
        this.auditLogApi = auditLogApi;
        this.redissonClient = redissonClient;
    }

    @Override
    public ContractDetailResp detail(Long merchantId) {
        MerchantContract contract = latest(merchantId);
        if (contract == null) {
            throw new ParamException("商户合同不存在");
        }
        return toDetail(contract);
    }

    @Override
    public ContractDetailResp draft(Long merchantId, ContractDraftReq req) {
        Merchant merchant = requireMerchant(merchantId);

        // 幂等：已有草稿直接返回（每商户唯一草稿；续签=生效后再出新版本草稿）
        MerchantContract existing = contractMapper.selectOne(new LambdaQueryWrapper<MerchantContract>()
                .eq(MerchantContract::getMerchantId, merchantId)
                .eq(MerchantContract::getStatus, STATUS_DRAFT)
                .last("LIMIT 1"));
        if (existing != null) {
            return toDetail(existing);
        }

        int nextVersion = nextVersion(merchantId);
        String contractNo = generateContractNo();
        ContractDraftReq terms = req == null
                ? new ContractDraftReq(null, null, null, null, null, null) : req;
        LocalDateTime now = LocalDateTime.now();
        int days = terms.contractDays() == null || terms.contractDays() <= 0
                ? DEFAULT_CONTRACT_DAYS : terms.contractDays();

        MerchantContract contract = new MerchantContract();
        contract.setMerchantId(merchantId);
        contract.setContractNo(contractNo);
        contract.setContractVersion(nextVersion);
        contract.setPartyAName(PARTY_A_NAME);
        contract.setPartyBName(merchant.getMerchantName());
        // PII 加密写入（07 §3）：merchant.mobile 一期明文（07 口径）→ AES-256 密文 + SHA-256 索引
        if (merchant.getMobile() != null && !merchant.getMobile().isBlank()) {
            contract.setPartyBPhone(piiCipher.encrypt(merchant.getMobile()));
            contract.setPartyBPhoneHash(piiCipher.sha256Hex(merchant.getMobile()));
        }
        // party_b_id_card：M1 未采集（07 merchant 表无该列），null
        contract.setPlatformRateSnapshot(terms.platformRate() == null
                ? DEFAULT_PLATFORM_RATE : terms.platformRate());
        contract.setTravelFeeBearer(terms.travelFeeBearer() == null ? 0 : terms.travelFeeBearer());
        contract.setCouponSubsidyBearer(terms.couponSubsidyBearer() == null ? 0 : terms.couponSubsidyBearer());
        contract.setPlatformSubsidyBearer(terms.platformSubsidyBearer() == null ? 0 : terms.platformSubsidyBearer());
        contract.setRadiusKm(terms.radiusKm() == null ? DEFAULT_RADIUS_KM : terms.radiusKm());
        contract.setContractStartAt(now);
        contract.setContractEndAt(now.plusDays(days));
        contract.setStatus(STATUS_DRAFT);
        contractMapper.insert(contract);

        auditLogApi.record("contract.draft", "merchant_contract", contractNo,
                Map.of("merchantId", String.valueOf(merchantId), "version", String.valueOf(nextVersion)));
        return toDetail(contract);
    }

    @Override
    public ContractDetailResp sign(Long merchantId) {
        MerchantContract draft = contractMapper.selectOne(new LambdaQueryWrapper<MerchantContract>()
                .eq(MerchantContract::getMerchantId, merchantId)
                .eq(MerchantContract::getStatus, STATUS_DRAFT)
                .last("LIMIT 1"));
        if (draft == null) {
            throw new ParamException("不存在草稿合同，请先生成草稿");
        }
        // M1 Mock 电子签（15 §8：真实电子签平台 = M2）：双方签署完成 → status=1 + 快照 URL
        draft.setStatus(STATUS_ACTIVE);
        draft.setSignatureUrl(MOCK_SIGNATURE_URL_PREFIX + draft.getContractNo() + ".pdf");
        draft.setSignatureTime(LocalDateTime.now());
        draft.setSignedBy(StpUtil.getLoginIdAsString());
        contractMapper.updateById(draft);

        auditLogApi.record("contract.sign", "merchant_contract", draft.getContractNo(),
                Map.of("merchantId", String.valueOf(merchantId),
                        "version", String.valueOf(draft.getContractVersion())));
        log.info("[Contract] M1 Mock 电子签完成 merchantId={} contractNo={}", merchantId, draft.getContractNo());
        return toDetail(draft);
    }

    @Override
    public ContractPdfResp pdf(Long merchantId) {
        MerchantContract contract = latest(merchantId);
        // 已签署（生效/待续签/到期）合同可下载；草稿/解约/无合同拒绝
        if (contract == null || contract.getStatus() == null
                || contract.getStatus() < STATUS_ACTIVE || contract.getStatus() > STATUS_EXPIRED
                || contract.getSignatureUrl() == null) {
            throw new ParamException("合同未签署或已解约，无法下载 PDF");
        }
        return new ContractPdfResp(contract.getSignatureUrl(), PDF_EXPIRES_SECONDS);
    }

    @Override
    public List<ContractVersionItem> versions(Long merchantId) {
        requireMerchant(merchantId);
        List<MerchantContract> list = contractMapper.selectList(new LambdaQueryWrapper<MerchantContract>()
                .eq(MerchantContract::getMerchantId, merchantId)
                .orderByDesc(MerchantContract::getContractVersion));
        return list.stream()
                .map(c -> new ContractVersionItem(c.getContractNo(), c.getContractVersion(), c.getStatus(),
                        c.getContractStartAt(), c.getContractEndAt(), c.getSignatureTime()))
                .toList();
    }

    // ===== 内部方法 =====

    private Merchant requireMerchant(Long merchantId) {
        Merchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null) {
            throw new ParamException("商户不存在");
        }
        return merchant;
    }

    private MerchantContract latest(Long merchantId) {
        return contractMapper.selectOne(new LambdaQueryWrapper<MerchantContract>()
                .eq(MerchantContract::getMerchantId, merchantId)
                .orderByDesc(MerchantContract::getContractVersion)
                .last("LIMIT 1"));
    }

    private int nextVersion(Long merchantId) {
        MerchantContract max = contractMapper.selectOne(new LambdaQueryWrapper<MerchantContract>()
                .eq(MerchantContract::getMerchantId, merchantId)
                .orderByDesc(MerchantContract::getContractVersion)
                .last("LIMIT 1"));
        return max == null || max.getContractVersion() == null ? 1 : max.getContractVersion() + 1;
    }

    /** 合同编号生成：XF-CT-YYYYMMDD-NNN（08 §5.30；Redis 当日原子序列）。 */
    private String generateContractNo() {
        String date = LocalDateTime.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        RAtomicLong seq = redissonClient.getAtomicLong(CONTRACT_NO_SEQ_KEY + date);
        seq.expire(java.time.Duration.ofHours(SEQ_TTL_HOURS));
        long n = seq.incrementAndGet();
        return "XF-CT-" + date + "-" + String.format("%03d", n % 1000);
    }

    /** 实体 → 详情 DTO（PII 列不映射，19 数据分级）。 */
    private ContractDetailResp toDetail(MerchantContract c) {
        return new ContractDetailResp(String.valueOf(c.getId()), c.getContractNo(), c.getContractVersion(),
                c.getPartyAName(), c.getPartyBName(), c.getPlatformRateSnapshot(),
                c.getTravelFeeBearer(), c.getCouponSubsidyBearer(), c.getPlatformSubsidyBearer(),
                c.getRadiusKm(), c.getContractStartAt(), c.getContractEndAt(),
                c.getSignatureUrl(), c.getSignatureTime(), c.getSignedBy(), c.getStatus(),
                c.getTerminationReason(), c.getCreatedAt());
    }
}
