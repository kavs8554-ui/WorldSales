package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class Database {

    private static final String URL =
            "jdbc:postgresql://localhost:5432/world_sales";

    private static final String USER = "postgres";

    private static final String PASSWORD = "postgres";

    public static Connection connect() throws SQLException {

        return DriverManager.getConnection(
                URL,
                USER,
                PASSWORD
        );
    }

    public static void createTables() {

        try (Connection connection = connect()) {

            connection.setAutoCommit(false);

            try {
                InputStream inputStream =
                        Database.class.getResourceAsStream(
                                "/db/scheme.sql"
                        );

                if (inputStream == null) {
                    throw new RuntimeException(
                            "Файл scheme.sql не найден"
                    );
                }

                String sql;

                try (inputStream) {
                    sql = new String(
                            inputStream.readAllBytes(),
                            StandardCharsets.UTF_8
                    );
                }

                String[] queries = sql.split(";");

                try (Statement statement =
                             connection.createStatement()) {

                    for (String query : queries) {

                        query = query.trim();

                        if (!query.isEmpty()) {
                            statement.execute(query);
                        }
                    }
                }

                connection.commit();

                System.out.println(
                        "Таблицы PostgreSQL успешно созданы"
                );

            } catch (Exception e) {

                connection.rollback();

                throw new RuntimeException(
                        "Ошибка создания таблиц",
                        e
                );
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Ошибка подключения к PostgreSQL",
                    e
            );
        }
    }
}
