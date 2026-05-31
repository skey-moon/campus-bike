package com.campusbike.payment;

import com.campusbike.common.api.ApiResponse;
import com.campusbike.common.auth.AuthGuards;
import com.campusbike.user.User;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentService paymentService;

    @GetMapping("/wechat-params")
    public ApiResponse<Map<String, String>> wechatParams(@RequestParam Long orderId, @RequestParam BigDecimal amount) {
        AuthGuards.requireUser();
        return ApiResponse.ok(paymentService.generateWeChatParams(orderId, amount));
    }

    @PostMapping
    public ApiResponse<PaymentDto> create(@Valid @RequestBody CreatePaymentRequest req) {
        User current = AuthGuards.requireUser();
        Payment payment = paymentService.create(req.getOrderId(), current.getId(), req.getAmount(), req.getPaymentMethod());
        PaymentDto dto = PaymentDto.from(payment);
        if (payment.getPaymentMethod() == PaymentMethod.WECHAT) {
            dto.setWechatParams(paymentService.generateWeChatParams(req.getOrderId(), req.getAmount()));
        }
        return ApiResponse.ok(dto);
    }

    @PostMapping("/confirm-wechat")
    public ApiResponse<PaymentDto> confirmWeChat(@Valid @RequestBody ConfirmWeChatRequest req) {
        AuthGuards.requireUser();
        Payment payment = paymentService.confirmWeChatSuccess(req.getOrderId(), req.getTransactionId());
        return ApiResponse.ok(PaymentDto.from(payment));
    }

    @Data
    public static class CreatePaymentRequest {
        @NotNull
        private Long orderId;
        @NotNull
        private BigDecimal amount;
        @NotNull
        private PaymentMethod paymentMethod;
    }

    @Data
    public static class ConfirmWeChatRequest {
        @NotNull
        private Long orderId;
        @NotNull
        private String transactionId;
    }
}
