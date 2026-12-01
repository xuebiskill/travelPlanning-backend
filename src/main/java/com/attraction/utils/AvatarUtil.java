package com.attraction.utils;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Iterator;
import java.util.Set;

public class AvatarUtil {
    private static final int MAX_DATA_URL_LENGTH = 500_000;
    private static final int MAX_IMAGE_BYTES = 350 * 1024;
    private static final int MAX_DIMENSION = 2048;

    private static final Set<String> ALLOWED_TYPES =
            Set.of("image/jpeg", "image/png", "image/webp");

    AvatarUtil() {
    }

    public static void validate(String avatar) {
        if (avatar == null || avatar.isBlank()) {
            return;
        }

        if (avatar.length() > MAX_DATA_URL_LENGTH) {
            throw new IllegalArgumentException("头像数据过大");
        }

        if (!avatar.startsWith("data:image/")) {
            throw new IllegalArgumentException("头像格式不正确");
        }

        int comma = avatar.indexOf(',');
        if (comma <= 0) {
            throw new IllegalArgumentException("头像格式不正确");
        }

        String meta = avatar.substring(5, comma);

        if (!meta.endsWith(";base64")) {
            throw new IllegalArgumentException("头像必须是 base64 格式");
        }

        String mime = meta.substring(0, meta.length() - ";base64".length());

        if (!ALLOWED_TYPES.contains(mime)) {
            throw new IllegalArgumentException("头像仅支持 JPG、PNG、WebP");
        }

        String base64 = avatar.substring(comma + 1);

        byte[] bytes;
        try {
            bytes = Base64.getDecoder().decode(base64);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("头像 base64 数据不合法");
        }

        if (bytes.length == 0 || bytes.length > MAX_IMAGE_BYTES) {
            throw new IllegalArgumentException("头像大小超出限制");
        }

        String actualType = detectType(bytes);

        if (!mime.equals(actualType)) {
            throw new IllegalArgumentException("头像扩展名与实际图片类型不一致");
        }

        // WebP ImageIO 默认不支持，只验证文件头
        if (!"image/webp".equals(actualType)) {
            validateDimension(bytes);
        }
    }

    private static String detectType(byte[] bytes) {
        if (bytes.length >= 3
                && (bytes[0] & 0xFF) == 0xFF
                && (bytes[1] & 0xFF) == 0xD8
                && (bytes[2] & 0xFF) == 0xFF) {
            return "image/jpeg";
        }

        if (bytes.length >= 8
                && (bytes[0] & 0xFF) == 0x89
                && bytes[1] == 0x50
                && bytes[2] == 0x4E
                && bytes[3] == 0x47
                && bytes[4] == 0x0D
                && bytes[5] == 0x0A
                && bytes[6] == 0x1A
                && bytes[7] == 0x0A) {
            return "image/png";
        }

        if (bytes.length >= 12
                && bytes[0] == 'R'
                && bytes[1] == 'I'
                && bytes[2] == 'F'
                && bytes[3] == 'F'
                && bytes[8] == 'W'
                && bytes[9] == 'E'
                && bytes[10] == 'B'
                && bytes[11] == 'P') {
            return "image/webp";
        }

        throw new IllegalArgumentException("头像不是有效的图片文件");
    }

    private static void validateDimension(byte[] bytes) {
        try (ImageInputStream input =
                     ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {

            if (input == null) {
                throw new IllegalArgumentException("头像图片解析失败");
            }

            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                throw new IllegalArgumentException("头像图片解析失败");
            }

            ImageReader reader = readers.next();
            try {
                reader.setInput(input, true, true);

                int width = reader.getWidth(0);
                int height = reader.getHeight(0);

                if (width <= 0 || height <= 0) {
                    throw new IllegalArgumentException("头像尺寸不合法");
                }

                if (width > MAX_DIMENSION || height > MAX_DIMENSION) {
                    throw new IllegalArgumentException("头像尺寸不能超过 2048x2048");
                }
            } finally {
                reader.dispose();
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("头像图片解析失败", e);
        }
    }
}
