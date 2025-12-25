package com.demo.spreadsheet.ui.util;

import com.demo.spreadsheet.model.ColumnSpec;
import com.demo.spreadsheet.model.DataRow;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;

public final class CellStyler {
    public static final String CLASS_TYPE_A = "cell-typea";
    public static final String CLASS_TYPE_B = "cell-typeb";
    public static final String CLASS_TYPE_C = "cell-typec";
    public static final String CLASS_VALUE_HIGH = "cell-val-high";
    public static final String CLASS_VALUE_MID = "cell-val-mid";
    public static final String CLASS_VALUE_LOW = "cell-val-low";
    public static final String CLASS_RT_BLINK = "cell-rt-blink";
    public static final String CLASS_HIGHLIGHT = "cell-highlight";

    /** All dynamic classes applied to table cells; used to cleanly reset state. */
    public static final String[] DYNAMIC_CLASSES = new String[]{
            CLASS_TYPE_A, CLASS_TYPE_B, CLASS_TYPE_C,
            CLASS_VALUE_HIGH, CLASS_VALUE_MID, CLASS_VALUE_LOW,
            CLASS_RT_BLINK, CLASS_HIGHLIGHT
    };

    private CellStyler() {}

    public static String typeClass(String type, boolean enabled) {
        if (!enabled || type == null) {
            return "";
        }
        return switch (type.toLowerCase(Locale.ROOT)) {
            case "typea" -> CLASS_TYPE_A;
            case "typeb" -> CLASS_TYPE_B;
            case "typec" -> CLASS_TYPE_C;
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
        return CLASS_RT_BLINK;
    }

    public static String numericBandClass(double value, boolean enabled) {
        if (!enabled || !Double.isFinite(value)) {
            return "";
        }
        if (value >= 80) {
            return CLASS_VALUE_HIGH;
        }
        if (value >= 50) {
            return CLASS_VALUE_MID;
        }
        return CLASS_VALUE_LOW;
    }

    public static String highlightClass() {
        return CLASS_HIGHLIGHT;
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

    public static boolean removeDynamicClasses(javafx.collections.ObservableList<String> classes) {
        return classes.removeAll(Arrays.asList(DYNAMIC_CLASSES));
    }
}

