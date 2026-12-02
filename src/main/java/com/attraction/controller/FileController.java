package com.attraction.controller;

import com.attraction.service.OssService;
import com.attraction.vo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传接口。
 * 上传成功后返回 OSS 公网地址，业务表由调用方自行决定是否保存。
 */
@RestController
@RequestMapping("/api/v1/files")
@Tag(name = "文件上传", description = "上传文件到 OSS 并返回公网地址")
@RequiredArgsConstructor
public class FileController {

    private final OssService ossService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "上传文件", description = "上传文件到 OSS，返回可直接访问的公网地址；"
            + "directory 可选，表示 OSS 目录，例如 destination，默认 misc")
    public Result<String> upload(
            @Parameter(description = "上传的文件")
            @RequestPart("file") MultipartFile file,
            @Parameter(description = "OSS 目录，例如 destination")
            @RequestParam(value = "directory", required = false) String directory) {
        return Result.success(ossService.upload(file, directory));
    }
}