package model;

import events.EventListener;
import model.Product;
import model.User;

import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;

public class NotificationService implements EventListener {

    private final String SENDER_EMAIL = "pers.project.testing.2026@gmail.com";
    private final String SENDER_APP_PASSWORD = "qgze ogtn ytsn sbnk";

    private final String RECIPIENT_EMAIL = "dolhacatalin83@gmail.com";

    @Override
    public void update(String eventType, Product product, User user) {
        if (user != null) {
            System.out.println("Attempting to send real email via SMTP...");
            sendRealEmail(eventType, product, user);
        }
    }

    private void sendRealEmail(String eventType, Product product, User user) {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(SENDER_EMAIL, SENDER_APP_PASSWORD);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(SENDER_EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(RECIPIENT_EMAIL));

            message.setSubject("System Alert: Menu Updated by " + user.getUsername());

            String body = "Hello,\n\n"
                    + "The restaurant menu has been updated.\n"
                    + "Action: " + eventType.toUpperCase() + "\n"
                    + "Product: " + product.getName() + " ($" + product.getPrice() + ")\n\n"
                    + "Regards,\nFood Delivery System Auto-Notifier";

            message.setText(body);

            Transport.send(message);
            System.out.println("SUCCESS! Real email sent to " + RECIPIENT_EMAIL);

        } catch (MessagingException e) {
            System.err.println("FAILED to send email.");
            e.printStackTrace();
        }
    }
}