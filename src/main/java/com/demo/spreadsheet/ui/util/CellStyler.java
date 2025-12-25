package com.demo.spreadsheet.ui.util;

import com.demo.spreadsheet.model.ColumnSpec;
import com.demo.spreadsheet.model.DataRow;
import java.util.Locale;
import java.util.Set;

public final class CellStyler {
    private CellStyler() {}

    public static String typeBackground(String type, boolean enabled) {
        if (!enabled || type == null) {
            return "";
        }
        return switch (type.toLowerCase(Locale.ROOT)) {
            case "typea" -> "-fx-background-color: " + UiPalette.TYPE_A_BG + ";";
            case "typeb" -> "-fx-background-color: " + UiPalette.TYPE_B_BG + ";";
            case "typec" -> "-fx-background-color: " + UiPalette.TYPE_C_BG + ";";
            default -> "";
        };
    }

    public static String realtimeBlink(ColumnSpec spec, DataRow row, Set<String> highlightedIds) {
        if (spec == null || row == null || highlightedIds == null) {
            return "";
        }
        if (!"RT".equalsIgnoreCase(spec.getId())) {
            return "";
        }
        if (!highlightedIds.contains(row.getId())) {
            return "";
        }
        return "-fx-background-color: " + UiPalette.RT_BLINK_BG + "; -fx-border-color: " + UiPalette.RT_BLINK_BORDER + "; -fx-border-width: 0 0 0 2px;";
    }

    public static String numericBand(double value, boolean enabled) {
        if (!enabled || !Double.isFinite(value)) {
            return "";
        }
        if (value >= 80) {
            return "-fx-text-fill: " + UiPalette.VALUE_HIGH_FG + ";";
        }
        if (value >= 50) {
            return "-fx-text-fill: " + UiPalette.VALUE_MID_FG + ";";
        }
        return "-fx-text-fill: " + UiPalette.VALUE_LOW_FG + ";";
    }

    public static String concatStyles(String... styles) {
        StringBuilder sb = new StringBuilder();
        for (String s : styles) {
            if (s == null || s.isBlank()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(s.trim());
        }
        return sb.toString();
    }
}

