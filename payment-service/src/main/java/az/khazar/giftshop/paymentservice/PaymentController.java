
package az.khazar.giftshop.paymentservice;

import az.khazar.giftshop.paymentservice.dto.ChargePaymentRequest;
import az.khazar.giftshop.paymentservice.dto.PaymentResponse;
import az.khazar.giftshop.paymentservice.service.PaymentService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> charge(
            @Valid @RequestBody ChargePaymentRequest request) {

        PaymentResponse response = paymentService.charge(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
    @PutMapping("/refund/{orderId}")
    public ResponseEntity<PaymentResponse> refund(
            @PathVariable Long orderId) {

        PaymentResponse response = paymentService.refund(orderId);

        return ResponseEntity.ok(response);
    }
}
