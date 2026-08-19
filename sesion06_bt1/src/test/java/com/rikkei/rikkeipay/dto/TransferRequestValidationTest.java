package com.rikkei.rikkeipay.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Kiểm thử Validation trên TransferRequest DTO")
class TransferRequestValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Should pass validation when all fields are valid")
    void testValidTransferRequest() {
        TransferRequest request = new TransferRequest(
                "ACC-123456",
                "0123456789",
                "VCB",
                new BigDecimal("50000.00"),
                "Chuyển tiền mua sắm"
        );

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        assertTrue(violations.isEmpty(), "TransferRequest hợp lệ không nên sinh ra vi phạm ràng buộc");
    }

    @Test
    @DisplayName("Should fail validation when amount is less than or equal to 10,000 VND")
    void testInvalidAmountLessThanOrEqual10000() {
        // Amount = 10,000 VND
        TransferRequest requestEqual = new TransferRequest(
                "ACC-123456",
                "0123456789",
                "MB",
                new BigDecimal("10000.00"),
                "Chuyển tiền 10k"
        );

        Set<ConstraintViolation<TransferRequest>> violationsEqual = validator.validate(requestEqual);
        assertFalse(violationsEqual.isEmpty(), "Số tiền = 10,000 VND phải bị từ chối");
        assertTrue(violationsEqual.stream().anyMatch(v -> v.getMessage().contains("phải lớn hơn 10,000 VND")));

        // Amount = 5,000 VND
        TransferRequest requestLess = new TransferRequest(
                "ACC-123456",
                "0123456789",
                "TCB",
                new BigDecimal("5000.00"),
                "Chuyển tiền 5k"
        );

        Set<ConstraintViolation<TransferRequest>> violationsLess = validator.validate(requestLess);
        assertFalse(violationsLess.isEmpty(), "Số tiền = 5,000 VND phải bị từ chối");
    }

    @Test
    @DisplayName("Should pass validation when amount is strictly greater than 10,000 VND")
    void testValidAmountGreaterThan10000() {
        TransferRequest request = new TransferRequest(
                "ACC-123456",
                "0123456789",
                "TCB",
                new BigDecimal("10000.01"),
                "Chuyển tiền 10,000.01 VND"
        );

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        assertTrue(violations.isEmpty(), "Số tiền 10,000.01 VND lớn hơn 10,000 VND nên hợp lệ");
    }

    @Test
    @DisplayName("Should fail validation when receiverAccountNumber is blank or contains letters")
    void testInvalidReceiverAccountNumber() {
        // Receiver account empty
        TransferRequest requestBlank = new TransferRequest(
                "ACC-123456",
                "",
                "VCB",
                new BigDecimal("20000.00"),
                "Chuyển tiền"
        );
        Set<ConstraintViolation<TransferRequest>> violationsBlank = validator.validate(requestBlank);
        assertFalse(violationsBlank.isEmpty(), "Số tài khoản người nhận trống phải bị từ chối");

        // Receiver account invalid format (alphabet characters)
        TransferRequest requestAlpha = new TransferRequest(
                "ACC-123456",
                "ABC1234567",
                "VCB",
                new BigDecimal("20000.00"),
                "Chuyển tiền"
        );
        Set<ConstraintViolation<TransferRequest>> violationsAlpha = validator.validate(requestAlpha);
        assertFalse(violationsAlpha.isEmpty(), "Số tài khoản người nhận chứa chữ cái phải bị từ chối");
    }

    @Test
    @DisplayName("Should fail validation when bankCode is not in allowed list")
    void testInvalidBankCode() {
        TransferRequest request = new TransferRequest(
                "ACC-123456",
                "0123456789",
                "INVALID_BANK",
                new BigDecimal("50000.00"),
                "Chuyển tiền ngân hàng không hỗ trợ"
        );

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        assertFalse(violations.isEmpty(), "Mã ngân hàng không thuộc danh sách phải bị từ chối");
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("bankCode")));
    }

    @Test
    @DisplayName("Should fail validation when senderAccountId or description is blank")
    void testBlankSenderOrDescription() {
        TransferRequest request = new TransferRequest(
                "  ",
                "0123456789",
                "ACB",
                new BigDecimal("50000.00"),
                "   "
        );

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        assertEquals(2, violations.size(), "Phải báo lỗi trống cho cả senderAccountId và description");
    }
}
