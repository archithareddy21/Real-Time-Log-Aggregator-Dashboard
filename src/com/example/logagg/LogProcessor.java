package com.example.logagg;

import java.util.List;
import java.util.concurrent.BlockingQueue;

/**
 * Takes lines, updates stats, evaluates rules, then dispatches alerts.
 */
public class LogProcessor implements Runnable {
    private final BlockingQueue<String> queue;
    private final RuleEngine engine;
    private final AlertDispatcher dispatcher;
    private final StatsCollector stats;

    public LogProcessor(BlockingQueue<String> queue,
                        RuleEngine engine,
                        AlertDispatcher dispatcher,
                        StatsCollector stats) {
        this.queue      = queue;
        this.engine     = engine;
        this.dispatcher = dispatcher;
        this.stats      = stats;
    }

    @Override
    public void run() {
        try {
            while (true) {
                String line = queue.take();
                stats.incrementLines();
                List<String> fired = engine.evaluate(line);
                if (!fired.isEmpty()) {
                    dispatcher.dispatch(fired, line);
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
