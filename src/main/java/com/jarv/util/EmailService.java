package com.jarv.util;

import com.jarv.server.Config;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Properties;

public class EmailService {

    public static void sendAsync(String to, String subject, String content) {
        new Thread(() -> {
            send(to, subject, content);
        }).start();
    }

    private static void send(String to, String subject, String content) {
        String from = Config.get("mail.from");
        String password = Config.get("mail.password");

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(from, password);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(from));
            message.setRecipients(Message.RecipientType.TO,InternetAddress.parse(to));
            message.setSubject(subject);
            message.setText(content);
            Transport.send(message);
            System.out.println("Mail enviado correctamente a: " + to);
        } catch (MessagingException e) {
            System.out.println("Error enviando email: " + e.getMessage());
        }
    }
}
