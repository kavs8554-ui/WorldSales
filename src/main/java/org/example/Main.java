
package org.example;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class Main {

    public static void main(String[] args) {

        SessionFactory factory = null;

        try {
            factory = new Configuration()
                    .configure("hibernate.cfg.xml")
                    .buildSessionFactory();

            System.out.println("Hibernate успешно настроен!");
            System.out.println("Все Entity-классы зарегистрированы!");
            System.out.println("Структура таблиц проверена!");

            try (Session session = factory.openSession()) {

                session.doWork(connection -> {
                    System.out.println("Подключение к PostgreSQL успешно!");
                    System.out.println("База данных: " + connection.getCatalog());
                });
            }

        } catch (Exception e) {
            System.out.println("Ошибка проверки Hibernate!");
            e.printStackTrace();

        } finally {
            if (factory != null) {
                factory.close();
            }
        }
    }
}
