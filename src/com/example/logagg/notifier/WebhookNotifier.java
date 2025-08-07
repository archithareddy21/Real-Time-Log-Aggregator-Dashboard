package com.example.logagg.notifier;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

/**
 * Sends alerts via a webhook (HTTP POST).
 */
public class WebhookNotifier implements Notifier {
    private final String webhookUrl;

    public WebhookNotifier(String webhookUrl) {
        this.webhookUrl = webhookUrl;
    }

    @Override
    public void notifyAlert(List<String> ruleNames, String line) {
        try {
            String payload = String.format(
                "{\"rules\":%s,\"line\":\"%s\"}",
                ruleNames, line.replace("\"", "\\\"")
            );
            HttpURLConnection conn = (HttpURLConnection)
                new URL(webhookUrl).openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(payload.getBytes());
            }
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                System.err.println("WebhookNotifier failed, code=" + code);
            }
        } catch (Exception e) {
            System.err.println("WebhookNotifier error: " + e.getMessage());
        }
    }
}
