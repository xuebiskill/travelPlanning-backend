package com.attraction.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 对象存储服务。
 */
public interface OssService {

    /**
     * 根据地名生成目的地封面地址。
     * 生成规则为 {public-domain 或 bucket.endpoint}/{destination-dir}/{地名}.jpg，
     * 图片由业务方稍后按该地址上传到 OSS；配置缺失时返回 null，不影响新建目的地。
     *
     * @param destinationName 目的地名称
     * @return 封面图公网地址，配置缺失时为 null
     */
    String buildDestinationCoverUrl(String destinationName);

    /**
     * 上传文件到 OSS。
     *
     * @param file      上传文件
     * @param directory 目标目录，如 destination；为空时落到 misc
     * @return 文件公网地址
     */
    String upload(MultipartFile file, String directory);
}