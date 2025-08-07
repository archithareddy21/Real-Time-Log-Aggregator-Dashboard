package com.example.logagg.notifier;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

/**
 * Sends alerts via a generic HTTP-based SMS API.
 */
public class SMSNotifier implements Notifier {
    private final String apiUrl, apiKey, phoneNumber;

    public SMSNotifier(String apiUrl, String apiKey, String phoneNumber) {
        this.apiUrl     = apiUrl;
        this.apiKey     = apiKey;
        this.phoneNumber = phoneNumber;
    }

    @Override
    public void notifyAlert(List<String> ruleNames, String line) {
        try {
            String payload = String.format(
                "{\"to\":\"%s\",\"message\":\"Alert %s: %s\"}",
                phoneNumber, ruleNames, line
            );
            HttpURLConnection conn = (HttpURLConnection)
                new URL(apiUrl).openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + apiKey);
            conn.setDoOutput(true);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(payload.getBytes());
            }
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                System.err.println("SMSNotifier failed, code=" + code);
            }
        } catch (Exception e) {
            System.err.println("SMSNotifier error: " + e.getMessage());
        }
    }
}
