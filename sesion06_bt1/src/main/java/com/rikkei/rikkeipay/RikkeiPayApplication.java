package com.rikkei.rikkeipay;

import com.rikkei.rikkeipay.dto.TransferRequest;
import com.rikkei.rikkeipay.dto.TransferResponse;
import com.rikkei.rikkeipay.service.TransferService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;

@SpringBootApplication
public class RikkeiPayApplication {

    private static final Logger log = LoggerFactory.getLogger(RikkeiPayApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(RikkeiPayApplication.class, args);
    }

    @Bean
    public CommandLineRunner runValidationDemo(TransferService transferService) {
        return args -> {
            log.info("==========================================================================");
            log.info("   RIKKEIPAY ASSISTANT - DEMO VALIDATION DTO GIAO DỊCH CHUYỂN KHOẢN   ");
            log.info("==========================================================================");

            // ------------------------------------------------------------------
            // TEST CASE 1: Request không hợp lệ (Vi phạm nhiều ràng buộc)
            // - Số tiền: 5,000 VND (Yêu cầu > 10,000 VND)
            // - STK nhận: "" (Trống)
            // - Mã ngân hàng: "XYZ" (Không nằm trong danh sách VCB, TCB, MB,...)
            // ------------------------------------------------------------------
            log.info("\n--- [TEST CASE 1] Gửi Request không hợp lệ (Lỗi số tiền, STK, mã ngân hàng) ---");
            TransferRequest invalidRequest1 = new TransferRequest(
                    "ACC-1001",
                    "", // STK trống
                    "XYZ", // Ngân hàng không thuộc danh sách
                    new BigDecimal("5000"), // < 10,000 VND
                    "Chuyển tiền cafe"
            );
            TransferResponse response1 = transferService.executeTransfer(invalidRequest1);
            log.info("Kết quả phản hồi Case 1: Status = {}, Message = {}\n", response1.status(), response1.message());

            // ------------------------------------------------------------------
            // TEST CASE 2: Request không hợp lệ (Số tiền = 10,000 VND - đúng ngưỡng nhưng không > 10,000 VND)
            // ------------------------------------------------------------------
            log.info("--- [TEST CASE 2] Gửi Request không hợp lệ (Số tiền đúng 10,000 VND, phải > 10,000 VND) ---");
            TransferRequest invalidRequest2 = new TransferRequest(
                    "ACC-1002",
                    "0987654321",
                    "TCB",
                    new BigDecimal("10000.00"), // Đúng 10,000 (Vi phạm vì inclusive = false)
                    "Chuyển khoản nạp điện thoại"
            );
            TransferResponse response2 = transferService.executeTransfer(invalidRequest2);
            log.info("Kết quả phản hồi Case 2: Status = {}, Message = {}\n", response2.status(), response2.message());

            // ------------------------------------------------------------------
            // TEST CASE 3: Request hợp lệ hoàn toàn
            // ------------------------------------------------------------------
            log.info("--- [TEST CASE 3] Gửi Request HỢP LỆ hoàn toàn ---");
            TransferRequest validRequest = new TransferRequest(
                    "ACC-1003",
                    "19034567890123",
                    "VCB",
                    new BigDecimal("500000.00"), // 500,000 VND (> 10,000)
                    "Thanh toán hợp đồng RikkeiPay"
            );
            TransferResponse response3 = transferService.executeTransfer(validRequest);
            log.info("Kết quả phản hồi Case 3: Status = {}, TransactionId = {}, Message = {}\n",
                    response3.status(), response3.transactionId(), response3.message());

            log.info("==========================================================================");
            log.info("                 HOÀN THÀNH KỊCH BẢN THỬ NGHIỆM VALIDATION                 ");
            log.info("==========================================================================");
        };
    }
}
