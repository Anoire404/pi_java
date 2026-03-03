package com.pi.entity;

import com.pi.entities.user;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.Properties;

public class EmailService {
    
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587";
    
    // 🔧 CONFIGURATION EMAIL - NEXORA
    // Mot de passe d'application Gmail créé pour l'application Nexora
    // IMPORTANT: Mot de passe SANS ESPACES pour éviter les erreurs
    
    private static final String EMAIL_FROM = "moattar@esprit.tn";
    private static final String EMAIL_PASSWORD = "nypnioynnqijmxjr"; // Sans espaces!
    
    public void sendWarningEmail(user user, int warningLevel, String toxicContent) {
        String subject;
        String body;
        
        switch (warningLevel) {
            case 1:
                subject = "⚠️ Avertissement - Contenu inapproprié détecté";
                body = buildFirstWarningEmail(user, toxicContent);
                break;
            case 2:
                subject = "⚠️⚠️ Deuxième avertissement - Risque de blocage";
                body = buildSecondWarningEmail(user, toxicContent);
                break;
            case 3:
                subject = "🚫 Compte bloqué - Violation des règles";
                body = buildBlockedEmail(user);
                break;
            default:
                return;
        }
        
        sendEmail(user.getEmail(), subject, body);
    }
    
    private String buildFirstWarningEmail(user user, String toxicContent) {
        return String.format(
            "Bonjour %s,\n\n" +
            "Nous avons détecté un contenu potentiellement inapproprié dans votre dernier message:\n\n" +
            "\"%s\"\n\n" +
            "Nous vous rappelons que notre plateforme encourage des échanges respectueux.\n" +
            "Ceci est votre PREMIER avertissement.\n\n" +
            "Merci de votre compréhension.\n\n" +
            "L'équipe de modération",
            user.getPrenom() + " " + user.getName(),
            toxicContent.length() > 100 ? toxicContent.substring(0, 100) + "..." : toxicContent
        );
    }
    
    private String buildSecondWarningEmail(user user, String toxicContent) {
        return String.format(
            "Bonjour %s,\n\n" +
            "Nous avons à nouveau détecté un contenu inapproprié:\n\n" +
            "\"%s\"\n\n" +
            "Ceci est votre DEUXIÈME avertissement.\n" +
            "⚠️ ATTENTION: Un prochain incident entraînera le BLOCAGE de votre compte.\n\n" +
            "Veuillez respecter les règles de notre communauté.\n\n" +
            "L'équipe de modération",
            user.getPrenom() + " " + user.getName(),
            toxicContent.length() > 100 ? toxicContent.substring(0, 100) + "..." : toxicContent
        );
    }
    
    private String buildBlockedEmail(user user) {
        return String.format(
            "Bonjour %s,\n\n" +
            "Suite à des violations répétées de nos règles de conduite, " +
            "votre compte a été BLOQUÉ.\n\n" +
            "Pour toute réclamation, veuillez contacter notre support.\n\n" +
            "L'équipe de modération",
            user.getPrenom() + " " + user.getName()
        );
    }
    
    private void sendEmail(String to, String subject, String body) {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", SMTP_HOST);
        props.put("mail.smtp.port", SMTP_PORT);
        
        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(EMAIL_FROM, EMAIL_PASSWORD);
            }
        });
        
        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(EMAIL_FROM));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject);
            message.setText(body);
            
            Transport.send(message);
            System.out.println("Email envoyé à: " + to);
            
        } catch (MessagingException e) {
            System.err.println("Erreur envoi email: " + e.getMessage());
        }
    }
}
