/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：审计留痕跨模块契约（AuditLogApi，B11 合同/B12 资质豁免）。
 */
package com.itxinfei.onsite.modules.admin.api;

/**
 * 审计留痕跨模块契约（07 audit_log；B11 合同 draft/sign、B12 资质豁免，08 §5.30/§5.4）。
 *
 * <p>操作人/IP/UA 由实现侧自动取当前 admin 登录态与请求上下文，调用方不传；
 * requestBody 须由调用方脱敏（禁含密码/明文 PII，13 安全红线）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface AuditLogApi {

    /**
     * 异步留痕（线程池写 audit_log，连续失败落本地补偿文件＋告警，O-39①/40010）。
     *
     * @param action     动作标识（如 contract.draft / contract.sign / qualification.exempt）
     * @param targetType 目标类型（如 merchant_contract / therapist_qualification）
     * @param targetId   目标 ID（合同编号 / 技师ID:资质类型）
     * @param requestBody 脱敏请求摘要（Map/对象，禁含密码/明文 PII）
     */
    void record(String action, String targetType, String targetId, Object requestBody);
}
