package com.demo.spreadsheet.ui.controller;

import com.demo.spreadsheet.model.ColumnSpec;
import com.demo.spreadsheet.model.ColumnSpec.Kind;
import com.demo.spreadsheet.model.DataRow;
import com.demo.spreadsheet.ui.state.ColumnFilterChange;
import com.demo.spreadsheet.ui.state.FilterState;
import com.demo.spreadsheet.ui.state.GridState;
import com.demo.spreadsheet.ui.state.SortCommand;
import com.demo.spreadsheet.ui.state.SortKey;
import com.demo.spreadsheet.ui.service.GridFilterService;
import com.demo.spreadsheet.ui.view.GridToolbar;
import com.demo.spreadsheet.ui.view.GridView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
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
 * Controller orchestrates state, filters, sorting and delegates rendering to GridView.
 */
public class GridController {
    private final FilteredList<DataRow> filteredData;
    private final List<ColumnSpec> columnSpecs;
    private final BorderPane root = new BorderPane();
    private final GridView gridView;
    private final Set<String> highlightedIds = new HashSet<>();
    private final GridState gridState = new GridState();
    private final GridFilterService filterService = new GridFilterService();
    private FilterState state = FilterState.defaults();
    private GridToolbar toolbar;
    private Comparator<DataRow> activeComparator = SortKey.ID.comparator();

    public GridController(ObservableList<DataRow> masterData) {
        this.filteredData = new FilteredList<>(masterData, row -> true);
        this.columnSpecs = buildColumns();
        this.gridView = new GridView(columnSpecs, this::onColumnSortRequested, this::onColumnFilterChanged);
        buildUi();
        rebuildGrid(Collections.emptySet());
        gridView.setSortIndicator(mapSortKeyToColumn(state.sortKey()), state.sortDescending());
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
        this.toolbar = new GridToolbar(columnSpecs, this::onStateChanged, this::resetColumns);
        root.setTop(toolbar.getView());
        root.setCenter(gridView.getView());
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
        gridState.getColumnFilters().put(change.column().getId(), change.text().toLowerCase(Locale.ROOT));
        applyFilters();
    }

    private void applyFilters() {
        String selectedType = state.typeFilter();
        gridState.setTypeFilter(selectedType);
        gridState.setConditionalFormatting(state.conditionalFormatting());
        gridState.setSortKey(state.sortKey());
        gridState.setSortDescending(state.sortDescending());

        filteredData.setPredicate(filterService.buildPredicate(gridState));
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

        gridView.refresh(rowsSnapshot, idsToHighlight, state.conditionalFormatting());
        ColumnSpec activeSpec = mapSortKeyToColumn(state.sortKey());
        gridView.setSortIndicator(activeSpec, state.sortDescending());
        toolbar.setRowCount(rowsSnapshot.size());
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

