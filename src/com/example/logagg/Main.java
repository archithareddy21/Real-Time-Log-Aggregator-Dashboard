package com.example.logagg;

import com.example.logagg.dashboard.HttpDashboardServer;
import com.example.logagg.notifier.*;

import java.nio.file.Paths;
import java.util.Arrays;
import java.util.concurrent.*;

/**
 * Wire up: queue, watchers, processors, dashboard, notifiers.
 */
public class Main {
    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            System.err.println("Usage: java -jar logagg.jar <directory>");
            System.exit(1);
        }

        // 1. Shared queue
        BlockingQueue<String> queue = new LinkedBlockingQueue<>(10_000);

        // 2. Stats & Dashboard
        StatsCollector stats = new StatsCollector(100);
        HttpDashboardServer dash = new HttpDashboardServer(stats, 8080);
        dash.start();

        // 3. Rules
        RuleEngine engine = new RuleEngine();
        engine.addRule(new Rule("DatabaseError", "ERROR.*DatabaseConnection"));
        engine.addRule(new Rule("HTTP5xx", "\\b5\\d{2}\\b"));
        engine.addRule(new Rule("NullPointer", "NullPointerException"));

        // 4. Notifiers (configure with your credentials/URLs)
        Notifier email   = new EmailNotifier(
            "smtp.example.com", 587,
            "user@example.com","password",
            "alert@example.com","devops@example.com"
        );
        Notifier sms     = new SMSNotifier(
            "https://sms.api.example/send",
            "API_KEY_HERE",
            "+15551234567"
        );
        Notifier webhook = new WebhookNotifier(
            "https://hooks.example.com/alert"
        );

        AlertDispatcher dispatcher = new AlertDispatcher(
            Arrays.asList(email, sms, webhook),
            stats
        );

        // 5. File watcher
        Thread watcher = new Thread(
            new FileWatcher(Paths.get(args[0]), queue),
            "FileWatcher"
        );
        watcher.setDaemon(true);
        watcher.start();

        // 6. Processor pool
        int workers = Runtime.getRuntime().availableProcessors();
        ExecutorService pool = Executors.newFixedThreadPool(workers);
        for (int i = 0; i < workers; i++) {
            pool.submit(new LogProcessor(queue, engine, dispatcher, stats));
        }

        System.out.printf("Watching %s with %d workers, dashboard at http://localhost:8080%n",
                          args[0], workers);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            dash.stop();
            pool.shutdownNow();
            System.out.println("Shutting down.");
        }));
    }
}
