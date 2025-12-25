package com.demo.spreadsheet.service;

import com.demo.spreadsheet.model.DataRow;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.util.Duration;

/**
 * Periodically updates the "real-time" column with random data and notifies the UI.
 */
public class RealtimeValueService {
    private final ObservableList<DataRow> rows;
    private final double updateProbability;
    private final long periodMillis;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "realtime-updater");
        t.setDaemon(true);
        return t;
    });
    private final AtomicBoolean tickPending = new AtomicBoolean(false);
    private volatile boolean running = false;

    private static final double DEFAULT_UPDATE_PROBABILITY = 0.10; // update ~10% of rows per tick to reduce churn

    public RealtimeValueService(ObservableList<DataRow> rows, Duration period, Consumer<Set<String>> onTick) {
        this(rows, period, DEFAULT_UPDATE_PROBABILITY, onTick);
    }

    public RealtimeValueService(ObservableList<DataRow> rows,
                                Duration period,
                                double updateProbability,
                                Consumer<Set<String>> onTick) {
        this.rows = rows;
        this.updateProbability = Math.max(0.0, Math.min(1.0, updateProbability));
        this.periodMillis = Math.max(200L, (long) period.toMillis());
        scheduler.scheduleAtFixedRate(() -> tick(onTick), this.periodMillis, this.periodMillis, TimeUnit.MILLISECONDS);
        running = true;
    }

    public void start() {
        // already started in constructor; no-op
    }

    public void stop() {
        running = false;
        scheduler.shutdownNow();
    }

    private void tick(Consumer<Set<String>> onTick) {
        if (!running) {
            return;
        }
        if (!tickPending.compareAndSet(false, true)) {
            return; // skip if a previous tick is still applying on FX thread
        }

        Platform.runLater(() -> {
            try {
                if (!running || rows.isEmpty()) {
                    return;
                }
                List<Update> updates = new ArrayList<>();
                int updated = 0;
                for (DataRow row : rows) {
                    if (ThreadLocalRandom.current().nextDouble() > updateProbability) {
                        continue;
                    }
                    updates.add(new Update(row, ThreadLocalRandom.current().nextDouble(0, 100)));
                    updated++;
                }
                if (updated == 0 && !rows.isEmpty()) {
                    DataRow row = rows.get(ThreadLocalRandom.current().nextInt(rows.size()));
                    updates.add(new Update(row, ThreadLocalRandom.current().nextDouble(0, 100)));
                }

                Set<String> touched = new HashSet<>();
                for (Update u : updates) {
                    u.row().updateRealtime(u.newValue());
                    touched.add(u.row().getId());
                }
                if (onTick != null && !touched.isEmpty()) {
                    onTick.accept(touched);
                }
            } finally {
                tickPending.set(false);
            }
        });
    }

    private record Update(DataRow row, double newValue) {}
}

