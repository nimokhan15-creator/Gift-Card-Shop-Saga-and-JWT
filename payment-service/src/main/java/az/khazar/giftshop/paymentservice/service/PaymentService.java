
package az.khazar.giftshop.paymentservice.service;

import az.khazar.giftshop.paymentservice.dto.ChargePaymentRequest;
import az.khazar.giftshop.paymentservice.dto.PaymentResponse;
import az.khazar.giftshop.paymentservice.entity.Payment;
import az.khazar.giftshop.paymentservice.exception.PaymentDeclinedException;
import az.khazar.giftshop.paymentservice.repository.PaymentRepository;
import az.khazar.giftshop.paymentservice.entity.PaymentStatus;

import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public PaymentResponse charge(ChargePaymentRequest request) {

            // Check if this order already has a payment
            var existingPayment =
                    paymentRepository.findByOrderId(request.orderId());

            if (existingPayment.isPresent()) {
                Payment payment = existingPayment.get();

                return new PaymentResponse(
                        payment.getId(),
                        payment.getStatus().name()
                );
            }

            // Reject payments above 1000 AZN
            if (request.amount().compareTo(
                    new java.math.BigDecimal("1000")) > 0) {

                throw new PaymentDeclinedException(
                        "Payment declined: amount exceeds 1000 AZN"
                );
            }

            // Create a new payment
            Payment payment = new Payment(
                    request.orderId(),
                    request.amount()
            );

            Payment savedPayment = paymentRepository.save(payment);
        // Simulate a slow payment response for the retry test
        if (request.amount().compareTo(
                new java.math.BigDecimal("777")) == 0) {

            try {
                Thread.sleep(3000);

            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new RuntimeException(
                        "Payment processing interrupted", exception
                );
            }
        }

            return new PaymentResponse(
                    savedPayment.getId(),
                    savedPayment.getStatus().name()
            );
        }
    public PaymentResponse refund(Long orderId) {

        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Payment not found for order: " + orderId)
                );

        if (payment.getStatus() == PaymentStatus.REFUNDED) {
            return new PaymentResponse(
                    payment.getId(),
                    payment.getStatus().name()
            );
        }

        payment.setStatus(PaymentStatus.REFUNDED);

        Payment refundedPayment = paymentRepository.save(payment);

        return new PaymentResponse(
                refundedPayment.getId(),
                refundedPayment.getStatus().name()
        );
    }
}
