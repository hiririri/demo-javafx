package com.demo.spreadsheet.ui.state;

import java.util.HashMap;
import java.util.Map;

public class GridState {
    private SortKey sortKey = SortKey.ID;
    private boolean sortDescending = false;
    private String typeFilter = "Tous";
    private boolean conditionalFormatting = true;
    private final Map<String, String> columnFilters = new HashMap<>();

    public SortKey getSortKey() {
        return sortKey;
    }

    public void setSortKey(SortKey sortKey) {
        this.sortKey = sortKey == null ? SortKey.ID : sortKey;
    }

    public boolean isSortDescending() {
        return sortDescending;
    }

    public void setSortDescending(boolean sortDescending) {
        this.sortDescending = sortDescending;
    }

    public String getTypeFilter() {
        return typeFilter;
    }

    public void setTypeFilter(String typeFilter) {
        this.typeFilter = typeFilter == null ? "Tous" : typeFilter;
    }

    public boolean isConditionalFormatting() {
        return conditionalFormatting;
    }

    public void setConditionalFormatting(boolean conditionalFormatting) {
        this.conditionalFormatting = conditionalFormatting;
    }

    public Map<String, String> getColumnFilters() {
        return columnFilters;
    }
}

