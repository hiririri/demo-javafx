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

    private final FilteredTableView<DataRow> tableView = new FilteredTableView<>();
    private static final Set<String> highlightedIds = new HashSet<>();
    private static boolean conditionalFormattingEnabled = true;
    private static boolean lastConditionalFormatting = true;
    private long lastRefreshNanos = 0L;

    public GridView(List<ColumnSpec<?>> columnSpecs) {
        Objects.requireNonNull(columnSpecs, "columnSpecs");
        tableView.setEditable(false);
        tableView.setTableMenuButtonVisible(true);

        TableFilter.forTableView(tableView).apply();

        buildColumns(tableView, columnSpecs);
        applyFixedColumns(2);
    }

    public TableView2<DataRow> getView() {
        return tableView;
    }

    public void bindItems(ObservableList<DataRow> sortedItems, ObservableList<DataRow> filteredItems) {
        FilteredTableView.configureForFiltering(tableView, filteredItems);
        tableView.setItems(sortedItems);
        if (sortedItems instanceof SortedList<DataRow>) {
            ((SortedList<DataRow>) sortedItems).comparatorProperty().bind(tableView.comparatorProperty());
        }

        if (filteredItems instanceof FilteredList<DataRow>) {
            ((FilteredList<DataRow>) filteredItems).predicateProperty().bind(tableView.predicateProperty());
        }
    }

    public void refreshStyles(Set<String> idsToHighlight, boolean conditionalFormatting) {
        highlightedIds.clear();
        if (idsToHighlight != null) {
            highlightedIds.addAll(idsToHighlight);
        }
        conditionalFormattingEnabled = conditionalFormatting;
        boolean formattingChanged = conditionalFormatting != lastConditionalFormatting;
        long now = System.nanoTime();
        boolean throttleExpired = (now - lastRefreshNanos) > 200_000_000L; // 200ms
        if (formattingChanged || throttleExpired || !highlightedIds.isEmpty()) {
            tableView.refresh();
            lastRefreshNanos = now;
        }
        lastConditionalFormatting = conditionalFormatting;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void buildColumns(FilteredTableView<DataRow> tableView, List<ColumnSpec<?>> columnSpecs) {
        tableView.getColumns().clear();
        for (ColumnSpec<?> spec : columnSpecs) {
            tableView.getColumns().add(createColumn((ColumnSpec) spec));
        }
    }

    public static <T> FilteredTableColumn<DataRow, T> createColumn(ColumnSpec<T> spec) {
        FilteredTableColumn<DataRow, T> col = new FilteredTableColumn<>(spec.header());
        col.setId(spec.id());
        col.setPrefWidth(spec.prefWitdh());
        col.setSortable(true);
        col.setFilterable(true);
        col.setUserData(spec);
        col.setCellValueFactory(cell -> {
            var row = cell.getValue();
            if (row == null) {
                return new ReadOnlyObjectWrapper<>(null);
            }
            ObservableValue<T> observableValue = spec.extractor().apply(cell.getValue());
            return Objects.requireNonNullElse(observableValue, new ReadOnlyObjectWrapper<>(null));
        });
        col.visibleProperty().bindBidirectional(spec.visible());
        col.setCellFactory(c -> createCell(spec));

        SouthFilter<DataRow, T> filterNode = new SouthFilter<>(col, (Class<T>) toValueClass(spec.dataType()));

        FilterMenuButton filterOptionsButton = filterNode.getMenuButton();



        col.setSouthNode(filterNode);

        return col;
    }

    private static Class<?> toValueClass(DataType dataType) {
        switch (dataType) {
            case DOUBLE: return Double.class;
            default: return String.class;
        }
    }

    private static <T> TableCell<DataRow, T> createCell(ColumnSpec<T> spec) {
        return new TableCell<>() {
            @Override
            protected void updateItem(T value, boolean empty) {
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

            private void applyText(ColumnSpec<T> spec, Object value) {
                if (spec.dataType() == DataType.DOUBLE) {
                    double v = toDouble(value);
                    setText(Double.isFinite(v) ? String.format(Locale.US, "%.2f", v) : "");
                } else {
                    setText(value == null ? "" : Objects.toString(value, ""));
                }
            }

            private void applyRowStyling(ColumnSpec<?> spec, DataRow row) {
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

                if (spec.dataType() == DataType.DOUBLE) {
                    String numericClass = CellStyler.numericBandClass(toDouble(spec.extractor().apply(row)), conditionalFormattingEnabled);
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
        };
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
