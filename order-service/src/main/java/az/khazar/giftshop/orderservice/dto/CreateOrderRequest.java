
package az.khazar.giftshop.orderservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CreateOrderRequest(

        @NotBlank
        String giftCardName,

        @NotNull
        @Positive
        BigDecimal amount

) {}
