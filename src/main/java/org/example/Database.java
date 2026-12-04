package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Date;
import java.util.List;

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

    private static int getOrCreateId(
            Connection connection,
            String sql,
            Object... values
    ) throws SQLException {

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            for (int i = 0; i < values.length; i++) {
                statement.setObject(i + 1, values[i]);
            }

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getInt("id");
                }

                throw new SQLException(
                        "Не удалось получить ID справочника"
                );
            }
        }
    }

    private static void insertSale(
            Connection connection,
            PreparedStatement saleStatement,
            Sale sale
    ) throws SQLException {

        int regionId = getOrCreateId(
                connection,
                """
                INSERT INTO regions(name)
                VALUES (?)
                ON CONFLICT(name)
                DO UPDATE SET name = EXCLUDED.name
                RETURNING id
                """,
                sale.getRegion()
        );

        int countryId = getOrCreateId(
                connection,
                """
                INSERT INTO countries(name, region_id)
                VALUES (?, ?)
                ON CONFLICT(name, region_id)
                DO UPDATE SET name = EXCLUDED.name
                RETURNING id
                """,
                sale.getCountry(),
                regionId
        );

        int itemTypeId = getOrCreateId(
                connection,
                """
                INSERT INTO item_types(name)
                VALUES (?)
                ON CONFLICT(name)
                DO UPDATE SET name = EXCLUDED.name
                RETURNING id
                """,
                sale.getItemType()
        );

        int channelId = getOrCreateId(
                connection,
                """
                INSERT INTO sales_channels(name)
                VALUES (?)
                ON CONFLICT(name)
                DO UPDATE SET name = EXCLUDED.name
                RETURNING id
                """,
                sale.getSalesChannel()
        );

        int priorityId = getOrCreateId(
                connection,
                """
                INSERT INTO priorities(name)
                VALUES (?)
                ON CONFLICT(name)
                DO UPDATE SET name = EXCLUDED.name
                RETURNING id
                """,
                sale.getOrderPriority()
        );

        saleStatement.setInt(1, countryId);
        saleStatement.setInt(2, itemTypeId);
        saleStatement.setInt(3, channelId);
        saleStatement.setInt(4, priorityId);

        saleStatement.setDate(
                5,
                Date.valueOf(sale.getOrderDate())
        );

        saleStatement.setInt(6, sale.getUnitsSold());

        saleStatement.setBigDecimal(
                7,
                sale.getTotalProfit()
        );

        saleStatement.addBatch();
    }


    public static void saveSales(List<Sale> sales) {

        String insertSql = """
            INSERT INTO sales (
                country_id,
                item_type_id,
                channel_id,
                priority_id,
                order_date,
                units_sold,
                total_profit
            )
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection connection = connect()) {

            connection.setAutoCommit(false);

            try (Statement clearStatement =
                         connection.createStatement()) {

                clearStatement.execute(
                        "TRUNCATE TABLE sales RESTART IDENTITY"
                );
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(insertSql)) {

                for (Sale sale : sales) {

                    insertSale(
                            connection,
                            statement,
                            sale
                    );
                }

                int[] results = statement.executeBatch();

                connection.commit();

                System.out.println(
                        "Успешно сохранено продаж: " +
                                results.length
                );

            } catch (Exception e) {

                connection.rollback();

                throw new RuntimeException(
                        "Ошибка сохранения продаж",
                        e
                );
            }

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Ошибка работы с PostgreSQL",
                    e
            );
        }
    }

}
