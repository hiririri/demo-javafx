package com.demo.spreadsheet.ui.state;

import com.demo.spreadsheet.model.ColumnSpec;

public record SortCommand(ColumnSpec column, boolean descending) {
}

