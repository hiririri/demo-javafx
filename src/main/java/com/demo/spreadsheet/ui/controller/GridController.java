package com.demo.spreadsheet.ui.controller;

import com.demo.spreadsheet.model.ColumnSpec;
import com.demo.spreadsheet.model.ColumnSpec.DataType;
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
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;
import javafx.util.Duration;

/**
 * Controller orchestrates state, filters, sorting and delegates rendering to GridView.
 */
public class GridController {
    private final FilteredList<DataRow> filteredData;
    private final SortedList<DataRow> sortedData;
    private final List<ColumnSpec<?>> columnSpecs;
    private final BorderPane root = new BorderPane();
    private final GridView gridView;
    private final Set<String> highlightedIds = new HashSet<>();
    private final GridState gridState = new GridState();
    private final GridFilterService filterService = new GridFilterService();
    private FilterState state = FilterState.defaults();
    private GridToolbar toolbar;

    public GridController(ObservableList<DataRow> masterData) {
        this.filteredData = new FilteredList<>(masterData, row -> true);
        this.sortedData = new SortedList<>(filteredData);
        this.columnSpecs = buildColumns();
        this.gridView = new GridView(columnSpecs);
        this.gridView.bindItems(sortedData, filteredData);
        buildUi();
        rebuildGrid(Collections.emptySet());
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
            PauseTransition pause = new PauseTransition(Duration.millis(650));
            pause.setOnFinished(e -> {
                highlightedIds.clear();
                gridView.refreshStyles(Collections.emptySet(), state.conditionalFormatting());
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
    }

    private void resetColumns() {
        columnSpecs.forEach(spec -> spec.visible().set(true));
    }

    private void onColumnFilterChanged(ColumnFilterChange change) {
        if (change == null || change.column() == null) {
            return;
        }
        gridState.getColumnFilters().put(change.column().id(), change.text().toLowerCase(Locale.ROOT));
    }

    private static List<ColumnSpec<?>> buildColumns() {
        return List.of(
                new ColumnSpec<>("ID", "ID", 90, DataType.STRING, DataRow::idProperty),
                new ColumnSpec<>("NAME", "Name", 180, DataType.STRING, DataRow::nameProperty),
                new ColumnSpec<>("TYPE", "Type", 90, DataType.STRING, DataRow::typeProperty),
                new ColumnSpec<>("VALUE_A", "Value A", 120, DataType.DOUBLE, DataRow::valueAProperty),
                new ColumnSpec<>("VALUE_B", "Value B", 120, DataType.DOUBLE, DataRow::valueBProperty),
                new ColumnSpec<>("RT", "Real Time", 110, DataType.DOUBLE, DataRow::realTimeProperty)
        );
    }

    private void rebuildGrid(Set<String> idsToHighlight) {
        gridView.refreshStyles(idsToHighlight, state.conditionalFormatting());
        toolbar.setRowCount(sortedData.size());
    }

}

