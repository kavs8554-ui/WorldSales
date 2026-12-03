
package org.example;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class Main {

    public static void main(String[] args) {

        try (Connection connection = Database.connect()) {

            if (connection == null) {
                System.out.println("Нет подключения!");
                return;
            }

            Statement statement =
                    connection.createStatement();

            ResultSet resultSet =
                    statement.executeQuery(
                            "SELECT current_database(), current_user"
                    );

            while (resultSet.next()) {

                System.out.println(
                        "Название БД: " +
                                resultSet.getString(1)
                );

                System.out.println(
                        "Пользователь: " +
                                resultSet.getString(2)
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

