
package com.example.indus.Service;

import com.example.indus.Dto.CartResponse;
import com.example.indus.Entity.Cart;
import com.example.indus.Entity.User;
import com.example.indus.Entity.FoodItem;
import com.example.indus.Repository.CartRepository;
import com.example.indus.Repository.UserRepository;
import com.example.indus.Repository.FoodItemRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final FoodItemRepository foodItemRepository;

    public CartService(
            CartRepository cartRepository,
            UserRepository userRepository,
            FoodItemRepository foodItemRepository) {

        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.foodItemRepository = foodItemRepository;
    }

    // FIND CUSTOMER USING EMAIL
    private User getUserByEmail(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // FIND CART ITEM AND VERIFY OWNERSHIP
    private Cart getCustomerCartItem(String email, Long cartId) {

        User user = getUserByEmail(email);

        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));

        if (!cart.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("You are not authorized to access this cart item");
        }

        return cart;
    }

    // CONVERT CART ENTITY TO CART RESPONSE
    private CartResponse toCartResponse(Cart cart) {

        return new CartResponse(
                cart.getId(),
                cart.getFoodItem().getId(),
                cart.getFoodItem().getName(),
                cart.getFoodItem().getDescription(),
                cart.getFoodItem().getPrice(),
                cart.getFoodItem().getImage(),
                cart.getFoodItem().getCategory(),
                cart.getQuantity()
        );
    }

    // ADD ITEM TO CART
    public CartResponse addToCart(String email, Long foodItemId, Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new RuntimeException("Quantity must be greater than zero");
        }

        User user = getUserByEmail(email);

        FoodItem foodItem = foodItemRepository.findById(foodItemId)
                .orElseThrow(() -> new RuntimeException("Food item not found"));

        Cart cart = cartRepository.findByUserAndFoodItem(user, foodItem)
                .orElse(new Cart());

        cart.setUser(user);
        cart.setFoodItem(foodItem);

        cart.setQuantity(cart.getId() == null
                ? quantity
                : cart.getQuantity() + quantity);

        return toCartResponse(cartRepository.save(cart));
    }

    // GET CUSTOMER CART
    public List<CartResponse> getCart(String email) {

        User user = getUserByEmail(email);

        return cartRepository.findByUser(user)
                .stream()
                .map(cart -> new CartResponse(
                        cart.getId(),
                        cart.getFoodItem().getId(),
                        cart.getFoodItem().getName(),
                        cart.getFoodItem().getDescription(),
                        cart.getFoodItem().getPrice(),
                        cart.getFoodItem().getImage(),
                        cart.getFoodItem().getCategory(),
                        cart.getQuantity()
                ))
                .collect(Collectors.toList());
    }

    // UPDATE QUANTITY
    public CartResponse updateQuantity(String email, Long cartId, Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new RuntimeException("Quantity must be greater than zero");
        }

        Cart cart = getCustomerCartItem(email, cartId);

        cart.setQuantity(quantity);

        return toCartResponse(cartRepository.save(cart));
    }

    // REMOVE SINGLE ITEM
    public void removeCartItem(String email, Long cartId) {

        Cart cart = getCustomerCartItem(email, cartId);

        cartRepository.delete(cart);
    }

    // CLEAR ENTIRE CART
    @Transactional
    public void clearCart(String email) {

        User user = getUserByEmail(email);

        cartRepository.deleteByUser(user);
    }
}
