package com.xinfei.xfdj.modules.therapist.dto;

/**
 * 资质上传响应（08 §3.2）。
 *
 * @param qualificationId 资质记录 ID（雪花 ID 序列化为 String）
 * @param auditStatus     审核状态：0 待审核
 * @param therapistId     M1 过渡：首次上传自动创建草稿技师记录，返回其 ID；
 *                        前端须保存并于后续请求头 X-Therapist-Id 携带。
 *                        M2 接入 Sa-Token 后本字段移除。
 *
 * @author xfdj
 * @since 1.0.0
 */
public record QualificationUploadResp(
        String qualificationId,
        Integer auditStatus,
        Long therapistId
) {
}