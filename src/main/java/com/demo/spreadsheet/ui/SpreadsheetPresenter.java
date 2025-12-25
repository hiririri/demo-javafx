package com.demo.spreadsheet.ui;

import com.demo.spreadsheet.model.ColumnSpec;
import com.demo.spreadsheet.model.ColumnSpec.Kind;
import com.demo.spreadsheet.model.DataRow;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;
import javafx.util.Duration;

/**
 * Presentation/controller layer for the spreadsheet POC.
 */
public class SpreadsheetPresenter {
    private final FilteredList<DataRow> filteredData;
    private final List<ColumnSpec> columnSpecs;
    private final java.util.Map<String, String> columnFilters = new HashMap<>();
    private final BorderPane root = new BorderPane();
    private final TableView2Renderer tableRenderer;
    private final Set<String> highlightedIds = new HashSet<>();
    private FilterState state = FilterState.defaults();
    private SpreadsheetToolbar toolbar;
    private Comparator<DataRow> activeComparator = SortKey.ID.comparator();

    public SpreadsheetPresenter(ObservableList<DataRow> masterData) {
        this.filteredData = new FilteredList<>(masterData, row -> true);
        this.columnSpecs = buildColumns();
        this.tableRenderer = new TableView2Renderer(columnSpecs, this::onColumnSortRequested, this::onColumnFilterChanged);
        buildUi();
        rebuildGrid(Collections.emptySet());
        tableRenderer.setSortIndicator(mapSortKeyToColumn(state.sortKey()), state.sortDescending());
    }

    public Parent getView() {
        return root;
    }

    public void refreshGrid(Set<String> idsToHighlight) {
        highlightedIds.clear();
        highlightedIds.addAll(idsToHighlight);
        rebuildGrid(idsToHighlight);

        if (!idsToHighlight.isEmpty()) {
            // remove highlight after a short delay to create a blinking effect
            javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(Duration.millis(650));
            pause.setOnFinished(e -> {
                highlightedIds.clear();
                rebuildGrid(Collections.emptySet());
            });
            pause.play();
        }
    }

    private void buildUi() {
        root.setPadding(new Insets(8));
        this.toolbar = new SpreadsheetToolbar(columnSpecs, this::onStateChanged, this::resetColumns);
        root.setTop(toolbar.getView());
        root.setCenter(tableRenderer.getView());
    }

    private void onStateChanged(FilterState newState) {
        this.state = Objects.requireNonNullElse(newState, FilterState.defaults());
        this.activeComparator = this.state.sortKey().comparator();
        applyFilters();
    }

    private void resetColumns() {
        columnSpecs.forEach(spec -> spec.visibleProperty().set(true));
    }

    private void onColumnSortRequested(SortCommand cmd) {
        if (cmd == null || cmd.column() == null) {
            return;
        }
        SortKey key = mapColumnToSortKey(cmd.column());
        if (key == null) {
            return;
        }
        toolbar.setSort(key, cmd.descending());
    }

    private void onColumnFilterChanged(ColumnFilterChange change) {
        if (change == null || change.column() == null) {
            return;
        }
        columnFilters.put(change.column().getId(), change.text().toLowerCase(Locale.ROOT));
        applyFilters();
    }

    private void applyFilters() {
        String selectedType = state.typeFilter();
        filteredData.setPredicate(row -> {
            boolean matchesText = matchesAllColumnFilters(row);
            boolean matchesType = selectedType == null
                    || "Tous".equals(selectedType)
                    || selectedType.equalsIgnoreCase(row.getType());
            return matchesText && matchesType;
        });
        rebuildGrid(Collections.emptySet());
    }

    private List<ColumnSpec> buildColumns() {
        List<ColumnSpec> specs = new ArrayList<>();
        specs.add(new ColumnSpec("ID", "ID", 90, Kind.TEXT, DataRow::getId));
        specs.add(new ColumnSpec("NAME", "Nom", 180, Kind.TEXT, DataRow::getName));
        specs.add(new ColumnSpec("TYPE", "Type", 90, Kind.TEXT, DataRow::getType));
        specs.add(new ColumnSpec("VALUE_A", "Valeur A", 120, Kind.NUMBER, DataRow::getValueA));
        specs.add(new ColumnSpec("VALUE_B", "Valeur B", 120, Kind.NUMBER, DataRow::getValueB));
        specs.add(new ColumnSpec("RT", "Temps réel", 110, Kind.NUMBER, DataRow::getRealtime));
        return specs;
    }

    private void rebuildGrid(Set<String> idsToHighlight) {
        List<ColumnSpec> visibleCols = columnSpecs.stream()
                .filter(ColumnSpec::isVisible)
                .toList();

        List<DataRow> rowsSnapshot = filteredData.stream()
                .sorted(activeComparator)
                .collect(Collectors.toCollection(ArrayList::new));

        if (state.sortDescending()) {
            Collections.reverse(rowsSnapshot);
        }

        tableRenderer.refresh(rowsSnapshot, idsToHighlight, state.conditionalFormatting());
        ColumnSpec activeSpec = mapSortKeyToColumn(state.sortKey());
        tableRenderer.setSortIndicator(activeSpec, state.sortDescending());
        toolbar.setRowCount(rowsSnapshot.size());
    }

    private boolean matchesAllColumnFilters(DataRow row) {
        for (var entry : columnFilters.entrySet()) {
            String colId = entry.getKey();
            String filter = entry.getValue();
            if (filter == null || filter.isEmpty()) {
                continue;
            }
            String value = switch (colId) {
                case "ID" -> row.getId();
                case "NAME" -> row.getName();
                case "TYPE" -> row.getType();
                case "VALUE_A" -> String.valueOf(row.getValueA());
                case "VALUE_B" -> String.valueOf(row.getValueB());
                case "RT" -> String.valueOf(row.getRealtime());
                default -> "";
            };
            if (value == null || !value.toLowerCase(Locale.ROOT).contains(filter)) {
                return false;
            }
        }
        return true;
    }

    private SortKey mapColumnToSortKey(ColumnSpec spec) {
        return switch (spec.getId()) {
            case "ID" -> SortKey.ID;
            case "NAME" -> SortKey.NAME;
            case "TYPE" -> SortKey.TYPE;
            case "VALUE_A" -> SortKey.VALUE_A;
            case "VALUE_B" -> SortKey.VALUE_B;
            case "RT" -> SortKey.RT;
            default -> null;
        };
    }

    private ColumnSpec mapSortKeyToColumn(SortKey key) {
        if (key == null) {
            return null;
        }
        return columnSpecs.stream()
                .filter(c -> mapColumnToSortKey(c) == key)
                .findFirst()
                .orElse(null);
    }
}

