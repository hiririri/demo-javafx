package com.demo.spreadsheet.model;

import java.util.function.Function;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

/**
 * Column configuration to keep the UI descriptive and SOLID-friendly.
 */
public final class ColumnSpec {
    public enum Kind {
        TEXT,
        NUMBER
    }

    private final String id;
    private final String header;
    private final int prefWidth;
    private final Kind kind;
    private final Function<DataRow, ?> extractor;
    private final BooleanProperty visible = new SimpleBooleanProperty(true);

    public ColumnSpec(String id, String header, int prefWidth, Kind kind, Function<DataRow, ?> extractor) {
        this.id = id;
        this.header = header;
        this.prefWidth = prefWidth;
        this.kind = kind;
        this.extractor = extractor;
    }

    public String getId() {
        return id;
    }

    public String getHeader() {
        return header;
    }

    public int getPrefWidth() {
        return prefWidth;
    }

    public Kind getKind() {
        return kind;
    }

    public Function<DataRow, ?> getExtractor() {
        return extractor;
    }

    public BooleanProperty visibleProperty() {
        return visible;
    }

    public boolean isVisible() {
        return visible.get();
    }
}

