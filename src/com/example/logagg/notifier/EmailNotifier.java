package com.example.logagg.notifier;

import jakarta.mail.Authenticator;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.List;
import java.util.Properties;

/**
 * Sends alerts via SMTP (JavaMail).
 */
public class EmailNotifier implements Notifier {
    private final Session session;
    private final String from, to;

    public EmailNotifier(String host, int port,
                         String username, String password,
                         String from, String to) {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", String.valueOf(port));
        session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });
        this.from = from;
        this.to   = to;
    }

    @Override
    public void notifyAlert(List<String> ruleNames, String line) {
        try {
            Message msg = new MimeMessage(session);
            msg.setFrom(new InternetAddress(from));
            msg.setRecipients(
                Message.RecipientType.TO,
                InternetAddress.parse(to)
            );
            msg.setSubject("Alert: " + ruleNames);
            msg.setText("Rules fired: " + ruleNames + "\nLine: " + line);
            Transport.send(msg);
        } catch (MessagingException e) {
            System.err.println("EmailNotifier error: " + e.getMessage());
        }
    }
}
