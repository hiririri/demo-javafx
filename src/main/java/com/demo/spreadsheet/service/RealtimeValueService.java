package com.demo.spreadsheet.service;

import com.demo.spreadsheet.model.DataRow;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.ObservableList;
import javafx.util.Duration;

/**
 * Periodically updates the "real-time" column with random data and notifies the UI.
 */
public class RealtimeValueService {
    private final Timeline timeline;
    private final ObservableList<DataRow> rows;
    private final double updateProbability;

    private static final double DEFAULT_UPDATE_PROBABILITY = 0.35; // update ~35% of rows per tick

    public RealtimeValueService(ObservableList<DataRow> rows, Duration period, Consumer<Set<String>> onTick) {
        this(rows, period, DEFAULT_UPDATE_PROBABILITY, onTick);
    }

    public RealtimeValueService(ObservableList<DataRow> rows,
                                Duration period,
                                double updateProbability,
                                Consumer<Set<String>> onTick) {
        this.rows = rows;
        this.updateProbability = Math.max(0.0, Math.min(1.0, updateProbability));
        this.timeline = new Timeline(new KeyFrame(period, evt -> tick(onTick)));
        this.timeline.setCycleCount(Timeline.INDEFINITE);
    }

    public void start() {
        timeline.play();
    }

    public void stop() {
        timeline.stop();
    }

    private void tick(Consumer<Set<String>> onTick) {
        Set<String> touched = new HashSet<>();
        int updated = 0;
        for (DataRow row : rows) {
            if (ThreadLocalRandom.current().nextDouble() > updateProbability) {
                continue;
            }
            double newValue = ThreadLocalRandom.current().nextDouble(0, 100);
            row.updateRealtime(newValue);
            touched.add(row.getId());
            updated++;
        }
        if (updated == 0 && !rows.isEmpty()) {
            // ensure at least one change so UI can blink
            DataRow row = rows.get(ThreadLocalRandom.current().nextInt(rows.size()));
            row.updateRealtime(ThreadLocalRandom.current().nextDouble(0, 100));
            touched.add(row.getId());
        }
        if (onTick != null) {
            onTick.accept(touched);
        }
    }
}

