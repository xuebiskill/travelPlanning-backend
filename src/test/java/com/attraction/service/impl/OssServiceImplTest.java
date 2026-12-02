package com.attraction.service.impl;

import com.aliyun.oss.OSS;
import com.attraction.properties.OssProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;

class OssServiceImplTest {

    @SuppressWarnings("unchecked")
    private OssServiceImpl service(OssProperties properties) {
        ObjectProvider<OSS> provider = mock(ObjectProvider.class);
        return new OssServiceImpl(properties, provider);
    }

    @Test
    void shouldBuildEncodedCoverUrlFromPublicDomain() {
        OssProperties properties = new OssProperties();
        properties.setPublicDomain("https://cdn.example.com/");

        String url = service(properties).buildDestinationCoverUrl("北京");

        assertEquals("https://cdn.example.com/destination/%E5%8C%97%E4%BA%AC.jpg", url);
    }

    @Test
    void shouldBuildCoverUrlFromBucketAndEndpoint() {
        OssProperties properties = new OssProperties();
        properties.setEndpoint("https://oss-cn-hangzhou.aliyuncs.com/");
        properties.setBucketName("travel");

        String url = service(properties).buildDestinationCoverUrl("成都");

        assertEquals("https://travel.oss-cn-hangzhou.aliyuncs.com/destination/%E6%88%90%E9%83%BD.jpg", url);
    }

    @Test
    void shouldReturnNullWhenDomainMissing() {
        OssProperties properties = new OssProperties();

        assertNull(service(properties).buildDestinationCoverUrl("北京"));
    }

    @Test
    void shouldSanitizeIllegalCharacters() {
        OssProperties properties = new OssProperties();
        properties.setPublicDomain("https://cdn.example.com");

        String url = service(properties).buildDestinationCoverUrl(" 北京/朝阳:区 ");

        assertEquals("https://cdn.example.com/destination/%E5%8C%97%E4%BA%AC_%E6%9C%9D%E9%98%B3_%E5%8C%BA.jpg", url);
    }
}