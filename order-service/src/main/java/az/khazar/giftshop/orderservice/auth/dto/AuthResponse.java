
package az.khazar.giftshop.orderservice.auth.dto;

public record AuthResponse(
        String token,
        String tokenType,
        String email,
        String role
) {
}
