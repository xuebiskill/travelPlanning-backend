package com.attraction.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 阿里云 OSS 配置，对应 application-dev / application-pro.properties 里的 app.oss.*。
 * accessKeySecret 只从配置读取，任何日志都不允许打印。
 */
@Data
@Component
@ConfigurationProperties(prefix = "app.oss")
public class OssProperties {

    /** 总开关：关闭时不创建 OSS 客户端，上传接口会提示未启用 */
    private boolean enabled = false;

    /** OSS 访问域名，如 oss-cn-hangzhou.aliyuncs.com */
    private String endpoint;

    /** AccessKey ID */
    private String accessKeyId;

    /** AccessKey Secret */
    private String accessKeySecret;

    /** Bucket 名称 */
    private String bucketName;

    /** 自定义公网访问域名，如 https://cdn.example.com；留空则用 bucket.endpoint 拼接 */
    private String publicDomain;

    /** 目的地封面在 OSS 中的目录 */
    private String destinationDir = "destination";

    /** 目的地封面后缀，默认 .jpg */
    private String destinationCoverSuffix = ".jpg";
}