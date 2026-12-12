/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：本地上传静态资源映射（M1 本地磁盘 /files/**，M2 CDN 接管后移除）。
 */
package com.itxinfei.onsite.starter.web;

import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 本地上传静态资源映射（M1 口径，08 §6.2 文件上传）。
 *
 * <p>/files/** → {@code itxinfei-onsite.upload.dir}（默认 ~/itxinfei-onsite-upload，与 LocalFileStorage 落盘目录一致）；
 * 目录未存在时 Spring 404，属预期（尚无上传）。M2 切 MinIO/CDN 后本类移除（11 Week3）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Configuration
public class LocalUploadWebConfig implements WebMvcConfigurer {

    /** 上传目录（与 LocalFileStorage 同键，默认 ~/itxinfei-onsite-upload）。 */
    @Value("${itxinfei-onsite.upload.dir:${user.home}/itxinfei-onsite-upload}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = Paths.get(uploadDir).toUri().toString();
        if (!location.endsWith("/")) {
            location = location + "/";
        }
        registry.addResourceHandler("/files/**").addResourceLocations(location);
    }
}
