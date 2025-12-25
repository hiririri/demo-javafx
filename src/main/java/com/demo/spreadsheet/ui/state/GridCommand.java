package com.demo.spreadsheet.ui.state;

public sealed interface GridCommand permits GridCommand.Sort, GridCommand.TypeFilter, GridCommand.ToggleConditional {
    record Sort(SortKey key, boolean descending) implements GridCommand {}
    record TypeFilter(String type) implements GridCommand {}
    record ToggleConditional(boolean enabled) implements GridCommand {}
}

