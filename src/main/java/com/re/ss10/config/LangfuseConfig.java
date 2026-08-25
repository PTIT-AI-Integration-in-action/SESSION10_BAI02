package com.re.ss10.config;

import com.re.ss10.security.PiiMasker;
import io.langfuse.client.LangfuseClient;
import io.langfuse.client.config.LangfuseClientConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.net.URI;

/**
 * Cấu hình LangfuseClient tái sử dụng credentials từ LangfuseProperties.
 * Không hardcode bất kỳ key nào ở đây.
 */
@Configuration
public class LangfuseConfig {

    @Bean
    public LangfuseClient langfuseClient(LangfuseProperties langfuseProperties) {
        // Vô hiệu hóa telemetry khi chưa có môi trường thật (tránh lỗi khởi động)
        System.setProperty("LF_TRACE_ENABLED", "false");

        LangfuseClientConfig config = new LangfuseClientConfig(
                langfuseProperties.getPublicKey(),
                langfuseProperties.getSecretKey(),
                URI.create(langfuseProperties.getHost())
        );

        return new LangfuseClient(config);
    }

    @Bean
    public PiiMasker piiMasker() {
        return new PiiMasker();
    }
}