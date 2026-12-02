package com.attraction.config;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.attraction.properties.OssProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

/**
 * 阿里云 OSS 客户端配置。
 * app.oss.enabled=false 时不创建客户端，本地没有 OSS 凭据也能正常启动；
 * 需要上传文件或生成真实封面地址时再打开并补全配置。
 */
@Configuration
public class OssConfig {

    @Bean(destroyMethod = "shutdown")
    @ConditionalOnProperty(prefix = "app.oss", name = "enabled", havingValue = "true")
    public OSS ossClient(OssProperties properties) {
        if (!StringUtils.hasText(properties.getEndpoint())
                || !StringUtils.hasText(properties.getAccessKeyId())
                || !StringUtils.hasText(properties.getAccessKeySecret())
                || !StringUtils.hasText(properties.getBucketName())) {
            throw new IllegalStateException("OSS 配置不完整，请检查 app.oss.endpoint / access-key-id / "
                    + "access-key-secret / bucket-name");
        }
        /* 构造客户端时不会发起网络请求，首次调用上传接口才建立连接 */
        return new OSSClientBuilder().build(
                properties.getEndpoint(),
                properties.getAccessKeyId(),
                properties.getAccessKeySecret());
    }
}