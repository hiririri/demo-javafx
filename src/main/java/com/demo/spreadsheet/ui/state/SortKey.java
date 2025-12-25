package com.demo.spreadsheet.ui.state;

import com.demo.spreadsheet.model.DataRow;
import java.util.Comparator;

public enum SortKey {
    ID("ID", Comparator.comparing(DataRow::getId)),
    NAME("Nom", Comparator.comparing(DataRow::getName)),
    TYPE("Type", Comparator.comparing(DataRow::getType)),
    VALUE_A("Valeur A", Comparator.comparing(DataRow::getValueA)),
    VALUE_B("Valeur B", Comparator.comparing(DataRow::getValueB)),
    RT("Temps réel", Comparator.comparing(DataRow::getRealtime));

    private final String label;
    private final Comparator<DataRow> comparator;

    SortKey(String label, Comparator<DataRow> comparator) {
        this.label = label;
        this.comparator = comparator;
    }

    public Comparator<DataRow> comparator() {
        return comparator;
    }

    @Override
    public String toString() {
        return label;
    }
}

