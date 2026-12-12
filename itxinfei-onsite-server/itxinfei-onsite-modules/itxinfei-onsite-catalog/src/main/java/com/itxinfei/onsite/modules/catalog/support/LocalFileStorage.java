/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：本地磁盘文件存储（M1 上传落盘，M2 切 MinIO/CDN）。
 */
package com.itxinfei.onsite.modules.catalog.support;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.error.SystemErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

/**
 * 本地磁盘文件存储（M1 口径，08 §6.2 文件上传）。
 *
 * <p>落盘目录 {@code itxinfei-onsite.upload.dir}（默认 ~/itxinfei-onsite-upload），按 {@code yyyyMM} 分目录、
 * UUID 文件名防碰撞；访问经 /files/** 静态映射（LocalUploadWebConfig）。
 * M2 切 MinIO/CDN（11 Week3），本类替换为 OSS 实现，URL 口径不变。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Slf4j
@Component
public class LocalFileStorage {

    /** 上传目录（M1 本地磁盘；M2 切 MinIO/CDN，11 Week3）。 */
    @Value("${itxinfei-onsite.upload.dir:${user.home}/itxinfei-onsite-upload}")
    private String uploadDir;

    /**
     * 落盘文件，返回访问 URL（/files/{yyyyMM}/{uuid}.{ext}）。
     *
     * @param ext  扩展名（已校验白名单，小写）
     * @param file 上传文件
     * @return 访问 URL
     * @throws BusinessException 落盘失败（24 10017 OSS_UPLOAD_FAIL）
     */
    public String store(String ext, MultipartFile file) {
        try {
            String month = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
            String name = UUID.randomUUID().toString().replace("-", "") + "." + ext;
            Path target = Paths.get(uploadDir, month, name);
            Files.createDirectories(target.getParent());
            file.transferTo(target);
            return "/files/" + month + "/" + name;
        } catch (IOException e) {
            log.error("文件上传落盘失败", e);
            throw new BusinessException(SystemErrorCode.OSS_UPLOAD_FAIL);
        }
    }
}
