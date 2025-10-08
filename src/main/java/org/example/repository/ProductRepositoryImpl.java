package org.example.repository;

import org.example.config.DatabaseConfig;
import org.example.entity.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Ну я тут пару объясню. Еще и самый нижний метод

// Это расширения работы нашего интерфейса для работы с базой данных

public class ProductRepositoryImpl implements ProductRepository {

    // Запись объекта в бд
    // Передаем объект класса product
    @Override
    public int save(Product product) {
        // Пишем запрос ручками. Тут уже сами. Разберетесь
        String sql = "INSERT INTO product (name, description, price, quantity, category) " +
                "VALUES (?, ?, ?, ?, ?) RETURNING id";

        // Открываем соединение с бд
        // PreparedStatement — метод prepareStatement() класса Connection.
        // В метод передаётся выражение SQL, которое может содержать знаки подстановки.
        // В нашем случае знаки подстановки это вопрос '?'
        // От sql инъекций кстати не защищает
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Подставляем наши параметры в запрос по порядку.
            // Первый вопрос в запросе это - set у которого первый параметр единица
            pstmt.setString(1, product.getName());
            pstmt.setString(2, product.getDescription());
            pstmt.setBigDecimal(3, product.getPrice());
            pstmt.setInt(4, product.getQuantity());
            pstmt.setString(5, product.getCategory());

            // Выполняем запрос и получаем
            // так сказать табличный результат sql запроса
            // ResultSet - позволяет перемещаться по нашей таблице
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
            throw new SQLException("Creating product failed, no ID obtained.");

        } catch (SQLException e) {
            throw new RuntimeException("Error saving product", e);
        }
    }

    // См. далее
    @Override
    public Optional<Product> findById(int id) {
        String sql = "SELECT * FROM product WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return Optional.of(mapResultSetToProduct(rs));
            }
            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Error finding product by id: " + id, e);
        }
    }

    // Получение всех продуктов
    // Начало аналогично как в первом запросе
    // Только нет параметров и запрос другой
    @Override
    public List<Product> findAll() {
        String sql = "SELECT * FROM product ORDER BY id";
        List<Product> products = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            // После получения всех пользователь
            // Перемещаемся по всем, до последнее
            // и записываем их с помощью нашего метода
            // который преобразовывает данные из sql запроса в объект Product
            // Метод в конце этого класса
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
            return products;

        } catch (SQLException e) {
            throw new RuntimeException("Error finding all products", e);
        }
    }

    @Override
    public List<Product> findByCategory(String category) {
        String sql = "SELECT * FROM product WHERE category = ? ORDER BY name";
        List<Product> products = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, category);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
            return products;

        } catch (SQLException e) {
            throw new RuntimeException("Error finding products by category: " + category, e);
        }
    }

    @Override
    public List<Product> findByNameContaining(String name) {
        String sql = "SELECT * FROM product WHERE name ILIKE ? ORDER BY name";
        List<Product> products = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + name + "%");
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
            return products;

        } catch (SQLException e) {
            throw new RuntimeException("Error finding products by name: " + name, e);
        }
    }

    @Override
    public boolean update(Product product) {
        String sql = "UPDATE product SET name = ?, description = ?, price = ?, " +
                "quantity = ?, category = ? WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, product.getName());
            pstmt.setString(2, product.getDescription());
            pstmt.setBigDecimal(3, product.getPrice());
            pstmt.setInt(4, product.getQuantity());
            pstmt.setString(5, product.getCategory());
            pstmt.setInt(6, product.getId());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error updating product: " + product.getId(), e);
        }
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM product WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error deleting product by id: " + id, e);
        }
    }

    @Override
    public boolean existsById(int id) {
        String sql = "SELECT 1 FROM product WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();

        } catch (SQLException e) {
            throw new RuntimeException("Error checking if product exists: " + id, e);
        }
    }

    @Override
    public int count() {
        String sql = "SELECT COUNT(*) FROM product";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error counting products", e);
        }
    }

    // Метод преобразования данных продукта из sql запроса в объект Product
    private Product mapResultSetToProduct(ResultSet rs) throws SQLException {
        Product product = new Product();
        // В сетторы передаем колонки из sql
        // Указываем какой тип должны получить и в качестве параметра название столбца
        product.setId(rs.getInt("id"));
        product.setName(rs.getString("name"));
        product.setDescription(rs.getString("description"));
        product.setPrice(rs.getBigDecimal("price"));
        product.setQuantity(rs.getInt("quantity"));
        product.setCategory(rs.getString("category"));
        product.setCreatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            product.setUpdatedAt(createdAt.toLocalDateTime());
        }

        return product;
    }

}
