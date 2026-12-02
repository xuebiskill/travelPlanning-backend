package com.attraction.constants;

/**
 * 对象存储模块文案。
 */
public final class OssConstant {

    /** OSS 未启用或客户端未初始化 */
    public static final String NOT_ENABLED = "对象存储未启用，请检查 app.oss 配置";

    /** 上传文件为空 */
    public static final String FILE_EMPTY = "上传文件不能为空";

    /** 上传失败 */
    public static final String UPLOAD_FAILED = "文件上传失败，请稍后重试";

    /** 公网域名未配置，无法生成访问地址 */
    public static final String DOMAIN_MISSING = "未配置 OSS 访问域名，无法生成文件地址";

    private OssConstant() {
    }
}