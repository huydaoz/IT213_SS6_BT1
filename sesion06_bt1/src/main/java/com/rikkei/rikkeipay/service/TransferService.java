package com.rikkei.rikkeipay.service;

import com.rikkei.rikkeipay.dto.TransferRequest;
import com.rikkei.rikkeipay.dto.TransferResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.UUID;

@Service
public class TransferService {

    private static final Logger log = LoggerFactory.getLogger(TransferService.class);

    private final Validator validator;

    public TransferService(Validator validator) {
        this.validator = validator;
    }

    /**
     * Xử lý giao dịch chuyển khoản với kiểm tra Validation trực tiếp.
     *
     * @param request TransferRequest từ người dùng
     * @return TransferResponse kết quả giao dịch
     */
    public TransferResponse executeTransfer(TransferRequest request) {
        log.info("==> Nhận yêu cầu giao dịch chuyển khoản từ senderAccountId: {}", request != null ? request.senderAccountId() : "NULL");

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        if (!violations.isEmpty()) {
            log.error("❌ GIAO DỊCH BỊ CHẶN BỞI HỆ THỐNG VALIDATION! Tìm thấy {} vi phạm:", violations.size());
            for (ConstraintViolation<TransferRequest> violation : violations) {
                log.error("    - Thuộc tính [{}]: giá trị thực tế [{}] -> Lỗi: {}",
                        violation.getPropertyPath(), violation.getInvalidValue(), violation.getMessage());
            }
            return TransferResponse.failed(
                    UUID.randomUUID().toString(),
                    "Giao dịch thất bại do dữ liệu đầu vào không hợp lệ. Số lỗi: " + violations.size()
            );
        }

        log.info("✅ Tất cả ràng buộc dữ liệu hợp lệ. Tiến hành thực hiện giao dịch chuyển khoản...");
        log.info("    -> Chuyển {} VND từ tài khoản {} tới STK {} tại ngân hàng {} với nội dung: '{}'",
                request.amount(), request.senderAccountId(), request.receiverAccountNumber(), request.bankCode(), request.description());

        String txId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return TransferResponse.success(txId, "Chuyển khoản thành công " + request.amount() + " VND tới STK " + request.receiverAccountNumber());
    }
}
