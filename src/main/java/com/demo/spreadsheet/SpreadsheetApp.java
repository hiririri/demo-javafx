package com.demo.spreadsheet;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Objects;

import com.demo.spreadsheet.model.DataRow;
import com.demo.spreadsheet.service.CsvDataSource;
import com.demo.spreadsheet.service.DataProvider;
import com.demo.spreadsheet.service.RealtimeValueService;
import com.demo.spreadsheet.ui.controller.GridController;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Duration;
import jfxtras.styles.jmetro.JMetro;
import jfxtras.styles.jmetro.Style;


public class SpreadsheetApp extends Application {
    private RealtimeValueService realtimeService;

    @Override
    public void start(Stage stage) throws Exception {
        ObservableList<DataRow> data = FXCollections.observableArrayList(loadRows());


        GridController controller = new GridController(data);
        Scene scene = new Scene(controller.getView(), 1200, 780);
        new JMetro(Style.LIGHT).setScene(scene);

        URL css = getClass().getResource("/styles.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }

        stage.setTitle("Spreadsheet POC - JavaFX");
        stage.setScene(scene);
        stage.show();

        realtimeService = new RealtimeValueService(data, Duration.seconds(1.5), controller::refreshGrid);
        realtimeService.start();
    }

    @Override
    public void stop() {
        if (realtimeService != null) {
            realtimeService.stop();
        }
    }

    private List<DataRow> loadRows() throws IOException, URISyntaxException {
        URL resourceUrl = Objects.requireNonNull(getClass().getResource("/data.csv"), "data.csv manquant");
        Path path = Paths.get(resourceUrl.toURI());
        DataProvider loader = new CsvDataSource(path);
        return loader.load();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

