package com.re.ss10.dto;

/**
 * DTO chứa thông tin giao dịch chuyển tiền từ client.
 * Không lưu sessionId ở đây, session và user được sinh tập trung tại service.
 */
public record TransferRequest(String user, String toAccount, double amount, String sessionId) {
}