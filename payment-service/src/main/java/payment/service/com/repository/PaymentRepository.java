package payment.service.com.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import payment.service.com.entity.Payment;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByOrderId(Long orderId);
}
