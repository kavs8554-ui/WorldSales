package org.example;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class CsvParser {
    private static final String FILE_NAME =
            "/Продажа продуктов в мире.csv";

    private static LocalDate parseDate(String value) {

        DateTimeFormatter[] formats = {
                DateTimeFormatter.ofPattern("M/d/yyyy"),
                DateTimeFormatter.ofPattern("dd.MM.yyyy")
        };

        for (DateTimeFormatter format : formats) {
            try {
                return LocalDate.parse(value.trim(), format);
            } catch (DateTimeParseException ignored) {
            }
        }

        throw new IllegalArgumentException(
                "Не удалось распознать дату: " + value
        );
    }

    public static List<Sale> parse() {

        List<Sale> sales = new ArrayList<>();

        InputStream inputStream =
                CsvParser.class.getResourceAsStream(FILE_NAME);

        if (inputStream == null) {
            throw new RuntimeException(
                    "CSV-файл не найден: " + FILE_NAME
            );
        }

        try (InputStreamReader reader =
                     new InputStreamReader(
                             inputStream,
                             StandardCharsets.UTF_8
                     );

             CSVReader csvReader = new CSVReader(reader)) {

            List<String[]> rows = csvReader.readAll();

            for (int i = 1; i < rows.size(); i++) {

                String[] row = rows.get(i);

                if (row.length != 8) {
                    throw new IllegalArgumentException(
                            "Ошибка в строке CSV: " + (i + 1)
                    );
                }

                Sale sale = new Sale(
                        row[0].trim(),
                        row[1].trim(),
                        row[2].trim(),
                        row[3].trim(),
                        row[4].trim(),
                        parseDate(row[5]),
                        Integer.parseInt(row[6].trim()),
                        new BigDecimal(row[7].trim())
                );

                sales.add(sale);
            }

        } catch (IOException | CsvException e) {
            throw new RuntimeException(
                    "Ошибка чтения CSV-файла",
                    e
            );
        }

        System.out.println(
                "CSV успешно прочитан. Записей: " + sales.size()
        );

        return sales;
    }
}
