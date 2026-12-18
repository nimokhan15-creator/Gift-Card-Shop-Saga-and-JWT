
package az.khazar.giftshop.paymentservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record ChargePaymentRequest(

        @NotNull
        @Positive
        Long orderId,

        @NotNull
        @Positive
        BigDecimal amount

) {
}
