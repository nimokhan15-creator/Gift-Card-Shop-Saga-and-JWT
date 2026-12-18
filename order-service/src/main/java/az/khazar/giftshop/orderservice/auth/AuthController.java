
package az.khazar.giftshop.orderservice.auth;

import az.khazar.giftshop.orderservice.auth.dto.AuthResponse;
import az.khazar.giftshop.orderservice.auth.dto.LoginRequest;
import az.khazar.giftshop.orderservice.auth.dto.RegisterRequest;
import az.khazar.giftshop.orderservice.auth.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(
            @Valid @RequestBody RegisterRequest request
    ) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(
            @Valid @RequestBody LoginRequest request
    ) {
        return authService.login(request);
    }
}
