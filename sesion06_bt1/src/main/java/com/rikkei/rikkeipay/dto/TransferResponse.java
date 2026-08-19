package com.rikkei.rikkeipay.dto;

/**
 * Record đại diện cho kết quả giao dịch chuyển khoản từ Core Banking.
 *
 * @param transactionId Mã giao dịch duy nhất (UUID / Transaction Reference)
 * @param status Trạng thái giao dịch (SUCCESS hoặc FAILED)
 * @param message Thông báo chi tiết kết quả giao dịch
 */
public record TransferResponse(
    String transactionId,
    String status,
    String message
) {
    public static TransferResponse success(String transactionId, String message) {
        return new TransferResponse(transactionId, "SUCCESS", message);
    }

    public static TransferResponse failed(String transactionId, String message) {
        return new TransferResponse(transactionId, "FAILED", message);
    }
}
