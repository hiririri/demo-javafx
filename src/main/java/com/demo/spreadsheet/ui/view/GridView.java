package com.demo.spreadsheet.ui.view;

import com.demo.spreadsheet.model.ColumnSpec;
import com.demo.spreadsheet.model.ColumnSpec.DataType;
import com.demo.spreadsheet.model.DataRow;
import com.demo.spreadsheet.ui.state.ColumnFilterChange;
import com.demo.spreadsheet.ui.state.SortCommand;
import com.demo.spreadsheet.ui.util.CellStyler;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.controlsfx.control.tableview2.TableColumn2;
import org.controlsfx.control.tableview2.TableView2;

/**
 * View wrapper around TableView2: builds columns, headers (sort buttons + filters) and styling.
 */
public class GridView {
    private static final String[] STYLE_TAGS = new String[]{
            "cell-number", "cell-text", "row-even", "row-odd",
            "row-typea", "row-typeb", "row-typec",
            "value-high", "value-mid", "value-low"
    };

    private final TableView2<DataRow> tableView = new TableView2<>();
    private final Set<String> highlightedIds = new HashSet<>();
    private final Consumer<SortCommand> onSort;
    private final Consumer<ColumnFilterChange> onFilter;
    private final java.util.Map<ColumnSpec, Button> headerButtons = new LinkedHashMap<>();
    private final java.util.Map<ColumnSpec, TextField> filterFields = new LinkedHashMap<>();
    private ColumnSpec activeSort;
    private boolean activeDescending;
    private boolean conditionalFormattingEnabled = true;
    private boolean lastConditionalFormatting = true;
    private long lastRefreshNanos = 0L;

    public GridView(List<ColumnSpec> columnSpecs, Consumer<SortCommand> onSort, Consumer<ColumnFilterChange> onFilter) {
        Objects.requireNonNull(columnSpecs, "columnSpecs");
        this.onSort = onSort;
        this.onFilter = onFilter;
        tableView.setEditable(false);
        tableView.setTableMenuButtonVisible(false);
        buildColumns(columnSpecs);
        applyFixedColumns(2);
        installSortHook();
    }

    public TableView2<DataRow> getView() {
        return tableView;
    }

    public void bindItems(javafx.collections.ObservableList<DataRow> items) {
        tableView.setItems(items);
    }

    /**
     * Refresh only styling/highlighting; avoids recreating the backing list.
     */
    public void refreshStyles(Set<String> idsToHighlight, boolean conditionalFormatting) {
        highlightedIds.clear();
        if (idsToHighlight != null) {
            highlightedIds.addAll(idsToHighlight);
        }
        this.conditionalFormattingEnabled = conditionalFormatting;
        boolean formattingChanged = conditionalFormatting != lastConditionalFormatting;
        long now = System.nanoTime();
        boolean throttleExpired = (now - lastRefreshNanos) > 200_000_000L; // 200ms
        if (formattingChanged || throttleExpired || !highlightedIds.isEmpty()) {
            tableView.refresh();
            lastRefreshNanos = now;
        }
        lastConditionalFormatting = conditionalFormatting;
    }

    private void buildColumns(List<ColumnSpec> specs) {
        tableView.getColumns().clear();
        headerButtons.clear();
        filterFields.clear();
        for (ColumnSpec spec : specs) {
            Button headerBtn = new Button(spec.header());
            headerBtn.setMaxWidth(Double.MAX_VALUE);
            TextField filterField = new TextField();
            filterField.setPromptText("Filtre");
            VBox.setVgrow(filterField, Priority.NEVER);

            TableColumn2<DataRow, Object> col = new TableColumn2<>();
            col.setText(null);
            VBox headerBox = new VBox(2, headerBtn, filterField);
            col.setGraphic(headerBox);
            col.setPrefWidth(spec.prefWidth());
            col.setSortable(true);
            col.setUserData(spec);
            col.visibleProperty().bindBidirectional(spec.visibleProperty());
            col.setCellValueFactory(cellData -> {
                DataRow row = cellData.getValue();
                Object value = row == null ? null : spec.extractor().apply(row);
                if (value instanceof ObservableValue<?> observable) {
                    @SuppressWarnings("unchecked")
                    ObservableValue<Object> ov = (ObservableValue<Object>) observable;
                    return ov;
                }
                return new ReadOnlyObjectWrapper<>(value);
            });
            col.setCellFactory(c -> createCell(spec));
            tableView.getColumns().add(col);

            headerButtons.put(spec, headerBtn);
            filterFields.put(spec, filterField);
            headerBtn.setOnAction(e -> {
                boolean desc = (spec.equals(activeSort)) ? !activeDescending : false;
                if (onSort != null) {
                    onSort.accept(new SortCommand(spec, desc));
                }
            });
            filterField.textProperty().addListener((obs, o, n) -> {
                if (onFilter != null) {
                    onFilter.accept(new ColumnFilterChange(spec, n == null ? "" : n));
                }
            });
        }
    }

    private TableCell<DataRow, Object> createCell(ColumnSpec spec) {
        return new TableCell<>() {
            @Override
            protected void updateItem(Object value, boolean empty) {
                super.updateItem(value, empty);
                setStyle("");
                if (empty || getTableRow() == null) {
                    setText(null);
                    return;
                }
                DataRow row = getTableRow().getItem();
                if (row == null) {
                    setText(null);
                    return;
                }

                applyText(spec, value);
                applyRowStyling(spec, row);
            }

            private void applyText(ColumnSpec spec, Object value) {
                if (spec.dataType() == DataType.NUMBER) {
                    double v = toDouble(value);
                    setText(Double.isFinite(v) ? String.format(Locale.US, "%.2f", v) : "");
                } else {
                    setText(value == null ? "" : Objects.toString(value, ""));
                }
            }

            private void applyRowStyling(ColumnSpec spec, DataRow row) {
                var classes = getStyleClass();
                // Remove any previously applied dynamic classes to avoid accumulation.
                CellStyler.removeDynamicClasses(classes);

                String blinkClass = CellStyler.realtimeBlinkClass(spec, row, highlightedIds);
                if (!blinkClass.isEmpty()) {
                    classes.add(blinkClass);
                    return;
                }

                String typeClass = CellStyler.typeClass(row.getType(), conditionalFormattingEnabled);
                if (!typeClass.isEmpty()) {
                    classes.add(typeClass);
                }

                if (spec.dataType() == DataType.NUMBER) {
                    String numericClass = CellStyler.numericBandClass(
                            toDouble(spec.extractor().apply(row)),
                            conditionalFormattingEnabled);
                    if (!numericClass.isEmpty()) {
                        classes.add(numericClass);
                    }
                }

                if (highlightedIds.contains(row.getId())) {
                    classes.add(CellStyler.highlightClass());
                }
            }

            private double toDouble(Object value) {
                if (value instanceof Number number) {
                    return number.doubleValue();
                }
                try {
                    return Double.parseDouble(Objects.toString(value, ""));
                } catch (NumberFormatException ex) {
                    return Double.NaN;
                }
            }

            private void clearStyles() {
                // no-op: style now set directly via setStyle
            }
        };
    }

    private void installSortHook() {
        tableView.setSortPolicy(tv -> {
            if (onSort == null) {
                return true;
            }
            if (tv.getSortOrder().isEmpty()) {
                return true;
            }
            TableColumn<?, ?> col = tv.getSortOrder().get(0);
            Object ud = col.getUserData();
            if (ud instanceof ColumnSpec spec) {
                boolean desc = col.getSortType() == TableColumn.SortType.DESCENDING;
                onSort.accept(new SortCommand(spec, desc));
            }
            tv.getSortOrder().clear();
            return true;
        });
    }

    public void setSortIndicator(ColumnSpec spec, boolean descending) {
        this.activeSort = spec;
        this.activeDescending = descending;
        headerButtons.forEach((colSpec, btn) -> {
            boolean isActive = spec != null && spec.equals(colSpec);
            String arrow = isActive ? (descending ? " ▼" : " ▲") : "";
            btn.setText(colSpec.header() + arrow);
            if (isActive) {
                btn.setStyle("-fx-background-color: -fx-accent; -fx-text-fill: white; -fx-font-weight: bold;");
            } else {
                btn.setStyle("");
            }
        });
    }

    public void setColumnFilterText(ColumnSpec spec, String text) {
        TextField tf = filterFields.get(spec);
        if (tf != null) {
            tf.setText(text == null ? "" : text);
        }
    }

    private void applyFixedColumns(int count) {
        if (count <= 0) {
            tableView.getFixedColumns().clear();
            return;
        }
        List<TableColumn<DataRow, ?>> cols = tableView.getColumns();
        if (cols.isEmpty()) {
            tableView.getFixedColumns().clear();
            return;
        }
        int fixed = Math.min(count, cols.size());
        tableView.getFixedColumns().setAll(cols.subList(0, fixed));
    }
}

