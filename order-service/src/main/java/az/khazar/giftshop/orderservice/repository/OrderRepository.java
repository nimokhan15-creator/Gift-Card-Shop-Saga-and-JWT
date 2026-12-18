
package az.khazar.giftshop.orderservice.repository;

import az.khazar.giftshop.orderservice.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // Find all orders belonging to a customer
    List<Order> findByCustomerEmail(String customerEmail);

    // Find one order belonging to a specific customer
    Optional<Order> findByIdAndCustomerEmail(
            Long id,
            String customerEmail
    );
}
