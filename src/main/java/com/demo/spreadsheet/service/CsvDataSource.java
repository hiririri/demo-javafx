package com.demo.spreadsheet.service;

import com.demo.spreadsheet.model.DataRow;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Simple CSV/semicolon loader used by the POC.
 */
public class CsvDataSource implements DataProvider {
    private final Path path;

    public CsvDataSource(Path path) {
        this.path = path;
    }

    @Override
    public List<DataRow> load() throws IOException {
        List<DataRow> rows = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            boolean headerSkipped = false;
            while ((line = reader.readLine()) != null) {
                if (!headerSkipped) {
                    headerSkipped = true;
                    continue;
                }
                String[] parts = line.split(";");
                if (parts.length < 6) {
                    continue;
                }
                String id = parts[0].trim();
                String name = parts[1].trim();
                String type = parts[2].trim();
                double valueA = parseDouble(parts[3]);
                double valueB = parseDouble(parts[4]);
                double realtime = parseDouble(parts[5]);
                rows.add(new DataRow(id, name, type, valueA, valueB, realtime));
            }
        }
        return rows;
    }

    private double parseDouble(String token) {
        try {
            return Double.parseDouble(token.trim().replace(",", "."));
        } catch (NumberFormatException ex) {
            return Double.NaN;
        }
    }
}

