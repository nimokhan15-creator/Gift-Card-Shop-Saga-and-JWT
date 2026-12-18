package az.khazar.giftshop.orderservice.dto;

import java.math.BigDecimal;

public record OrderResponse(
        Long orderId,
        String customerEmail,
        String giftCardName,
        BigDecimal amount,
        String status
) {}