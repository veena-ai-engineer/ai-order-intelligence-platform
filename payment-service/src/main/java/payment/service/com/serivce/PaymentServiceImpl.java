package payment.service.com.serivce;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import payment.service.com.dto.PaymentRequest;
import payment.service.com.dto.PaymentResponse;
import payment.service.com.entity.Payment;
import payment.service.com.repository.PaymentRepository;
import payment.service.com.util.PaymentStatus;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private PaymentRepository paymentRepository;

    @Override
    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        if(paymentRepository.findByOrderId(request.getOrderId()).isPresent()){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Payment already exists for this order");
        }
        Payment payment = Payment.builder().orderId(request.getOrderId())
                .amount(request.getAmount())
                .status(PaymentStatus.SUCCESS)
                .build();
        Payment savedPayment = paymentRepository.save(payment);
        return mapToResponse(savedPayment);
    }

    @Override
    @Transactional
    public PaymentResponse getPayment(Long paymentId) {
        Payment payment = paymentRepository.findByOrderId(paymentId).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Payment not found: " + paymentId));
        return mapToResponse(payment);
    }

    private PaymentResponse mapToResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .orderId(payment.getOrderId())
                .amount(payment.getAmount())
                .status(payment.getStatus())
                .build();
    }

    @Override
    @Transactional
    public PaymentResponse refundPayment(Long paymentId) {
       Payment payment =  paymentRepository.findById(paymentId).orElseThrow(
            ()-> new ResponseStatusException(HttpStatus.NOT_FOUND,
                " payment not found : " + paymentId
            ));

            if(payment.getStatus() != PaymentStatus.SUCCESS){
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                "Refund not allowed for payment status: " 
                + payment.getStatus());
            }
            payment.setStatus(PaymentStatus.SUCCESS);
            Payment savedPayment = paymentRepository.save(payment);
            return  mapToResponse(savedPayment);
    }
}
