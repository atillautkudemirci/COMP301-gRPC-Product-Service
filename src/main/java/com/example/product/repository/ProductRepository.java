
package com.example.product.repository;

import com.example.product.Product;

import java.util.List;
import java.util.Optional;

public class ProductRepository {

    private final List<Product> products = List.of(
            createProduct(101, "Laptop", "Portable computer",
                    999.99, true, "Electronics", 4.8f),

            createProduct(102, "Headphones", "Wireless headphones",
                    79.99, true, "Electronics", 4.5f),

            createProduct(103, "Java Programming", "Programming book",
                    39.99, true, "Books", 4.7f),

            createProduct(104, "Desk Lamp", "LED desk lamp",
                    29.99, false, "Home", 4.2f),

            createProduct(105, "Backpack", "Daily backpack",
                    49.99, true, "Accessories", 4.6f),

            createProduct(106, "Coffee Maker", "Electric coffee maker",
                    89.99, true, "Home", 4.4f),

            createProduct(107, "Wrist Watch", "Classic wrist watch",
                    119.99, false, "Accessories", 4.3f)
    );

    private Product createProduct(int id, String name,
                                  String description, double price,
                                  boolean available, String category,
                                  float rating) {

        return Product.newBuilder()
                .setProductId(id)
                .setName(name)
                .setDescription(description)
                .setPrice(price)
                .setAvailable(available)
                .setCategory(category)
                .setRating(rating)
                .build();
    }

    public Optional<Product> findById(int productId) {
        return products.stream()
                .filter(product -> product.getProductId() == productId)
                .findFirst();
    }

    public List<Product> findAll() {
        return products;
    }

    public List<Product> findAvailable() {
        return products.stream()
                .filter(Product::getAvailable)
                .toList();
    }
}
