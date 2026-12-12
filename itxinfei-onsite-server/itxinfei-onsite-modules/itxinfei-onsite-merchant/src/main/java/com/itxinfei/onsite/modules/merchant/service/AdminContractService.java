/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端商户合同服务（08 §5.30 B11 五接口）。
 */
package com.itxinfei.onsite.modules.merchant.service;

import java.util.List;

import com.itxinfei.onsite.modules.merchant.dto.ContractDetailResp;
import com.itxinfei.onsite.modules.merchant.dto.ContractDraftReq;
import com.itxinfei.onsite.modules.merchant.dto.ContractPdfResp;
import com.itxinfei.onsite.modules.merchant.dto.ContractVersionItem;

/**
 * 运营端商户合同服务（08 §5.30 B11：详情/草稿/电子签/PDF/版本历史）。
 *
 * <p>快照不可变原则（08 §5.30）：status=1 生效后条款修改走续签（新合同号 +
 * contract_version+1），原快照保留；M1 无真实电子签/MSS 通道（15 §8），
 * sign 为 Mock 落库（mock-mss:// 前缀 URL），draft/sign 均 audit_log 留痕。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface AdminContractService {

    /**
     * 商户合同详情（最新版本快照；PII 不出参）。
     *
     * @param merchantId 商户 ID
     * @return 合同详情
     */
    ContractDetailResp detail(Long merchantId);

    /**
     * 生成签约草稿（XF-CT-YYYYMMDD-NNN + PII 加密写入 + audit_log + status=0；
     * 已有草稿幂等返回）。
     *
     * @param merchantId 商户 ID
     * @param req        条款（可空走默认）
     * @return 草稿合同详情
     */
    ContractDetailResp draft(Long merchantId, ContractDraftReq req);

    /**
     * 发起电子签署（M1 Mock：草稿 → status=1 + signature_url mock + 签署时间；audit_log）。
     *
     * @param merchantId 商户 ID
     * @return 签署后合同详情
     */
    ContractDetailResp sign(Long merchantId);

    /**
     * 合同 PDF 下载（已签署合同返回 URL + 30min 有效期；未签署/解约拒绝）。
     *
     * @param merchantId 商户 ID
     * @return PDF URL 与有效期
     */
    ContractPdfResp pdf(Long merchantId);

    /**
     * 合同版本历史（全量版本快照，版本号降序，每版本不可变）。
     *
     * @param merchantId 商户 ID
     * @return 版本列表
     */
    List<ContractVersionItem> versions(Long merchantId);
}
