
package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {

    private static final String URL =
            "jdbc:postgresql://localhost:5432/world_sales";

    private static final String USER = "postgres";

    private static final String PASSWORD = "postgres";

    public static Connection connect() {

        try {
            Connection connection =
                    DriverManager.getConnection(
                            URL,
                            USER,
                            PASSWORD
                    );

            System.out.println("Подключение к PostgreSQL успешно");

            return connection;

        } catch (SQLException e) {

            System.out.println("Ошибка подключения к БД");

            e.printStackTrace();

            return null;
        }
    }
}
