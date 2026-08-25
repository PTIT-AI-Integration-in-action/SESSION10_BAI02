package com.re.ss10.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Cấu hình Langfuse đưa ra application.yml thay vì hardcode trong mã nguồn.
 * Sử dụng @ConfigurationProperties(prefix = "langfuse") để binding ràng buộc chặt.
 */
@ConfigurationProperties(prefix = "langfuse")
public class LangfuseProperties {

    private String publicKey;
    private String secretKey;
    private String host;
    private boolean enabled = true;

    public String getPublicKey() {
        return publicKey;
    }

    public void setPublicKey(String publicKey) {
        this.publicKey = publicKey;
    }

    public String getSecretKey() {
        return secretKey;
    }

    public void setSecretKey(String secretKey) {
        this.secretKey = secretKey;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}