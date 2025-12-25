module com.demo.spreadsheet {
    requires javafx.controls;
    requires javafx.graphics;
    requires javafx.base;
    
    requires org.controlsfx.controls;
    requires org.jfxtras.styles.jmetro;

    exports com.demo.spreadsheet;
    exports com.demo.spreadsheet.model;
    exports com.demo.spreadsheet.service;
    exports com.demo.spreadsheet.ui.controller;
    exports com.demo.spreadsheet.ui.state;
    exports com.demo.spreadsheet.ui.service;
    exports com.demo.spreadsheet.ui.util;
    exports com.demo.spreadsheet.ui.view;

    opens com.demo.spreadsheet to javafx.graphics;
    opens com.demo.spreadsheet.model to javafx.base, javafx.graphics;
    opens com.demo.spreadsheet.service to javafx.base;
    opens com.demo.spreadsheet.ui.controller to javafx.graphics;
    opens com.demo.spreadsheet.ui.view to javafx.graphics;
}
