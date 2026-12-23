package payment.service.com.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import payment.service.com.dto.PaymentRequest;
import payment.service.com.dto.PaymentResponse;
import payment.service.com.serivce.PaymentService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/payments")
public class PaymentController {

    private PaymentService paymentService;

    @PostMapping
    public ResponseEntity<PaymentResponse> processPayment(@Valid @RequestBody PaymentRequest request){
      return  ResponseEntity.status(HttpStatus.CREATED).body(paymentService.processPayment(request));
    }

    @GetMapping("{/id}")
    public ResponseEntity<PaymentResponse> getPayment(@PathVariable("id") Long paymentId){
       return ResponseEntity.status(HttpStatus.OK).body(paymentService.getPayment(paymentId));
    }

    @PostMapping("{/id}/refund")
    public ResponseEntity<PaymentResponse> refundPayment(@PathVariable("id") Long paymentId){
       return ResponseEntity.status(HttpStatus.OK).body(paymentService.refundPayment(paymentId));
    }

}
