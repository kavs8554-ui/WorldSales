package org.example;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        System.out.println("WORLD SALES");

        Database.createTables();

        List<Sale> sales = CsvParser.parse();

        Database.saveSales(sales);

        checkDatabase();

    }

    private static void checkDatabase() {

        String sql = """
                SELECT COUNT(*)
                FROM sales
                """;

        try (Connection connection = Database.connect();
             Statement statement =
                     connection.createStatement();
             ResultSet resultSet =
                     statement.executeQuery(sql)) {

            if (resultSet.next()) {

                System.out.println(
                        "Количество продаж в БД: " +
                                resultSet.getInt(1)
                );
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

