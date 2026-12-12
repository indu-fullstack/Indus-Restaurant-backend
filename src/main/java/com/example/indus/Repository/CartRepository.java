
package com.example.indus.Repository;

import com.example.indus.Entity.Cart;
import com.example.indus.Entity.User;
import com.example.indus.Entity.FoodItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {

    List<Cart> findByUser(User user);

    Optional<Cart> findByUserAndFoodItem(User user, FoodItem foodItem);

    void deleteByUser(User user);
}
