package org.example.repository;

import org.example.entity.Product;

import java.util.List;
import java.util.Optional;

// Интерфейс для работы с базой данных с помощью нашего класса Product
// В интерфейсах только абстрактные классы, без логики

public interface ProductRepository {
    int save(Product product);
    Optional<Product> findById(int id);
    List<Product> findAll();
    List<Product> findByCategory(String category);
    List<Product> findByNameContaining(String name);
    boolean update(Product product);
    boolean deleteById(int id);
    boolean existsById(int id);
    int count();

}
