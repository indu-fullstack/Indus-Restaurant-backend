package com.example.indus.config;

import com.example.indus.Entity.FoodItem;
import com.example.indus.Repository.FoodItemRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedFoodItems(FoodItemRepository foodItemRepository) {
        return args -> {
            if (foodItemRepository.count() == 0) {
                List<FoodItem> items = List.of(
                        // Tiffins
                        item("Uggani Bajji", "Tiffins", "Rayalseema special tiffin served with Bajji, lemon and karam.", 80.0, "https://i.pinimg.com/1200x/a3/73/ec/a373ec4ca384ff0065201385315e36ed.jpg"),
                        item("Idli Sambar", "Tiffins", "Soft steamed idlis served with fresh sambar and chutneys.", 50.0, "https://i.pinimg.com/736x/0c/1e/b9/0c1eb9637916d8e8fe149e65118ee5c1.jpg"),
                        item("Poori", "Tiffins", "Golden fluffy pooris served with delicious potato curry.", 70.0, "https://i.pinimg.com/736x/ca/51/13/ca5113f1dcbba7af9520db2d543355c3.jpg"),
                        item("Plain Dosa", "Tiffins", "Traditional crispy dosa with chutneys and sambar.", 30.0, "https://i.pinimg.com/736x/da/26/07/da2607596434e098807784328419a85d.jpg"),
                        item("Masala Dosa", "Tiffins", "Crispy dosa served with potato masala, chutney and sambar.", 45.0, "https://images.unsplash.com/photo-1668236543090-82eba5ee5976?w=600"),
                        item("Karam Dosa", "Tiffins", "Crispy dosa served with karam, chutney and sambar.", 40.0, "https://i.pinimg.com/736x/ec/64/ac/ec64acd6b1b5deec875952bc07d04004.jpg"),
                        item("Egg Dosa", "Tiffins", "Crispy dosa served with egg, chutney and sambar.", 50.0, "https://i.pinimg.com/736x/19/c9/aa/19c9aa7b5072a5ffbef8c8f861938605.jpg"),
                        item("Special Dosa", "Tiffins", "Crispy dosa served with special masala, chutney and sambar.", 80.0, "https://i.pinimg.com/1200x/e7/bb/1c/e7bb1c3860c5bf340b33afd70790622b.jpg"),
                        item("Upma Dosa", "Tiffins", "Crispy dosa served with upma, chutney and sambar.", 60.0, "https://i.pinimg.com/736x/38/26/fa/3826fa327ddeeb95b2715c70c1111a9c.jpg"),
                        item("Onion Dosa", "Tiffins", "Crispy dosa served with onion, chutney and sambar.", 50.0, "https://i.pinimg.com/736x/40/7f/c8/407fc865cffea97c499e517dac31232b.jpg"),
                        item("Maggi", "Tiffins", "Enjoy your breakfast with maggi by watching your favourite series.", 50.0, "https://i.pinimg.com/736x/89/ee/b2/89eeb2c780db99f79a65cf6fb6fe8ab8.jpg"),
                        item("Vada", "Tiffins", "Crispy voda served with chutney and sambar.", 40.0, "https://i.pinimg.com/736x/ab/6e/ba/ab6eba96fa3cfaa52636aeb512bcbfba.jpg"),
                        item("Mysore bonda", "Tiffins", "Crispy bonda served with chutney and sambar.", 40.0, "https://i.pinimg.com/736x/b1/e2/e8/b1e2e898aff575edcd782d8889ad9bcd.jpg"),
                        item("Pesarattu", "Tiffins", "Crispy pesarattu served with chutney and sambar.", 80.0, "https://i.pinimg.com/736x/16/b2/0a/16b20a62ba217ccc27d9c7c676dcdf38.jpg"),

                        // Meals
                        item("South Indian Meals", "Meals", "Traditional rice meal served with curries, dal and sides.", 150.0, "https://i.pinimg.com/736x/91/ea/44/91ea44f4865124e73e27bf896bdd6852.jpg"),
                        item("Veg Thali", "Meals", "A balanced combination of delicious vegetarian dishes.", 130.0, "https://i.pinimg.com/736x/13/0c/7d/130c7dd369bdeedbaf265b6fb0aa7042.jpg"),
                        item("Chicken fry piece Biryani", "Meals", "Flavourful rice cooked with delicious Chicken fry pieces.", 180.0, "https://i.pinimg.com/736x/29/12/0e/29120eb80fcc52a056903c15f5e3f913.jpg"),
                        item("Chicken Biryani", "Meals", "Flavourful rice cooked with delicious Chicken pieces.", 160.0, "https://i.pinimg.com/736x/02/09/be/0209be317956ec027c52a67f14e38534.jpg"),
                        item("Omlette", "Meals", "Comforting omlette with a traditional tempering.", 40.0, "https://i.pinimg.com/736x/74/89/aa/7489aa5a855ec4eb3cb31a010b777ae1.jpg"),
                        item("Vegetable Biryani", "Meals", "Flavourful rice cooked with delicious vegetable pieces.", 120.0, "https://i.pinimg.com/736x/05/43/9d/05439d8d8f2e88b660b804015001bb7e.jpg"),

                        // Snacks
                        item("Samosa", "Snacks", "Crispy pastry filled with a spiced potato mixture.", 20.0, "https://i.pinimg.com/1200x/90/86/3d/90863d660cbf7bc0f15e2fddedd59b8f.jpg"),
                        item("French Fries", "Snacks", "Golden crispy fries with a perfectly seasoned flavour.", 70.0, "https://i.pinimg.com/736x/63/ca/c4/63cac4a1c2ba62a7db43c4cfc85ecbbb.jpg"),
                        item("Gobi Manchuria", "Snacks", "Have your snacks with gobi manchuria.", 60.0, "https://i.pinimg.com/1200x/6d/97/06/6d9706bbe774792bc24bedfd4f8b0be1.jpg"),
                        item("Noodles", "Snacks", "Have your snacks with soft and spicy noodles.", 60.0, "https://i.pinimg.com/736x/19/0f/36/190f36f62f9070c55f34ea4c0b6d7cb4.jpg"),
                        item("Chinna vada", "Snacks", "Have your snacks with crispy and tasty vada.", 30.0, "https://i.pinimg.com/736x/d7/66/33/d76633763c53a3cf249d486c1b48815c.jpg"),
                        item("Bajji", "Snacks", "Have your snacks with crispy and tasty bajji.", 30.0, "https://i.pinimg.com/1200x/68/ad/c6/68adc6b7c8b4a479c78c72f67216c7f0.jpg"),
                        item("Punugulu", "Snacks", "Have your snacks with crispy and soft punugulu.", 30.0, "https://i.pinimg.com/736x/c1/25/18/c125181a2ec72b516f04b0d768175d4a.jpg"),
                        item("Panipuri", "Snacks", "Have your snacks with tasty and enjoy your day with panipuri.", 30.0, "https://i.pinimg.com/736x/eb/8b/71/eb8b71ed70cb960831b2327986653f2d.jpg"),
                        item("Muntha masala", "Snacks", "Have your snacks with tasty and spicy mixture.", 30.0, "https://i.pinimg.com/736x/46/fa/8f/46fa8f1ad5f9526a8abdccd3eb8b0605.jpg"),
                        item("Chat", "Snacks", "Have your snacks with tasty and enjoy your day with panipuri chat.", 40.0, "https://i.pinimg.com/736x/4f/67/46/4f67468cf6e43d553e085f48252955dd.jpg"),

                        // Dinner
                        item("Jonna rotte with curry", "Dinner", "Jonna rotte with curry is special combination.", 160.0, "https://i.pinimg.com/236x/14/37/88/143788558d5e1023e8f3cc1912edc2a7.jpg"),
                        item("Meals", "Dinner", "Have your dinner with meals with variety of items.", 180.0, "https://i.pinimg.com/736x/49/3c/61/493c6172277e7b27fe0566f02348702a.jpg"),
                        item("Chapati with Curry", "Dinner", "Freshly prepared chapatis served with flavourful curry.", 90.0, "https://i.pinimg.com/1200x/37/16/37/371637ccdfeeff762d91a40b410ecf00.jpg"),
                        item("Gobi Fried Rice", "Dinner", "Delicious wok-tossed rice with vegetables and sauces.", 80.0, "https://i.pinimg.com/736x/cc/68/5c/cc685c34fa8a72fe23148a08f7d3bfb7.jpg"),
                        item("Egg fried Rice", "Dinner", "Delicious wok-tossed rice with Eggs and sauces.", 90.0, "https://i.pinimg.com/736x/8d/87/05/8d8705cb822ece67523cec23fe3ab454.jpg"),
                        item("Paneer Rice", "Dinner", "Delicious wok-tossed rice with Paneer and sauces.", 110.0, "https://i.pinimg.com/736x/c6/fb/85/c6fb85479da585466477f8acd8f8964e.jpg"),
                        item("Chicken Rice", "Dinner", "Delicious wok-tossed rice with Chicken and sauces.", 130.0, "https://i.pinimg.com/736x/ce/e0/3e/cee03e7506662686d68ef6def92dfd8a.jpg"),
                        item("Curd Rice", "Dinner", "Delicious wok-tossed rice with vegetables and sauces.", 60.0, "https://i.pinimg.com/736x/fb/f8/43/fbf843eb9f39edb7f32e5c7a5c3739fb.jpg"),
                        item("Chicken curry", "Dinner", "Complete your dinner with special chicken curry.", 130.0, "https://i.pinimg.com/736x/d3/74/6f/d3746f1dfef0eaa14577503ddddf1775.jpg")
                );

                foodItemRepository.saveAll(items);
            }
        };
    }

    private FoodItem item(String name, String category, String description, Double price, String image) {
        FoodItem foodItem = new FoodItem();
        foodItem.setName(name);
        foodItem.setCategory(category);
        foodItem.setDescription(description);
        foodItem.setPrice(price);
        foodItem.setImage(image);
        foodItem.setAvailable(true);
        return foodItem;
    }
}