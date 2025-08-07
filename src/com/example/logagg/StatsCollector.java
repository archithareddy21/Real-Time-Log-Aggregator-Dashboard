package com.example.logagg;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.LongAdder;

/**
 * Thread-safe collector for total lines, per-rule counts, and recent alerts.
 */
public class StatsCollector {
    private final LongAdder totalLines = new LongAdder();
    private final Map<String,LongAdder> alertCounts = new ConcurrentHashMap<>();
    private final Queue<Alert> recentAlerts;
    private final int maxRecent;

    public StatsCollector(int maxRecent) {
        this.maxRecent = maxRecent;
        this.recentAlerts = new ConcurrentLinkedQueue<>();
    }

    public void incrementLines() {
        totalLines.increment();
    }

    public void recordAlert(List<String> ruleNames, String line, String timestamp) {
        ruleNames.forEach(r -> 
            alertCounts.computeIfAbsent(r, k->new LongAdder()).increment()
        );
        Alert a = new Alert(ruleNames, line, timestamp);
        recentAlerts.add(a);
        while (recentAlerts.size() > maxRecent) {
            recentAlerts.poll();
        }
    }

    public long getTotalLines() {
        return totalLines.sum();
    }

    public Map<String,Long> getAlertCounts() {
        Map<String,Long> result = new HashMap<>();
        alertCounts.forEach((k,v) -> result.put(k, v.sum()));
        return result;
    }

    public List<Alert> getRecentAlerts() {
        return new ArrayList<>(recentAlerts);
    }

    public static class Alert {
        public final List<String> rules;
        public final String line, timestamp;
        public Alert(List<String> rules, String line, String timestamp) {
            this.rules     = rules;
            this.line      = line;
            this.timestamp = timestamp;
        }
    }
}
