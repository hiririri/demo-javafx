package com.demo.spreadsheet.ui.state;

/**
 * Immutable UI state for filters, tri et options de formatage.
 */
public record FilterState(String textFilter,
                          String typeFilter,
                          SortKey sortKey,
                          boolean sortDescending,
                          boolean conditionalFormatting) {

    public static FilterState defaults() {
        return new FilterState("", "Tous", SortKey.ID, false, true);
    }

    public FilterState withTextFilter(String value) {
        return new FilterState(value, typeFilter, sortKey, sortDescending, conditionalFormatting);
    }

    public FilterState withTypeFilter(String value) {
        return new FilterState(textFilter, value, sortKey, sortDescending, conditionalFormatting);
    }

    public FilterState withSortKey(SortKey key) {
        return new FilterState(textFilter, typeFilter, key, sortDescending, conditionalFormatting);
    }

    public FilterState withSortDescending(boolean value) {
        return new FilterState(textFilter, typeFilter, sortKey, value, conditionalFormatting);
    }

    public FilterState withConditionalFormatting(boolean value) {
        return new FilterState(textFilter, typeFilter, sortKey, sortDescending, value);
    }
}

