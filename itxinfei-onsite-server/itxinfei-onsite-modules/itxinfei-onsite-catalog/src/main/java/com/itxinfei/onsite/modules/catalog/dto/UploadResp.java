/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：文件上传响应（08 §6.2 common/upload/*，M1 本地磁盘）。
 */
package com.itxinfei.onsite.modules.catalog.dto;

/**
 * 文件上传响应（08 §6.2：返回 URL；M1 本地磁盘静态路径，M2 切 CDN/MinIO）。
 *
 * @param url 访问 URL（M1：/files/{yyyyMM}/{uuid}.{ext}）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record UploadResp(
        String url
) {
}
