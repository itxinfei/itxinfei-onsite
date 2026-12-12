/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：合同 PDF 下载响应（08 §5.30 B11 contract/pdf，MSS CDN 30min 有效期）。
 */
package com.itxinfei.onsite.modules.merchant.dto;

/**
 * 合同 PDF 下载响应（08 §5.30 B11：MSS CDN URL · 有效期 30min · 权限商户管理员+运营）。
 *
 * <p>M1 Mock 口径：无真实 MSS/CDN 通道（15 §8 拆分清单），返回签署时落库的
 * mock-mss:// 占位 URL；真实签名 URL 下发 = M2。
 *
 * @param pdfUrl    合同 PDF URL
 * @param expiresIn 有效期秒数（30min=1800，08 契约）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record ContractPdfResp(
        String pdfUrl,
        Integer expiresIn
) {
}
