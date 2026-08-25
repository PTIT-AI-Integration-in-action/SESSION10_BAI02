package com.re.ss10.service;

import com.re.ss10.dto.TransferRequest;
import com.re.ss10.security.PiiMasker;
import io.langfuse.client.LangfuseClient;
import io.langfuse.client.model.Trace;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * TransferService sau khi refactor:
 * 1. Không hardcode key (đã chuyển sang LangfuseProperties + application.yml).
 * 2. PII Masking input/output trước khi gửi Langfuse.
 * 3. Trace chứa đầy đủ sessionId và userId để truy vết giao dịch tập trung.
 */
@Service
public class TransferService {

    private static final Logger log = LoggerFactory.getLogger(TransferService.class);

    private final LangfuseClient langfuseClient;
    private final PiiMasker piiMasker;

    public TransferService(LangfuseClient langfuseClient, PiiMasker piiMasker) {
        this.langfuseClient = langfuseClient;
        this.piiMasker = piiMasker;
    }

    /**
     * Xử lý giao dịch chuyển tiền có trace với định danh tập trung.
     * Nếu client không truyền sessionId thì sinh mới tại đây.
     */
    public void processTransfer(TransferRequest request) {
        String sessionId = (request.sessionId() == null || request.sessionId().isBlank())
                ? UUID.randomUUID().toString()
                : request.sessionId();

        String traceId = UUID.randomUUID().toString();
        String userId = "user-" + request.user(); // userId tập trung từ người dùng đăng nhập hệ thống

        // Mã hóa dữ liệu trước khi đi vào telemetry
        String maskedInput = piiMasker.mask(
                "Khách hàng " + request.user() + " chuyển tiền cho tài khoản "
                        + request.toAccount() + " số tiền " + request.amount() + " VND");
        String maskedOutput = piiMasker.mask(
                "Giao dịch chuyển khoản " + request.amount() + " VND từ "
                        + request.user() + " sang tài khoản " + request.toAccount() + " thành công");

        log.info("Processing transfer for user={} account={} amount={} sessionId={}",
                request.user(), piiMasker.maskAccount(request.toAccount()), request.amount(), sessionId);

        // Trace với đầy đủ sessionId + userId + dữ liệu đã mask
        Trace trace = langfuseClient.trace(new Trace()
                .name("bank-transfer")
                .traceId(traceId)
                .sessionId(sessionId)
                .userId(userId)
                .input(maskedInput));

        trace.output(maskedOutput);

        log.info("Đã trace lên Langfuse traceId={} (input/output đã mask PII)", traceId);
    }
}