package com.re.ss10.runner;

import com.re.ss10.dto.TransferRequest;
import com.re.ss10.service.TransferService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Runner giả lập 2 giao dịch chuyển tiền để minh họa trace tập trung.
 */
@Component
public class TransferRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(TransferRunner.class);

    private final TransferService transferService;

    public TransferRunner(TransferService transferService) {
        this.transferService = transferService;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("=== Bắt đầu giả lập giao dịch chuyển tiền (PII Masked) ===");

        // Cùng một session, 2 giao dịch liên tiếp -> truy vết tập trung
        String sessionId = "sess-20260825-01";

        transferService.processTransfer(new TransferRequest(
                "Nguyễn Văn An", "1023456789123456", 1_500_000, sessionId));

        transferService.processTransfer(new TransferRequest(
                "Trần Thị Bình", "1098765432109876", 750_000, sessionId));

        log.info("=== Hoàn tất giả lập 2 giao dịch, kiểm tra Langfuse Dashboard (localhost:3000) ===");
    }
}