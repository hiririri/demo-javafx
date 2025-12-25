module com.demo.spreadsheet {
    requires javafx.controls;
    requires javafx.graphics;
    requires javafx.base;
    
    requires org.controlsfx.controls;

    exports com.demo.spreadsheet;
    exports com.demo.spreadsheet.model;
    exports com.demo.spreadsheet.service;
    exports com.demo.spreadsheet.ui;

    opens com.demo.spreadsheet to javafx.graphics;
    opens com.demo.spreadsheet.model to javafx.base, javafx.graphics;
    opens com.demo.spreadsheet.service to javafx.base;
    opens com.demo.spreadsheet.ui to javafx.graphics;
}
