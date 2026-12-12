
package com.example.indus.Controller;

import com.example.indus.Entity.Order;
import com.example.indus.Entity.OrderItem;
import com.example.indus.Service.OrderService;
import com.example.indus.Service.CustomUserDetails;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "http://localhost:5173")
public class OrderController {

    @Autowired
    private OrderService orderService;

    // 1. Create Order
    @PostMapping
    public ResponseEntity<Order> createOrder(
            @RequestBody Map<String, Object> request,
            Authentication authentication) {

        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        Order order = new Order();

        // Get logged-in user's ID
        order.setUserId(userDetails.getId());

        order.setAddressId(
                Long.valueOf(request.get("addressId").toString())
        );

        order.setTotalAmount(
                Double.valueOf(request.get("totalAmount").toString())
        );

        String paymentMethod =
                request.get("paymentMethod").toString();

        String paymentStatus;

        if ("COD".equalsIgnoreCase(paymentMethod)) {
            paymentStatus = "PENDING";
        } else if ("ONLINE".equalsIgnoreCase(paymentMethod)) {
            paymentStatus = "SUCCESS";
        } else {
            throw new IllegalArgumentException(
                    "Invalid payment method"
            );
        }

        order.setPaymentMethod(paymentMethod);
        order.setPaymentStatus(paymentStatus);
        order.setOrderStatus("PLACED");

        // Get order items
        List<Map<String, Object>> itemList =
                (List<Map<String, Object>>) request.get("items");

        List<OrderItem> items = itemList.stream().map(data -> {

            OrderItem item = new OrderItem();

            item.setFoodItemId(
                    Long.valueOf(data.get("foodItemId").toString())
            );

            item.setFoodName(
                    data.get("foodName").toString()
            );

            item.setQuantity(
                    Integer.valueOf(data.get("quantity").toString())
            );

            item.setPrice(
                    Double.valueOf(data.get("price").toString())
            );

            item.setSubtotal(
                    item.getPrice() * item.getQuantity()
            );

            return item;

        }).toList();

        Order savedOrder =
                orderService.createOrder(order, items);

        return ResponseEntity.ok(savedOrder);
    }

    // 2. Get All Orders
    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {

        return ResponseEntity.ok(
                orderService.getAllOrders()
        );
    }

    // 3. Get Logged-in User's Orders
    @GetMapping("/my")
    public ResponseEntity<List<Order>> getMyOrders(
            Authentication authentication) {

        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        Long userId = userDetails.getId();

        System.out.println("LOGGED IN USER ID: " + userId);

        List<Order> orders =
                orderService.getOrdersByUserId(userId);

        System.out.println("TOTAL ORDERS FOUND: " + orders.size());

        return ResponseEntity.ok(orders);
    }

    // 4. Get Orders By User ID
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Order>> getOrdersByUserId(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                orderService.getOrdersByUserId(userId)
        );
    }

    // 5. Get Order By ID
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(
            @PathVariable Long id) {

        Optional<Order> order =
                orderService.getOrderById(id);

        return order.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // 6. Cancel Order
    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelOrder(
            @PathVariable Long id) {

        try {

            Order cancelledOrder =
                    orderService.cancelOrder(id);

            if (cancelledOrder == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(cancelledOrder);

        } catch (RuntimeException e) {

            return ResponseEntity.badRequest().body(
                    Map.of("message", e.getMessage())
            );
        }
    }

    // 7. Get Order Items
    @GetMapping("/{id}/items")
    public ResponseEntity<List<OrderItem>> getOrderItems(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                orderService.getOrderItems(id)
        );
    }

    // 8. Update Order Status
    @PutMapping("/{id}/status")
    public ResponseEntity<Order> updateOrderStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {

        Order updatedOrder =
                orderService.updateOrderStatus(
                        id,
                        request.get("orderStatus")
                );

        if (updatedOrder == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(updatedOrder);
    }

    // 9. Delete Order
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(
            @PathVariable Long id) {

        orderService.deleteOrder(id);

        return ResponseEntity.noContent().build();
    }
}
