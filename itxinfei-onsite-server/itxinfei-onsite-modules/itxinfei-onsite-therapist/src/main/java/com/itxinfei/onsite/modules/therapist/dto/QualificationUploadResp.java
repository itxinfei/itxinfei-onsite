/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：资质上传响应（08 §3.2）。
 */
package com.itxinfei.onsite.modules.therapist.dto;

import tools.jackson.databind.annotation.JsonSerialize;
import tools.jackson.databind.ser.std.ToStringSerializer;

/**
 * 资质上传响应（08 §3.2）。
 *
 * @param qualificationId 资质记录 ID（雪花 ID 序列化为 String）
 * @param auditStatus     审核状态：0 待审核
 * @param therapistId     首次上传自动创建草稿技师记录时返回的技师 ID（String，10 §2）；
 *                        登录态建立后由会话携带（O-78 起不再走 X-Therapist-Id 请求头）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record QualificationUploadResp(
        String qualificationId,
        Integer auditStatus,
        @JsonSerialize(using = ToStringSerializer.class)
        Long therapistId
) {
}