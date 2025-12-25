package com.demo.spreadsheet.model;

import java.util.function.Function;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

/**
 * Column configuration to keep the UI descriptive and SOLID-friendly.
 */
public record ColumnSpec(
        String id,
        String header,
        int prefWidth,
        DataType dataType,
        Function<DataRow, ?> extractor,
        BooleanProperty visible) {

    public enum DataType {
        TEXT,
        NUMBER
    }

    public ColumnSpec(String id, String header, int prefWidth, DataType dataType, Function<DataRow, ?> extractor) {
        this(id, header, prefWidth, dataType, extractor, new SimpleBooleanProperty(true));
    }

    public BooleanProperty visibleProperty() {
        return visible;
    }

    public boolean isVisible() {
        return visible.get();
    }
}

