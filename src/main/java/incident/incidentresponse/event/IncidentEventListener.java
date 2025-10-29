package incident.incidentresponse.event;

import incident.incidentresponse.entity.Incident;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class IncidentEventListener {

    private static final Logger logger = LoggerFactory.getLogger(IncidentEventListener.class);

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String fromEmail;

    @Value("${notification.email.to:}")
    private String toEmail;

    @EventListener
    public void handleIncidentCreated(IncidentCreatedEvent event) {
        Incident incident = event.getIncident();
        logger.info("New incident: ID={}, Type={}", incident.getId(), incident.getType());

        // Only send email if fully configured
        if (mailSender != null && fromEmail != null && !fromEmail.isEmpty() && toEmail != null && !toEmail.isEmpty()) {
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom(fromEmail);
                message.setTo(toEmail);
                message.setSubject("New Cybercrime Incident");
                message.setText("ID: " + incident.getId() + "\nType: " + incident.getType() + "\nDescription: " + incident.getDescription());
                mailSender.send(message);
                logger.info("Email sent for ID={}", incident.getId());
            } catch (Exception e) {
                logger.warn("Failed to send email: {}", e.getMessage());
            }
        } else {
            logger.info("Email not configured — skipping notification");
        }
    }
}