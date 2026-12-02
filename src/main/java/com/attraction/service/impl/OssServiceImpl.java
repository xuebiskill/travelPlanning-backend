package com.attraction.service.impl;

import com.aliyun.oss.OSS;
import com.attraction.constants.OssConstant;
import com.attraction.exception.BizException;
import com.attraction.properties.OssProperties;
import com.attraction.service.OssService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 阿里云 OSS 服务实现。
 * 封面地址按「目录 + 地名」生成，图片由业务方稍后上传到对应 key；
 * 上传接口则使用 UUID 做文件名，避免同名覆盖。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OssServiceImpl implements OssService {

    private static final DateTimeFormatter DATE_DIR = DateTimeFormatter.ofPattern("yyyy/MM/dd");
    private static final int MAX_NAME_LENGTH = 80;

    private final OssProperties properties;
    private final ObjectProvider<OSS> ossProvider;

    @Override
    public String buildDestinationCoverUrl(String destinationName) {
        if (!StringUtils.hasText(destinationName)) {
            return null;
        }
        String objectKey = normalizeDir(properties.getDestinationDir())
                + "/" + sanitizeFileName(destinationName)
                + normalizeSuffix(properties.getDestinationCoverSuffix());
        return publicUrl(objectKey);
    }

    @Override
    public String upload(MultipartFile file, String directory) {
        OSS oss = ossProvider.getIfAvailable();
        if (oss == null) {
            throw new BizException(OssConstant.NOT_ENABLED);
        }
        if (file == null || file.isEmpty()) {
            throw new BizException(OssConstant.FILE_EMPTY);
        }

        String originalName = StringUtils.hasText(file.getOriginalFilename())
                ? file.getOriginalFilename()
                : "file";
        String objectKey = normalizeDir(directory)
                + "/" + LocalDate.now().format(DATE_DIR)
                + "/" + UUID.randomUUID().toString().replace("-", "")
                + suffixOf(originalName);

        String url = publicUrl(objectKey);
        if (url == null) {
            throw new BizException(OssConstant.DOMAIN_MISSING);
        }

        try (InputStream inputStream = file.getInputStream()) {
            oss.putObject(properties.getBucketName(), objectKey, inputStream);
        } catch (IOException | RuntimeException e) {
            log.error("OSS 上传失败，objectKey={}，原因：{}", objectKey, e.getMessage());
            throw new BizException(OssConstant.UPLOAD_FAILED);
        }
        return url;
    }

    /** 拼接公网地址：优先自定义域名，其次 bucket.endpoint */
    private String publicUrl(String objectKey) {
        String encodedKey = encodePath(objectKey);
        String domain = normalizeDomain(properties.getPublicDomain());
        if (StringUtils.hasText(domain)) {
            return domain + "/" + encodedKey;
        }
        String endpoint = normalizeEndpoint(properties.getEndpoint());
        String bucket = properties.getBucketName();
        if (StringUtils.hasText(bucket) && StringUtils.hasText(endpoint)) {
            return "https://" + bucket + "." + endpoint + "/" + encodedKey;
        }
        return null;
    }

    /** 对路径中的每一段单独编码，保留 / 分隔符 */
    private String encodePath(String objectKey) {
        return Arrays.stream(objectKey.split("/"))
                .map(segment -> URLEncoder.encode(segment, StandardCharsets.UTF_8).replace("+", "%20"))
                .collect(Collectors.joining("/"));
    }

    private String normalizeDomain(String domain) {
        String value = domain == null ? "" : domain.trim();
        if (value.endsWith("/")) {
            value = value.substring(0, value.length() - 1);
        }
        if (!value.isEmpty() && !value.startsWith("http://") && !value.startsWith("https://")) {
            value = "https://" + value;
        }
        return value;
    }

    private String normalizeEndpoint(String endpoint) {
        String value = endpoint == null ? "" : endpoint.trim();
        if (value.startsWith("https://")) {
            value = value.substring("https://".length());
        } else if (value.startsWith("http://")) {
            value = value.substring("http://".length());
        }
        if (value.endsWith("/")) {
            value = value.substring(0, value.length() - 1);
        }
        return value;
    }

    private String normalizeDir(String directory) {
        String value = directory == null ? "" : directory.trim().replace("\\", "/");
        /* 丢掉空段、当前目录和上级目录，避免目录参数被用来做路径穿越 */
        String cleaned = Arrays.stream(value.split("/"))
                .filter(segment -> !segment.isEmpty() && !".".equals(segment) && !"..".equals(segment))
                .collect(Collectors.joining("/"));
        return cleaned.isEmpty() ? "misc" : cleaned;
    }

    /** 地名作为 OSS 文件名时，去掉路径分隔符和非法字符 */
    private String sanitizeFileName(String name) {
        String value = name.trim().replaceAll("[\\\\/:*?\"<>|\\s]+", "_");
        while (value.startsWith("_")) {
            value = value.substring(1);
        }
        while (value.endsWith("_")) {
            value = value.substring(0, value.length() - 1);
        }
        if (value.length() > MAX_NAME_LENGTH) {
            value = value.substring(0, MAX_NAME_LENGTH);
        }
        return value.isEmpty() ? "destination" : value;
    }

    private String normalizeSuffix(String suffix) {
        String value = suffix == null ? "" : suffix.trim().toLowerCase();
        if (value.isEmpty()) {
            return ".jpg";
        }
        return value.startsWith(".") ? value : "." + value;
    }

    private String suffixOf(String fileName) {
        int dot = fileName.lastIndexOf('.');
        if (dot < 0 || dot == fileName.length() - 1) {
            return "";
        }
        String suffix = fileName.substring(dot).toLowerCase();
        return suffix.length() <= 10 ? suffix : "";
    }
}