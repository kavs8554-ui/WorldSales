package org.example;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartFrame;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;

import java.io.File;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        try (SessionFactory factory = new Configuration()
                .configure("hibernate.cfg.xml")
                .buildSessionFactory()) {

            try (Session session = factory.openSession()) {


                String hql = """
                        SELECT r.name, SUM(s.unitsSold)
                        FROM Sale s
                        JOIN s.country c
                        JOIN c.region r
                        GROUP BY r.name
                        ORDER BY SUM(s.unitsSold) DESC
                        """;

                List<Object[]> results = session
                        .createQuery(hql, Object[].class)
                        .getResultList();

                System.out.println("ПРОДАЖИ ПО РЕГИОНАМ");

                DefaultCategoryDataset dataset =
                        new DefaultCategoryDataset();

                for (Object[] row : results) {

                    String region = (String) row[0];
                    Number unitsSold = (Number) row[1];

                    System.out.println(
                            region + ": " + unitsSold
                    );

                    dataset.addValue(
                            unitsSold,
                            "Продано товаров",
                            region
                    );
                }

                String hql2 = """
                        SELECT c.name, SUM(s.totalProfit)
                        FROM Sale s
                        JOIN s.country c
                        JOIN c.region r
                        WHERE r.name IN ('Europe', 'Asia')
                        GROUP BY c.name
                        ORDER BY SUM(s.totalProfit) DESC
                        """;

                Object[] bestCountry = session
                        .createQuery(hql2, Object[].class)
                        .setMaxResults(1)
                        .getSingleResult();

                System.out.println();
                System.out.println("СТРАНА С МАКСИМАЛЬНОЙ ПРИБЫЛЬЮ");
                System.out.println("СРЕДИ ЕВРОПЫ И АЗИИ");

                System.out.println("Страна: " + bestCountry[0]);
                System.out.println("Общая прибыль: " + bestCountry[1]);


                JFreeChart chart = ChartFactory.createBarChart(
                        "Количество проданных товаров по регионам",
                        "Регион",
                        "Количество проданных товаров",
                        dataset
                );

                String hql3 = """
                    SELECT c.name, SUM(s.totalProfit)
                    FROM Sale s
                    JOIN s.country c
                    JOIN c.region r
                    WHERE r.name IN (
                        'Middle East and North Africa',
                        'Sub-Saharan Africa'
                    )
                    GROUP BY c.name
                    HAVING SUM(s.totalProfit) BETWEEN 420000 AND 440000
                    ORDER BY SUM(s.totalProfit) DESC
                    """;

                List<Object[]> candidates = session
                        .createQuery(hql3, Object[].class)
                        .getResultList();

                System.out.println();
                System.out.println("СТРАНА С ПРИБЫЛЬЮ ОТ 420000 ДО 440000");

                if (candidates.isEmpty()) {
                    System.out.println("Подходящих стран не найдено.");
                } else {
                    System.out.println("Страна: " + candidates.get(0)[0]);
                    System.out.println("Общая прибыль: " + candidates.get(0)[1]);
                }

                ChartUtils.saveChartAsPNG(
                        new File("sales_by_region.png"),
                        chart,
                        1200,
                        700
                );


                ChartFrame frame = new ChartFrame(
                        "Продажи по регионам",
                        chart
                );

                frame.setSize(1200, 700);
                frame.setVisible(true);

                System.out.println();
                System.out.println(
                        "Диаграмма сохранена: sales_by_region.png"
                );
            }

        } catch (Exception e) {
            System.out.println("Ошибка выполнения запроса!");
            e.printStackTrace();
        }
    }
}

