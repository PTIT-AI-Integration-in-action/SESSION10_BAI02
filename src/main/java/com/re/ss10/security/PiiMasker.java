package com.re.ss10.security;

import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Mặt nạ thông tin nhạy cảm (PII Masking) trước khi gửi telemetry sang Langfuse.
 * - Số tài khoản: giữ 4 ký tự cuối, thay phần đầu bằng dấu sao.
 * - Số tiền: giữ nguyên giá trị nhưng che tên người dùng.
 * - Tên người dùng: thay bằng mã định danh ẩn danh.
 */
@Component
public class PiiMasker {

    private static final Pattern ACCOUNT_NUMBER = Pattern.compile("\\d{8,}");
    private static final Pattern USER_NAME = Pattern.compile("\\b(Nguy\\u1ec5n|Tr\\u1ea7n|L\\u00ea|Ph\\u1ea1m|Ho\\u00e0ng|V\\u0169|\\u0110\\u1eb7ng)[a-zA-Z\\s]+\\b");

    public String maskAccount(String raw) {
        if (raw == null || raw.isBlank()) {
            return raw;
        }
        Matcher matcher = ACCOUNT_NUMBER.matcher(raw);
        return matcher.replaceAll(m -> {
            String num = m.group();
            return "****" + num.substring(num.length() - 4);
        });
    }

    public String maskUserName(String raw) {
        if (raw == null || raw.isBlank()) {
            return raw;
        }
        Matcher matcher = USER_NAME.matcher(raw);
        return matcher.replaceAll(m -> {
            String name = m.group();
            String masked = name.charAt(0) + "***";
            int spaceIndex = name.indexOf(' ');
            if (spaceIndex > 0) {
                masked = name.charAt(0) + "***" + name.substring(spaceIndex);
            }
            return masked;
        });
    }

    public String mask(String raw) {
        String masked = maskAccount(raw);
        return maskUserName(masked);
    }
}