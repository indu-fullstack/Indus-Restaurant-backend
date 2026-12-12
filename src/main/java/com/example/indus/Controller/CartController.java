
package com.example.indus.Controller;

import com.example.indus.Dto.CartResponse;
import com.example.indus.Service.CartService;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "http://localhost:5173")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // ADD ITEM TO CART
    @PostMapping("/add")
    public CartResponse addToCart(
            Authentication authentication,
            @RequestParam Long foodItemId,
            @RequestParam Integer quantity) {

        String email = authentication.getName();

        return cartService.addToCart(email, foodItemId, quantity);
    }

    // GET LOGGED-IN CUSTOMER CART
    @GetMapping("/my-cart")
    public List<CartResponse> getCart(Authentication authentication) {

        String email = authentication.getName();

        return cartService.getCart(email);
    }

    // UPDATE QUANTITY
    @PutMapping("/update/{cartId}")
    public CartResponse updateQuantity(
            Authentication authentication,
            @PathVariable Long cartId,
            @RequestParam Integer quantity) {

        return cartService.updateQuantity(
                authentication.getName(), cartId, quantity);
    }

    // REMOVE SINGLE ITEM
    @DeleteMapping("/remove/{cartId}")
    public String removeCartItem(
            Authentication authentication,
            @PathVariable Long cartId) {

        cartService.removeCartItem(authentication.getName(), cartId);

        return "Cart item removed successfully";
    }

    // CLEAR ENTIRE CART
    @DeleteMapping("/clear")
    public String clearCart(Authentication authentication) {

        cartService.clearCart(authentication.getName());

        return "Cart cleared successfully";
    }
}
