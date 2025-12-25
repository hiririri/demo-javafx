package com.demo.spreadsheet.ui;

import com.demo.spreadsheet.model.ColumnSpec;
import com.demo.spreadsheet.model.ColumnSpec.Kind;
import com.demo.spreadsheet.model.DataRow;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.controlsfx.control.tableview2.TableColumn2;
import org.controlsfx.control.tableview2.TableView2;

/**
 * Renders data into a ControlsFX TableView2 (supports column reordering and fixed columns).
 */
public class TableView2Renderer {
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

    public TableView2Renderer(List<ColumnSpec> columnSpecs, Consumer<SortCommand> onSort, Consumer<ColumnFilterChange> onFilter) {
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

    /**
     * Updates the displayed rows and highlight state.
     */
    public void refresh(List<DataRow> rows, Set<String> idsToHighlight, boolean conditionalFormatting) {
        highlightedIds.clear();
        if (idsToHighlight != null) {
            highlightedIds.addAll(idsToHighlight);
        }
        this.conditionalFormattingEnabled = conditionalFormatting;
        tableView.setItems(FXCollections.observableArrayList(rows));
        tableView.refresh(); // force redraw so realtime values show even when not selected
    }

    private void buildColumns(List<ColumnSpec> specs) {
        tableView.getColumns().clear();
        headerButtons.clear();
        filterFields.clear();
        for (ColumnSpec spec : specs) {
            Button headerBtn = new Button(spec.getHeader());
            headerBtn.setMaxWidth(Double.MAX_VALUE);
            TextField filterField = new TextField();
            filterField.setPromptText("Filtre");
            VBox.setVgrow(filterField, Priority.NEVER);

            TableColumn2<DataRow, Object> col = new TableColumn2<>();
            col.setText(null); // using graphic instead
            VBox headerBox = new VBox(2, headerBtn, filterField);
            col.setGraphic(headerBox);
            col.setPrefWidth(spec.getPrefWidth());
            col.setSortable(true); // allow header click; real sort delegated via sortPolicy
            col.setUserData(spec);
            col.visibleProperty().bindBidirectional(spec.visibleProperty());
            col.setCellValueFactory(cellData -> {
                DataRow row = cellData.getValue();
                Object value = row == null ? null : spec.getExtractor().apply(row);
                return new javafx.beans.property.SimpleObjectProperty<>(value);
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
                clearStyles();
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
                if (spec.getKind() == Kind.NUMBER) {
                    double v = toDouble(value);
                    setText(Double.isFinite(v) ? String.format(Locale.US, "%.2f", v) : "");
                    getStyleClass().add("cell-number");
                    if (conditionalFormattingEnabled && Double.isFinite(v)) {
                        if (v >= 80) {
                            getStyleClass().add("value-high");
                        } else if (v >= 50) {
                            getStyleClass().add("value-mid");
                        } else {
                            getStyleClass().add("value-low");
                        }
                    }
                } else {
                    setText(value == null ? "" : Objects.toString(value, ""));
                    getStyleClass().add("cell-text");
                }
            }

            private void applyRowStyling(ColumnSpec spec, DataRow row) {
                int index = getIndex();
                getStyleClass().add((index % 2 == 0) ? "row-even" : "row-odd");

                String typeClass = "row-" + row.getType().toLowerCase(Locale.ROOT);
                getStyleClass().add(typeClass);

                String baseStyle = styleForType(row.getType());
                if (!baseStyle.isEmpty()) {
                    setStyle(baseStyle);
                }

                if (isRealtimeColumn(spec) && highlightedIds.contains(row.getId())) {
                    setStyle("-fx-background-color: #fff4ce; -fx-border-color: #ffb900; -fx-border-width: 0 0 0 2px;");
                } else if (highlightedIds.contains(row.getId())) {
                    String base = getStyle();
                    setStyle(base + (base.isEmpty() ? "" : " ")
                            + "-fx-border-color: orange; -fx-border-width: 0 0 0 3px;");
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
                getStyleClass().removeIf(cls -> {
                    for (String tag : STYLE_TAGS) {
                        if (cls.equals(tag)) {
                            return true;
                        }
                    }
                    return false;
                });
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
            tv.getSortOrder().clear(); // we delegate sort to presenter
            return true;
        });
    }

    private boolean isRealtimeColumn(ColumnSpec spec) {
        return spec != null && "RT".equalsIgnoreCase(spec.getId());
    }

    private String styleForType(String type) {
        if (!conditionalFormattingEnabled || type == null) {
            return "";
        }
        String t = type.toLowerCase(Locale.ROOT);
        return switch (t) {
            case "typea" -> "-fx-background-color: rgba(0,120,215,0.15);";
            case "typeb" -> "-fx-background-color: rgba(156,39,176,0.15);";
            case "typec" -> "-fx-background-color: rgba(0,150,136,0.15);";
            default -> "";
        };
    }

    public void setSortIndicator(ColumnSpec spec, boolean descending) {
        this.activeSort = spec;
        this.activeDescending = descending;
        headerButtons.forEach((colSpec, btn) -> {
            boolean isActive = spec != null && spec.equals(colSpec);
            String arrow = isActive ? (descending ? " ▼" : " ▲") : "";
            btn.setText(colSpec.getHeader() + arrow);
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

