package org.example.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import liquibase.Liquibase;
import liquibase.database.Database;
import liquibase.database.DatabaseFactory;
import liquibase.database.jvm.JdbcConnection;
import liquibase.resource.ClassLoaderResourceAccessor;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

// Класс для конфигурации и управления подключением к базе данных
// Использует HikariCP для подключения и Liquibase для миграций

public class DatabaseConfig {

    // тут ток на высоком уровне могу объяснить
    // Поле хранения списка соединений с бд
    private static HikariDataSource dataSource;

    static {
        try {
            // Properties можно не делать и сразу строку писать.
            // Например:
            // config.setUsername("postgre");
            // Он хранит переменные которые извлекаются из database.properties
            // HikariConfig - хранит настройки подключения к бд
            Properties properties = loadProperties();
            HikariConfig config = new HikariConfig();

            // Загружаем из properties наши параметры подключения
            config.setJdbcUrl(properties.getProperty("db.url") ); // URL базы данных
            config.setUsername(properties.getProperty("db.username") ); // Имя пользователя
            config.setPassword(properties.getProperty("db.password")); // Пароль
            config.setPoolName(properties.getProperty("db.pool.name")); // Имя пула соединений
            config.setMaximumPoolSize(Integer.parseInt(properties.getProperty("db.pool.size"))); // Макс. размер пула

            config.addDataSourceProperty( "cachePrepStmts" , "true" ); // Кэширование PreparedStatement
            config.addDataSourceProperty( "prepStmtCacheSize" , "250" ); // Размер кэша PreparedStatement
            config.addDataSourceProperty( "prepStmtCacheSqlLimit" , "2048" ); // Макс. размер SQL в кэше

            // Создание пула соединений с указанной конфигурацией
            dataSource = new HikariDataSource( config );

            // Выполняем миграцию бд с файла db-changelog
            initializeLiquibase();
        }
        catch (Exception e) {
            throw new RuntimeException("Ошибка подключения базы данных", e);
        }
    }

    // Загружаем настройки нашего пула бд
    private static Properties loadProperties() throws IOException {
        // Properties — класс в Java, подкласс Hashtable.
        // Используется для хранения списков значений,
        // в которых ключ — строка, а значение также — строка.
        Properties properties = new Properties();

        // Через метод класса ClassLoader(а) вызываем getResourceAsStream
        // который возвращает объект InputStream, это абстрактный класс для классов
        // чтения поток ввода, побитово считываем файл
        // Для Артема В СКОБКАХ ПОСЛЕ TRY УКАЗЫВАЕМ
        // СПЕЦИАЛЬНО ДЛЯ АВТОМАТИЧЕСКОГО ЗАКРЫТИЯ РЕСУРСОВ БЕЗ CLOSE
        try (InputStream input = DatabaseConfig.class.getClassLoader()
                .getResourceAsStream("database.properties")) {
            if (input == null) {
                throw new IOException("Не удалось найти параметры базы данных");
            }

            // Загружаем из входного потока который прочитали
            properties.load(input);
        }
        return properties;
    }

    // Предоставляет соединение с базой данных из пула
    // Возвращает объект для работы с БД
    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    // Закрывает соединение (Вызывать самому в конце работы программы)
    public static void closeDataSource() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }

    // Инициализирует и выполняет миграции базы данных с помощью Liquibase
    // Создает таблицы, индексы, и т.д. как в db-changelog.xml
    private static void initializeLiquibase() {
        try (Connection connection = dataSource.getConnection()) {

            // findCorrectDatabaseImplementation автоматически определяет тип БД (PostgreSQL, MySQL и т.д.)
            Database database = DatabaseFactory.getInstance()
                    .findCorrectDatabaseImplementation(new JdbcConnection(connection));

            Liquibase liquibase = new Liquibase(
                    "db-changelog.xml",  // Файл с описанием изменений БД
                    new ClassLoaderResourceAccessor(), // Для загрузки файлов из classpath
                    database // Целевая база данных
            );

            // Выполняем все pending миграции
            liquibase.update();
        } catch (Exception e) {
            throw new RuntimeException("Ошибка миграции базы данных с Liquibase", e);
        }
    }

}