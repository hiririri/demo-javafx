package com.demo.spreadsheet;

import com.demo.spreadsheet.model.DataRow;
import com.demo.spreadsheet.service.CsvDataSource;
import com.demo.spreadsheet.service.DataProvider;
import com.demo.spreadsheet.service.RealtimeValueService;
import com.demo.spreadsheet.ui.SpreadsheetPresenter;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Objects;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Duration;

public class SpreadsheetApp extends Application {
    private RealtimeValueService realtimeService;

    @Override
    public void start(Stage stage) throws Exception {
        ObservableList<DataRow> data = FXCollections.observableArrayList(loadRows());

        SpreadsheetPresenter presenter = new SpreadsheetPresenter(data);
        Scene scene = new Scene(presenter.getView(), 1200, 780);
        Application.setUserAgentStylesheet(Application.STYLESHEET_MODENA);

        stage.setTitle("Spreadsheet POC - JavaFX");
        stage.setScene(scene);
        stage.show();

        realtimeService = new RealtimeValueService(data, Duration.seconds(1.5), presenter::refreshGrid);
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

