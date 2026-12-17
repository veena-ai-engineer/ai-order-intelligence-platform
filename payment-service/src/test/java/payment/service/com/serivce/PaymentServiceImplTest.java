package payment.service.com.serivce;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import payment.service.com.dto.PaymentRequest;
import payment.service.com.dto.PaymentResponse;
import payment.service.com.entity.Payment;
import payment.service.com.repository.PaymentRepository;
import payment.service.com.util.PaymentStatus;

import java.math.BigDecimal;
import java.util.Optional;


@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {
    @Mock
    private PaymentRepository paymentRepository;
    @InjectMocks
    private PaymentServiceImpl paymentService;

    @Test
    public void processPayment_test(){
        Payment payment = Payment.builder().id(101L).status(PaymentStatus.PENDING).amount(BigDecimal.ONE).orderId(10L).build();
        Mockito.when(paymentRepository.findByOrderId(10L)).thenReturn(Optional.empty());
        Mockito.when(paymentRepository.save(Mockito.any(Payment.class)))
                .thenReturn(payment);

        PaymentResponse paymentResponse = paymentService.processPayment(PaymentRequest.builder().orderId(10L).amount(BigDecimal.ONE).build());
        Assertions.assertEquals(BigDecimal.ONE, paymentResponse.getAmount());

        Mockito.verify(paymentRepository, Mockito.times(1))
                .save(Mockito.any(Payment.class));

    }

}