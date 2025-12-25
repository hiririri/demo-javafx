package com.demo.spreadsheet.ui.service;

import com.demo.spreadsheet.model.DataRow;
import com.demo.spreadsheet.ui.state.GridState;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;

public class GridFilterService {

    public Predicate<DataRow> buildPredicate(GridState state) {
        String type = state.getTypeFilter();
        Map<String, String> columnFilters = state.getColumnFilters();
        return row -> matchesType(row, type) && matchesColumns(row, columnFilters);
    }

    private boolean matchesType(DataRow row, String type) {
        if (type == null || "Tous".equalsIgnoreCase(type)) {
            return true;
        }
        return type.equalsIgnoreCase(row.getType());
    }

    private boolean matchesColumns(DataRow row, Map<String, String> filters) {
        if (filters == null || filters.isEmpty()) {
            return true;
        }
        for (var entry : filters.entrySet()) {
            String filter = entry.getValue();
            if (filter == null || filter.isEmpty()) {
                continue;
            }
            String value = valueForColumn(row, entry.getKey());
            if (value == null || !value.toLowerCase(Locale.ROOT).contains(filter.toLowerCase(Locale.ROOT))) {
                return false;
            }
        }
        return true;
    }

    private String valueForColumn(DataRow row, String colId) {
        return switch (colId) {
            case "ID" -> row.getId();
            case "NAME" -> row.getName();
            case "TYPE" -> row.getType();
            case "VALUE_A" -> String.valueOf(row.getValueA());
            case "VALUE_B" -> String.valueOf(row.getValueB());
            case "RT" -> String.valueOf(row.getRealtime());
            default -> "";
        };
    }
}

