package com.demo.spreadsheet.service;

import com.demo.spreadsheet.model.DataRow;
import java.io.IOException;
import java.util.List;

public interface DataProvider {
    List<DataRow> load() throws IOException;
}

