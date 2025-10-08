package org.example;

import org.example.config.DatabaseConfig;
import org.example.entity.Product;
import org.example.repository.ProductRepository;
import org.example.repository.ProductRepositoryImpl;

import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {
        ProductRepository productRepository = new ProductRepositoryImpl();

        try {
            System.out.println("1. СОЗДАНИЕ НОВЫХ ПРОДУКТОВ:");
            System.out.println("----------------------------------------");

            Product laptop = new Product("Ноутбук Lenovo", "Игровой ноутбук с RTX 4060",
                    new BigDecimal("125000.00"), 5, "Электроника");
            int laptopId = productRepository.save(laptop);
            DatabaseConfig.closeDataSource();
        }
        catch (Exception e) {
            System.err.println("Произошла ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }
    }