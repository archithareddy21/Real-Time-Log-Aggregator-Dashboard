package com.example.logagg;

import com.example.logagg.notifier.Notifier;

import java.time.Instant;
import java.util.List;

/**
 * Dispatches to console, stats, and all Notifiers.
 */
public class AlertDispatcher {
    private final List<Notifier> notifiers;
    private final StatsCollector stats;

    public AlertDispatcher(List<Notifier> notifiers, StatsCollector stats) {
        this.notifiers = notifiers;
        this.stats      = stats;
    }

    public void dispatch(List<String> ruleNames, String line) {
        String when = Instant.now().toString();
        String msg  = String.format("[%s] ALERT %s → %s", when, ruleNames, line);
        System.out.println(msg);

        // record for dashboard
        stats.recordAlert(ruleNames, line, when);

        // fan-out to all channels
        for (Notifier n : notifiers) {
            n.notifyAlert(ruleNames, line);
        }
    }
}
