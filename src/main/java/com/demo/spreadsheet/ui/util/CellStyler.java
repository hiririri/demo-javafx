package com.demo.spreadsheet.ui.util;

import com.demo.spreadsheet.model.ColumnSpec;
import com.demo.spreadsheet.model.DataRow;
import java.util.Locale;
import java.util.Set;

public final class CellStyler {
    private CellStyler() {}

    public static String typeClass(String type, boolean enabled) {
        if (!enabled || type == null) {
            return "";
        }
        return switch (type.toLowerCase(Locale.ROOT)) {
            case "typea" -> "row-typea";
            case "typeb" -> "row-typeb";
            case "typec" -> "row-typec";
            default -> "";
        };
    }

    public static String realtimeBlinkClass(ColumnSpec spec, DataRow row, Set<String> highlightedIds) {
        if (spec == null || row == null || highlightedIds == null) {
            return "";
        }
        if (!"RT".equalsIgnoreCase(spec.id())) {
            return "";
        }
        if (!highlightedIds.contains(row.getId())) {
            return "";
        }
        return "rt-blink";
    }

    public static String numericClass(double value, boolean enabled) {
        if (!enabled || !Double.isFinite(value)) {
            return "";
        }
        if (value >= 80) {
            return "value-high";
        }
        if (value >= 50) {
            return "value-mid";
        }
        return "value-low";
    }
}

