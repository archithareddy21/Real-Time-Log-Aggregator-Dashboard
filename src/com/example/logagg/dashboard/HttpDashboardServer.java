package com.example.logagg.dashboard;

import com.example.logagg.StatsCollector;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.util.Map;

/**
 * Exposes /, /stats and /alerts over HTTP using JDK HttpServer.
 */
public class HttpDashboardServer {
    private final StatsCollector stats;
    private final HttpServer server;

    public HttpDashboardServer(StatsCollector stats, int port) throws IOException {
        this.stats = stats;
        server = HttpServer.create(new InetSocketAddress(port), 0);

        // Root context: simple HTML landing page
        server.createContext("/", new RootHandler());
        // JSON endpoints
        server.createContext("/stats", new StatsHandler());
        server.createContext("/alerts", new AlertsHandler());

        server.setExecutor(null); // default executor
    }

    public void start() {
        server.start();
        System.out.printf("Dashboard running at http://localhost:%d%n", server.getAddress().getPort());
    }

    public void stop() {
        server.stop(0);
    }

    // Handler for the root path
    private class RootHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            StringBuilder sb = new StringBuilder();
            sb.append("<html>\n");
            sb.append("  <head><title>Log Aggregator Dashboard</title></head>\n");
            sb.append("  <body>\n");
            sb.append("    <h1>Log Aggregator Dashboard</h1>\n");
            sb.append("    <ul>\n");
            sb.append("      <li><a href=\"/stats\">/stats</a></li>\n");
            sb.append("      <li><a href=\"/alerts\">/alerts</a></li>\n");
            sb.append("    </ul>\n");
            sb.append("  </body>\n");
            sb.append("</html>");
            byte[] resp = sb.toString().getBytes("UTF-8");
            exchange.getResponseHeaders().add("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, resp.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(resp);
            }
        }
    }

    // Handler for /stats - returns total lines and alert counts
    private class StatsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            long total = stats.getTotalLines();
            Map<String, Long> map = stats.getAlertCounts();
            String json = "{\"totalLines\":" + total +
                          ",\"alertCounts\":" + JsonUtil.mapToJson(map) +
                          "}";
            byte[] resp = json.getBytes("UTF-8");
            exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
            exchange.sendResponseHeaders(200, resp.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(resp);
            }
        }
    }

    // Handler for /alerts - returns recent alerts
    private class AlertsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String json = JsonUtil.alertsToJson(stats.getRecentAlerts());
            byte[] resp = json.getBytes("UTF-8");
            exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
            exchange.sendResponseHeaders(200, resp.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(resp);
            }
        }
    }
}

