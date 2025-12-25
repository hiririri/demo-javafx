package com.demo.spreadsheet.ui.view;

import com.demo.spreadsheet.model.ColumnSpec;
import com.demo.spreadsheet.ui.state.FilterState;
import com.demo.spreadsheet.ui.state.SortKey;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/**
 * Builds and manages the toolbar UI. Emits filter state changes to the controller.
 */
public class GridToolbar {
    private final List<ColumnSpec> columnSpecs;
    private final Consumer<FilterState> onStateChanged;
    private final Runnable onReset;

    private FilterState state = FilterState.defaults();
    private final javafx.scene.control.ChoiceBox<String> typeFilter = new javafx.scene.control.ChoiceBox<>();
    private final CheckBox conditionalFormatting = new CheckBox("Cond. format");
    private final MenuButton columnsMenu = new MenuButton("Colonnes");
    private final Label statusLabel = new Label();
    private final HBox view;

    public GridToolbar(List<ColumnSpec> columnSpecs,
                       Consumer<FilterState> onStateChanged,
                       Runnable onReset) {
        this.columnSpecs = Objects.requireNonNull(columnSpecs);
        this.onStateChanged = Objects.requireNonNull(onStateChanged);
        this.onReset = Objects.requireNonNull(onReset);
        this.view = buildToolbar();
        syncControlsFromState();
    }

    public Node getView() {
        return view;
    }

    public Label getStatusLabel() {
        return statusLabel;
    }

    public boolean isConditionalFormattingEnabled() {
        return state.conditionalFormatting();
    }

    public void setRowCount(int count) {
        statusLabel.setText(count + " lignes");
    }

    public void setSort(SortKey key, boolean descending) {
        setState(state.withSortKey(key).withSortDescending(descending), true);
        onStateChanged.accept(this.state);
    }

    private HBox buildToolbar() {
        typeFilter.setItems(FXCollections.observableArrayList("Tous", "TypeA", "TypeB", "TypeC"));
        typeFilter.getSelectionModel().select("Tous");
        typeFilter.getSelectionModel().selectedItemProperty().addListener((obs, o, n) ->
                updateState(state.withTypeFilter(n == null ? "Tous" : n)));

        conditionalFormatting.setSelected(true);
        conditionalFormatting.selectedProperty().addListener((obs, o, n) ->
                updateState(state.withConditionalFormatting(Boolean.TRUE.equals(n))));

        buildColumnsMenu();

        Button resetButton = new Button("Reset filtres");
        resetButton.setOnAction(e -> {
            setState(FilterState.defaults(), true);
            onReset.run();
            onStateChanged.accept(state);
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox toolbar = new HBox(8,
                new Label("Type:"), typeFilter,
                new Separator(),
                columnsMenu,
                new Separator(),
                conditionalFormatting,
                spacer,
                statusLabel,
                new Separator(),
                resetButton);
        toolbar.getStyleClass().add("tool-bar");
        toolbar.setPadding(new javafx.geometry.Insets(6, 10, 6, 10));
        return toolbar;
    }

    private void buildColumnsMenu() {
        columnsMenu.getItems().clear();
        for (ColumnSpec spec : columnSpecs) {
            CheckMenuItem item = new CheckMenuItem(spec.getHeader());
            item.selectedProperty().bindBidirectional(spec.visibleProperty());
            item.setOnAction(e -> onStateChanged.accept(state));
            columnsMenu.getItems().add(item);
        }
    }

    private void syncControlsFromState() {
        typeFilter.getSelectionModel().select(state.typeFilter());
        conditionalFormatting.setSelected(state.conditionalFormatting());
    }

    private void setState(FilterState newState, boolean syncControls) {
        this.state = Objects.requireNonNull(newState);
        if (syncControls) {
            syncControlsFromState();
        }
    }

    private void updateState(FilterState newState) {
        setState(newState, false);
        onStateChanged.accept(this.state);
    }
}

