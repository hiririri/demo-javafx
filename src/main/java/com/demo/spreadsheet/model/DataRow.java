package com.demo.spreadsheet.model;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.LongProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/**
 * Domain object representing a row in the spreadsheet.
 * Uses a record to keep the data-carrier semantics while still exposing JavaFX properties.
 */
public record DataRow(StringProperty id,
                      StringProperty name,
                      StringProperty type,
                      DoubleProperty valueA,
                      DoubleProperty valueB,
                      DoubleProperty realtime,
                      LongProperty lastUpdatedNanos) {

    public DataRow(String id, String name, String type, double valueA, double valueB, double realtime) {
        this(new SimpleStringProperty(id),
                new SimpleStringProperty(name),
                new SimpleStringProperty(type),
                new SimpleDoubleProperty(valueA),
                new SimpleDoubleProperty(valueB),
                new SimpleDoubleProperty(realtime),
                new SimpleLongProperty(System.nanoTime()));
    }

    public String getId() {
        return id.get();
    }

    public StringProperty idProperty() {
        return id;
    }

    public String getName() {
        return name.get();
    }

    public StringProperty nameProperty() {
        return name;
    }

    public String getType() {
        return type.get();
    }

    public StringProperty typeProperty() {
        return type;
    }

    public double getValueA() {
        return valueA.get();
    }

    public DoubleProperty valueAProperty() {
        return valueA;
    }

    public double getValueB() {
        return valueB.get();
    }

    public DoubleProperty valueBProperty() {
        return valueB;
    }

    public double getRealtime() {
        return realtime.get();
    }

    public DoubleProperty realtimeProperty() {
        return realtime;
    }

    public long getLastUpdatedNanos() {
        return lastUpdatedNanos.get();
    }

    public LongProperty lastUpdatedNanosProperty() {
        return lastUpdatedNanos;
    }

    /**
     * Update real-time value and record update timestamp for UI highlighting.
     */
    public void updateRealtime(double newValue) {
        this.realtime.set(newValue);
        this.lastUpdatedNanos.set(System.nanoTime());
    }
}

