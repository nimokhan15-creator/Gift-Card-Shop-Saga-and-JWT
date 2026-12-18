
package az.khazar.giftshop.orderservice.service;

import az.khazar.giftshop.orderservice.dto.CreateOrderRequest;
import az.khazar.giftshop.orderservice.dto.OrderResponse;
import az.khazar.giftshop.orderservice.entity.Order;
import az.khazar.giftshop.orderservice.entity.OrderStatus;
import az.khazar.giftshop.orderservice.repository.OrderRepository;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestClient restClient;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(Duration.ofSeconds(2));
        factory.setReadTimeout(Duration.ofSeconds(2));

        this.restClient = RestClient.builder()
                .requestFactory(factory)
                .build();
    }

    public OrderResponse createOrder(
            CreateOrderRequest request,
            String authenticatedEmail,
            String authorizationHeader) {

        // STEP 1: Create and save the order
        Order newOrder = new Order(
                authenticatedEmail,
                request.giftCardName(),
                request.amount()
        );

        final Order order = orderRepository.save(newOrder);

        // STEP 2: Charge payment with one retry
        boolean paymentSuccessful = false;

        for (int attempt = 1; attempt <= 2; attempt++) {

            try {
                restClient.post()
                        .uri("http://localhost:8082/api/payments")
                        .header("Authorization", authorizationHeader)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of(
                                "orderId", order.getId(),
                                "amount", order.getAmount()
                        ))
                        .retrieve()
                        .toBodilessEntity();

                paymentSuccessful = true;
                break;

            } catch (RestClientException exception) {

                // Retry only temporary connection/timeout failures
                if (!(exception instanceof ResourceAccessException)
                        || attempt == 2) {

                    order.setStatus(OrderStatus.FAILED);
                    orderRepository.save(order);

                    return convertToResponse(order);
                }

                System.out.println(
                        "Payment timeout. Retrying... Attempt " + (attempt + 1)
                );

                try {
                    Thread.sleep(1000);

                } catch (InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException(interruptedException);
                }
            }
        }

        // STEP 3: Payment successful
        order.setStatus(OrderStatus.PAYMENT_COMPLETED);
        orderRepository.save(order);

        // STEP 4: Send notification
        try {
            restClient.post()
                    .uri(uriBuilder -> uriBuilder
                            .scheme("http")
                            .host("localhost")
                            .port(8083)
                            .path("/api/notifications")
                            .queryParam("orderId", order.getId())
                            .queryParam("recipient", order.getCustomerEmail())
                            .build())
                    .header("Authorization", authorizationHeader)
                    .retrieve()
                    .toBodilessEntity();

            // STEP 5: Both operations successful
            order.setStatus(OrderStatus.COMPLETED);
            orderRepository.save(order);

        } catch (RestClientException exception) {

            // STEP 6: Notification failed, refund payment
            try {
                restClient.put()
                        .uri("http://localhost:8082/api/payments/refund/"
                                + order.getId())
                        .header("Authorization", authorizationHeader)
                        .retrieve()
                        .toBodilessEntity();

            } catch (RestClientException refundException) {

                System.err.println(
                        "Refund failed for order " + order.getId()
                );
            }

            // STEP 7: Mark order as failed
            order.setStatus(OrderStatus.FAILED);
            orderRepository.save(order);
        }

        return convertToResponse(order);
    }

    // Get all orders belonging to a specific customer
    public List<OrderResponse> getCustomerOrders(String email) {

        return orderRepository.findByCustomerEmail(email)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Get one order only if it belongs to the customer
    public Optional<OrderResponse> getCustomerOrder(
            Long orderId,
            String email
    ) {

        return orderRepository
                .findByIdAndCustomerEmail(orderId, email)
                .map(this::convertToResponse);
    }

    // ADMIN can retrieve all orders
    public List<OrderResponse> getAllOrders() {

        return orderRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    private OrderResponse convertToResponse(Order order) {

        return new OrderResponse(
                order.getId(),
                order.getCustomerEmail(),
                order.getGiftCardName(),
                order.getAmount(),
                order.getStatus().name()
        );
    }
}
