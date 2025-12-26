package com.demo.spreadsheet.model;

import java.util.function.Function;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

/**
 * Column configuration to keep the UI descriptive and SOLID-friendly.
 */
public record ColumnSpec<T>(String id,
                         String header,
                         int prefWitdh,
                         DataType dataType,
                         Function<DataRow, ObservableValue<T>> extractor,
                         BooleanProperty visible) {

    public ColumnSpec(String id, String header, int prefWitdh, DataType dataType, Function<DataRow, ObservableValue<T>> extractor) {
        this(id, header, prefWitdh, dataType, extractor, new SimpleBooleanProperty(true));
    }

    public ColumnSpec {
        visible = new SimpleBooleanProperty(true);
    }

    public boolean isVisible() {
        return visible.get();
    }

    public enum DataType {

        STRING, DOUBLE, LONG, BOOLEAN;

    }

}

