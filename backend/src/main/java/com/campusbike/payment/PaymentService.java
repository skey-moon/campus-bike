package com.campusbike.payment;

import com.campusbike.common.exception.ApiException;
import com.campusbike.order.Order;
import com.campusbike.order.OrderRepository;
import com.campusbike.order.PaymentStatus;
import com.campusbike.user.User;
import com.campusbike.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public Map<String, String> generateWeChatParams(Long orderId, BigDecimal amount) {
        String nonceStr = UUID.randomUUID().toString().replace("-", "");
        String timeStamp = String.valueOf(System.currentTimeMillis() / 1000);
        Map<String, String> params = new HashMap<>();
        params.put("appId", "wx1234567890abcdef");
        params.put("timeStamp", timeStamp);
        params.put("nonceStr", nonceStr);
        params.put("package", "prepay_id=wx" + System.currentTimeMillis());
        params.put("signType", "MD5");
        params.put("paySign", "mock_sign_" + nonceStr);
        return params;
    }

    @Transactional
    public Payment create(Long orderId, Long userId, BigDecimal amount, PaymentMethod method) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new ApiException("订单不存在"));
        if (!order.getUserId().equals(userId)) {
            throw new ApiException("无权支付该订单");
        }
        if (order.getCost() == null) {
            throw new ApiException("订单未结算");
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ApiException("支付金额不正确");
        }

        User user = userRepository.findById(userId).orElseThrow(() -> new ApiException("用户不存在"));

        Payment payment = new Payment();
        payment.setOrderId(orderId);
        payment.setUserId(userId);
        payment.setAmount(amount);
        payment.setPaymentMethod(method);
        payment.setCreatedAt(LocalDateTime.now());

        if (method == PaymentMethod.WALLET) {
            BigDecimal balance = user.getBalance() == null ? BigDecimal.ZERO : user.getBalance();
            if (balance.compareTo(amount) < 0) {
                throw new ApiException("余额不足，请先充值");
            }

            user.setBalance(balance.subtract(amount));
            userRepository.save(user);

            payment.setStatus(com.campusbike.payment.PaymentStatus.SUCCESS);
            Payment saved = paymentRepository.save(payment);

            order.setPaymentStatus(PaymentStatus.PAID);
            orderRepository.save(order);
            return saved;
        }

        // 只支持微信支付
        if (method != PaymentMethod.WECHAT) {
            throw new ApiException("仅支持微信支付");
        }

        payment.setStatus(com.campusbike.payment.PaymentStatus.PENDING);

        return paymentRepository.save(payment);
    }

    @Transactional
    public Payment confirmWeChatSuccess(Long orderId, String transactionId) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new ApiException("订单不存在"));
        Payment pending = paymentRepository.findByOrderId(orderId).stream()
                .filter(p -> p.getPaymentMethod() == PaymentMethod.WECHAT && p.getStatus() == com.campusbike.payment.PaymentStatus.PENDING)
                .findFirst()
                .orElseThrow(() -> new ApiException("未找到待处理的支付记录"));

        pending.setStatus(com.campusbike.payment.PaymentStatus.SUCCESS);
        pending.setTransactionId(transactionId);
        paymentRepository.save(pending);

        order.setPaymentStatus(PaymentStatus.PAID);
        orderRepository.save(order);
        return pending;
    }
}
