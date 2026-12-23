package payment.service.com.serivce;

import payment.service.com.dto.PaymentRequest;
import payment.service.com.dto.PaymentResponse;

public interface PaymentService {
    PaymentResponse processPayment(PaymentRequest request);
    PaymentResponse getPayment(Long paymentId);
    PaymentResponse refundPayment(Long paymentId);
}
