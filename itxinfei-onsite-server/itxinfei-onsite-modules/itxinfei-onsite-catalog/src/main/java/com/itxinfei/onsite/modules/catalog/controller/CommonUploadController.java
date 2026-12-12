/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：公共文件上传接口（08 §6.2 common/upload/image|video，M1 本地磁盘）。
 */
package com.itxinfei.onsite.modules.catalog.controller;

import java.util.Locale;
import java.util.Set;

import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.catalog.dto.UploadResp;
import com.itxinfei.onsite.modules.catalog.support.LocalFileStorage;
import cn.dev33.satoken.annotation.SaCheckLogin;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.annotation.MultipartConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 公共文件上传接口（08 §6.2：图片/视频上传，返回 URL）。
 *
 * <p>M1 口径：本地磁盘落盘（LocalFileStorage）+ /files/** 静态映射；
 * M2 切 MinIO/CDN（11 Week3），URL 出参口径不变。
 * 需登录态（上传为用户行为，防匿名滥用）；大小/格式为技术限制（非业务参数）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "公共-文件上传")
@RestController
@RequestMapping("/api/v1/common/upload")
@RequiredArgsConstructor
@MultipartConfig(maxFileSize = 104_857_600L, maxRequestSize = 104_857_600L)
public class CommonUploadController {

    /** 图片扩展名白名单（08 §6.2）。 */
    private static final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp", "gif");

    /** 视频扩展名白名单（08 §6.2）。 */
    private static final Set<String> VIDEO_EXTENSIONS = Set.of("mp4", "mov");

    /** 图片大小上限 5MB（技术限制）。 */
    private static final long IMAGE_MAX_BYTES = 5L * 1024 * 1024;

    /** 视频大小上限 100MB（技术限制，与 @MultipartConfig 一致）。 */
    private static final long VIDEO_MAX_BYTES = 104_857_600L;

    private final LocalFileStorage localFileStorage;

    /** 图片上传（返回 URL，08 §6.2；M1 本地磁盘，M2 CDN）。 */
    @PostMapping("/image")
    @SaCheckLogin
    public R<UploadResp> uploadImage(@RequestParam("file") MultipartFile file) {
        return R.ok(new UploadResp(store(file, IMAGE_EXTENSIONS, IMAGE_MAX_BYTES, "图片")));
    }

    /** 视频上传（返回 URL，08 §6.2；M1 本地磁盘，M2 CDN）。 */
    @PostMapping("/video")
    @SaCheckLogin
    public R<UploadResp> uploadVideo(@RequestParam("file") MultipartFile file) {
        return R.ok(new UploadResp(store(file, VIDEO_EXTENSIONS, VIDEO_MAX_BYTES, "视频")));
    }

    private String store(MultipartFile file, Set<String> allowedExtensions, long maxBytes, String kind) {
        if (file == null || file.isEmpty()) {
            throw new ParamException(kind + "文件不能为空");
        }
        if (file.getSize() > maxBytes) {
            throw new ParamException(kind + "文件大小超过上限");
        }
        String ext = extensionOf(file.getOriginalFilename());
        if (ext == null || !allowedExtensions.contains(ext)) {
            throw new ParamException("不支持的" + kind + "格式");
        }
        return localFileStorage.store(ext, file);
    }

    /** 扩展名（小写）；无扩展名返回 null。 */
    private String extensionOf(String filename) {
        if (filename == null) {
            return null;
        }
        int dot = filename.lastIndexOf('.');
        return dot < 0 || dot == filename.length() - 1
                ? null
                : filename.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
