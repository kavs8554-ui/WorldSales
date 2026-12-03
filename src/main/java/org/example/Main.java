package org.example;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class Main {

    public static void main(String[] args) {

        System.out.println("WORLD SALES PROJECT");

        Database.createTables();

        try (Connection connection = Database.connect()) {

            System.out.println(
                    "Подключение к PostgreSQL успешно"
            );

            String sql = """
                    SELECT COUNT(*)
                    FROM information_schema.tables
                    WHERE table_schema = 'public'
                    AND table_type = 'BASE TABLE'
                    """;

            try (Statement statement =
                         connection.createStatement();
                 ResultSet resultSet =
                         statement.executeQuery(sql)) {

                if (resultSet.next()) {
                    System.out.println(
                            "Количество таблиц: " +
                                    resultSet.getInt(1)
                    );
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

