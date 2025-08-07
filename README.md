# Real-Time Log Aggregator & Dashboard

## Overview
A Java application that:
- Watches a directory of log files
- Applies alerting rules (regex-based)
- Exposes a simple HTTP dashboard (`/`, `/stats`, `/alerts`)
- Prints alerts to the console

## Build & Run

1. **Compile**  
   ```bash
   javac -d out -cp "lib/*" \
     src/com/example/logagg/*.java \
     src/com/example/logagg/notifier/*.java \
     src/com/example/logagg/dashboard/*.java
2. Package

    jar cfe logagg.jar com.example.logagg.Main -C out .
3. Run

    java -cp "logagg.jar;lib/*" com.example.logagg.Main /path/to/logs
Usage
Append log lines that match your rules (e.g. ERROR.*DatabaseConnection).

Visit http://localhost:8080/ for a landing page.

Check JSON at /stats and /alerts.