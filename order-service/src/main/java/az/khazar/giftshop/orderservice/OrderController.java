
package az.khazar.giftshop.orderservice;

import az.khazar.giftshop.orderservice.dto.CreateOrderRequest;
import az.khazar.giftshop.orderservice.dto.OrderResponse;
import az.khazar.giftshop.orderservice.service.OrderService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // CUSTOMER: Create an order
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            Principal principal,
            @RequestHeader("Authorization") String authorizationHeader) {

        OrderResponse response =
                orderService.createOrder(
                        request,
                        principal.getName(),
                        authorizationHeader
                );

        return ResponseEntity.ok(response);
    }

    // CUSTOMER: View their own orders
    @GetMapping("/my")
    public ResponseEntity<List<OrderResponse>> getMyOrders(
            Principal principal) {

        return ResponseEntity.ok(
                orderService.getCustomerOrders(principal.getName())
        );
    }

    // CUSTOMER: View one of their own orders
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getMyOrder(
            @PathVariable Long id,
            Principal principal) {

        return orderService.getCustomerOrder(id, principal.getName())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ADMIN: View all orders
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAllOrders() {

        return ResponseEntity.ok(orderService.getAllOrders());
    }
}
