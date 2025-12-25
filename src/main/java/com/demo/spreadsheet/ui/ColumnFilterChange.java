package com.demo.spreadsheet.ui;

import com.demo.spreadsheet.model.ColumnSpec;

public record ColumnFilterChange(ColumnSpec column, String text) {
}

