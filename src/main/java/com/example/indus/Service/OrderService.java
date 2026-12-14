package com.example.indus.Service;

import com.example.indus.Entity.Address;
import com.example.indus.Entity.Order;
import com.example.indus.Entity.OrderItem;
import com.example.indus.Entity.User;
import com.example.indus.Repository.AddressRepository;
import com.example.indus.Repository.OrderItemRepository;
import com.example.indus.Repository.OrderRepository;
import com.example.indus.Repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private WhatsAppService whatsAppService;

    @Value("${restaurant.owner.whatsapp}")
    private String ownerWhatsAppNumber;

    // Create Order
    @Transactional
    public Order createOrder(Order order, List<OrderItem> items) {

        Order savedOrder = orderRepository.save(order);

        for (OrderItem item : items) {
            item.setOrderId(savedOrder.getId());
        }

        orderItemRepository.saveAll(items);

        try {
            String userName = "";
            String userPhone = "";
            if (savedOrder.getUserId() != null) {
                Optional<User> userOpt = userRepository.findById(savedOrder.getUserId());
                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    userName = user.getName() != null ? user.getName() : "";
                    userPhone = user.getMobileNo() != null ? user.getMobileNo() : "";
                }
            }

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.ENGLISH);
            String orderDate = (savedOrder.getOrderDate() != null)
                    ? savedOrder.getOrderDate().format(formatter)
                    : LocalDateTime.now().format(formatter);

            String orderIdAndStatus = "#IND" + savedOrder.getId() + " (" + savedOrder.getOrderStatus() + ")";
            String paymentDetails = savedOrder.getPaymentMethod() + " • " + savedOrder.getPaymentStatus();
            String customerName = (userName != null && !userName.isBlank()) ? userName : "-";

            String orderedItems = (items != null && !items.isEmpty())
                    ? items.stream()
                    .map(item -> item.getFoodName() + " (x" + item.getQuantity() + ") - ₹" + item.getSubtotal())
                    .reduce((a, b) -> a + ", " + b)
                    .orElse("-")
                    : "-";

            // <-- IKKADE ADD CHEYYALI (totalAmountStr ki mundhu) -->
            String deliveryAddress = "-";
            if (savedOrder.getAddressId() != null) {
                Optional<Address> addrOpt = addressRepository.findById(savedOrder.getAddressId());
                if (addrOpt.isPresent()) {
                    Address addr = addrOpt.get();
                    StringBuilder addrSb = new StringBuilder();
                    if (addr.getFullName() != null && !addr.getFullName().isBlank()) {
                        addrSb.append(addr.getFullName());
                    }
                    if (addr.getMobileNumber() != null && !addr.getMobileNumber().isBlank()) {
                        if (!addrSb.isEmpty()) addrSb.append(", ");
                        addrSb.append(addr.getMobileNumber());
                    } else if (userPhone != null && !userPhone.isBlank()) {
                        if (!addrSb.isEmpty()) addrSb.append(", ");
                        addrSb.append(userPhone);
                    }
                    if (addr.getHouseNumber() != null && !addr.getHouseNumber().isBlank()) {
                        if (!addrSb.isEmpty()) addrSb.append(", ");
                        addrSb.append(addr.getHouseNumber());
                    }
                    if (addr.getStreet() != null && !addr.getStreet().isBlank()) {
                        if (!addrSb.isEmpty()) addrSb.append(", ");
                        addrSb.append(addr.getStreet());
                    }
                    if (addr.getCity() != null && !addr.getCity().isBlank()) {
                        if (!addrSb.isEmpty()) addrSb.append(", ");
                        addrSb.append(addr.getCity());
                    }
                    if (addr.getState() != null && !addr.getState().isBlank()) {
                        if (!addrSb.isEmpty()) addrSb.append(", ");
                        addrSb.append(addr.getState());
                    }
                    if (addr.getPincode() != null && !addr.getPincode().isBlank()) {
                        if (!addrSb.isEmpty()) addrSb.append(", Pincode: ");
                        addrSb.append(addr.getPincode());
                    }
                    if (!addrSb.isEmpty()) {
                        deliveryAddress = addrSb.toString();
                    }
                }
            }
            if ("-".equals(deliveryAddress) && userPhone != null && !userPhone.isBlank()) {
                deliveryAddress = "Phone: " + userPhone;
            }

            String totalAmountStr = "₹" + savedOrder.getTotalAmount();

            whatsAppService.sendNewOrderAlert(
                    ownerWhatsAppNumber,
                    "en_US",
                    orderIdAndStatus,
                    orderDate,
                    paymentDetails,
                    customerName,
                    orderedItems,       // <-- ikkada food items
                    deliveryAddress,    // <-- ikkada customerPhone badhulu deliveryAddress
                    totalAmountStr
            );
        } catch (Exception e) {
            System.err.println("Failed to send WhatsApp notification: " + e.getMessage());
        }

        return savedOrder;
    }

    private String buildOrderMessage(String headerTitle, Order order, List<OrderItem> items) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.ENGLISH);
        String formattedDate = (order.getOrderDate() != null)
                ? order.getOrderDate().format(formatter)
                : LocalDateTime.now().format(formatter);

        String userName = "";
        String userPhone = "";
        if (order.getUserId() != null) {
            Optional<User> userOpt = userRepository.findById(order.getUserId());
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                userName = user.getName() != null ? user.getName() : "";
                userPhone = user.getMobileNo() != null ? user.getMobileNo() : "";
            }
        }

        StringBuilder addressBlock = new StringBuilder();
        if (order.getAddressId() != null) {
            Optional<Address> addrOpt = addressRepository.findById(order.getAddressId());
            if (addrOpt.isPresent()) {
                Address addr = addrOpt.get();
                if (addr.getFullName() != null && !addr.getFullName().isBlank()) {
                    addressBlock.append(addr.getFullName()).append("\n");
                }
                if (addr.getMobileNumber() != null && !addr.getMobileNumber().isBlank()) {
                    addressBlock.append(addr.getMobileNumber()).append("\n");
                }
                if (addr.getHouseNumber() != null && !addr.getHouseNumber().isBlank()) {
                    addressBlock.append(addr.getHouseNumber()).append("\n");
                }
                if (addr.getStreet() != null && !addr.getStreet().isBlank()) {
                    addressBlock.append(addr.getStreet()).append("\n");
                }
                if ((addr.getCity() != null && !addr.getCity().isBlank())
                        || (addr.getState() != null && !addr.getState().isBlank())) {
                    if (addr.getCity() != null && !addr.getCity().isBlank()) {
                        addressBlock.append(addr.getCity());
                    }
                    if (addr.getCity() != null && !addr.getCity().isBlank()
                            && addr.getState() != null && !addr.getState().isBlank()) {
                        addressBlock.append(", ");
                    }
                    if (addr.getState() != null && !addr.getState().isBlank()) {
                        addressBlock.append(addr.getState());
                    }
                    addressBlock.append("\n");
                }
                if (addr.getPincode() != null && !addr.getPincode().isBlank()) {
                    addressBlock.append("Pincode: ").append(addr.getPincode());
                }
            }
        }

        String headerText = headerTitle.contains("Cancelled")
                ? "❌ *Order Cancelled - Indus Restaurant*"
                : "🍽️ *New Order - Indus Restaurant*";

        StringBuilder sb = new StringBuilder();
        sb.append(headerText).append("\n");
        sb.append("━━━━━━━━━━━━━━━\n");
        sb.append("*ORDER ID:* #IND").append(order.getId()).append(" (").append(order.getOrderStatus()).append(")\n");
        sb.append("*Date:* ").append(formattedDate).append("\n");
        sb.append("*Payment:* ").append(order.getPaymentMethod())
                .append(" • ").append(order.getPaymentStatus()).append("\n");

        if (!userName.isBlank() || !userPhone.isBlank()) {
            sb.append("━━━━━━━━━━━━━━━\n");
            sb.append("*Customer*\n");
            if (!userName.isBlank()) {
                sb.append("Name: ").append(userName).append("\n");
            }
            if (!userPhone.isBlank()) {
                sb.append("Phone: ").append(userPhone).append("\n");
            }
        }

        if (items != null && !items.isEmpty()) {
            sb.append("━━━━━━━━━━━━━━━\n");
            sb.append("*Ordered Items*\n");
            for (OrderItem item : items) {
                sb.append("• ").append(item.getFoodName())
                        .append(" (x").append(item.getQuantity()).append(")")
                        .append(" — ₹").append(item.getSubtotal()).append("\n");
            }
        }

        if (!addressBlock.toString().isBlank()) {
            sb.append("━━━━━━━━━━━━━━━\n");
            sb.append("*Delivery Address*\n");
            sb.append(addressBlock.toString().trim()).append("\n");
        }

        sb.append("━━━━━━━━━━━━━━━\n");
        sb.append("*Total Amount: ₹").append(order.getTotalAmount()).append("*");

        return sb.toString();
    }
    // Get All Orders
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // Get Orders By User ID - Order History
    public List<Order> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    // Get Order By ID
    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    // Get Order Items
    public List<OrderItem> getOrderItems(Long orderId) {
        return orderItemRepository.findByOrderId(orderId);
    }

    // Update Order Status
    public Order updateOrderStatus(Long id, String status) {

        Order order = orderRepository.findById(id).orElse(null);

        if (order == null) {
            return null;
        }

        order.setOrderStatus(status);

        return orderRepository.save(order);
    }

    // Cancel Order
    public Order cancelOrder(Long id) {

        Order order = orderRepository.findById(id).orElse(null);

        if (order == null) {
            return null;
        }

        if (!"PLACED".equalsIgnoreCase(order.getOrderStatus())) {
            throw new RuntimeException(
                    "Order cannot be cancelled at this stage"
            );
        }

        order.setOrderStatus("CANCELLED");
        Order cancelledOrder = orderRepository.save(order);

        try {
            List<OrderItem> items = orderItemRepository.findByOrderId(cancelledOrder.getId());
            String userName = "";
            String userPhone = "";
            if (cancelledOrder.getUserId() != null) {
                Optional<User> userOpt = userRepository.findById(cancelledOrder.getUserId());
                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    userName = user.getName() != null ? user.getName() : "";
                    userPhone = user.getMobileNo() != null ? user.getMobileNo() : "";
                }
            }

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.ENGLISH);
            String orderDate = (cancelledOrder.getOrderDate() != null)
                    ? cancelledOrder.getOrderDate().format(formatter)
                    : LocalDateTime.now().format(formatter);

            String orderIdAndStatus = "#IND" + cancelledOrder.getId() + " (" + cancelledOrder.getOrderStatus() + ")";
            String paymentDetails = cancelledOrder.getPaymentMethod() + " • " + cancelledOrder.getPaymentStatus();
            String customerName = (userName != null && !userName.isBlank()) ? userName : "-";

            String orderedItems = (items != null && !items.isEmpty())
                    ? items.stream()
                    .map(item -> item.getFoodName() + " (x" + item.getQuantity() + ") - ₹" + item.getSubtotal())
                    .reduce((a, b) -> a + ", " + b)
                    .orElse("-")
                    : "-";

            String deliveryAddress = "-";
            if (cancelledOrder.getAddressId() != null) {
                Optional<Address> addrOpt = addressRepository.findById(cancelledOrder.getAddressId());
                if (addrOpt.isPresent()) {
                    Address addr = addrOpt.get();
                    StringBuilder addrSb = new StringBuilder();
                    if (addr.getFullName() != null && !addr.getFullName().isBlank()) {
                        addrSb.append(addr.getFullName());
                    }
                    if (addr.getMobileNumber() != null && !addr.getMobileNumber().isBlank()) {
                        if (!addrSb.isEmpty()) addrSb.append(", ");
                        addrSb.append(addr.getMobileNumber());
                    } else if (userPhone != null && !userPhone.isBlank()) {
                        if (!addrSb.isEmpty()) addrSb.append(", ");
                        addrSb.append(userPhone);
                    }
                    if (addr.getHouseNumber() != null && !addr.getHouseNumber().isBlank()) {
                        if (!addrSb.isEmpty()) addrSb.append(", ");
                        addrSb.append(addr.getHouseNumber());
                    }
                    if (addr.getStreet() != null && !addr.getStreet().isBlank()) {
                        if (!addrSb.isEmpty()) addrSb.append(", ");
                        addrSb.append(addr.getStreet());
                    }
                    if (addr.getCity() != null && !addr.getCity().isBlank()) {
                        if (!addrSb.isEmpty()) addrSb.append(", ");
                        addrSb.append(addr.getCity());
                    }
                    if (addr.getState() != null && !addr.getState().isBlank()) {
                        if (!addrSb.isEmpty()) addrSb.append(", ");
                        addrSb.append(addr.getState());
                    }
                    if (addr.getPincode() != null && !addr.getPincode().isBlank()) {
                        if (!addrSb.isEmpty()) addrSb.append(", Pincode: ");
                        addrSb.append(addr.getPincode());
                    }
                    if (!addrSb.isEmpty()) {
                        deliveryAddress = addrSb.toString();
                    }
                }
            }
            if ("-".equals(deliveryAddress) && userPhone != null && !userPhone.isBlank()) {
                deliveryAddress = "Phone: " + userPhone;
            }

            String totalAmountStr = "₹" + cancelledOrder.getTotalAmount();

            whatsAppService.sendNewOrderAlert(
                    ownerWhatsAppNumber,
                    "en_US",
                    orderIdAndStatus,
                    orderDate,
                    paymentDetails,
                    customerName,
                    orderedItems,
                    deliveryAddress,
                    totalAmountStr
            );
        } catch (Exception e) {
            System.err.println("Failed to send WhatsApp cancellation notification: " + e.getMessage());
        }

        return cancelledOrder;
    }

    // Delete Order
    @Transactional
    public void deleteOrder(Long id) {

        orderItemRepository.deleteAll(
                orderItemRepository.findByOrderId(id)
        );

        orderRepository.deleteById(id);
    }
}