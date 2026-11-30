package com.example.ecommerce.config;

import com.example.ecommerce.entity.Cart;
import com.example.ecommerce.entity.Category;
import com.example.ecommerce.entity.Role;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.repository.CartRepository;
import com.example.ecommerce.repository.CategoryRepository;
import com.example.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                    .username("admin")
                    .name("Admin")
                    .surname("System")
                    .email("admin@ecommerce.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN)
                    .enabled(true)
                    .build();
            admin = userRepository.save(admin);
            cartRepository.save(Cart.builder().user(admin).build());
        }

        if (!userRepository.existsByUsername("seller")) {
            User seller = User.builder()
                    .username("seller")
                    .name("Test")
                    .surname("Seller")
                    .email("seller@ecommerce.com")
                    .password(passwordEncoder.encode("seller123"))
                    .role(Role.SELLER)
                    .enabled(true)
                    .build();
            seller = userRepository.save(seller);
            cartRepository.save(Cart.builder().user(seller).build());
        }

        List<String> defaultCategories = List.of("Smartphones", "Laptops", "Headphones", "Accessories");
        for (String catName : defaultCategories) {
            if (!categoryRepository.existsByNameIgnoreCase(catName)) {
                categoryRepository.save(Category.builder().name(catName).build());
            }
        }
    }
}
