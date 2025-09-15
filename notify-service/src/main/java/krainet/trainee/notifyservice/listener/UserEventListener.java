package krainet.trainee.notifyservice.listener;

import krainet.trainee.notifyservice.dto.UserEvent;
import krainet.trainee.notifyservice.service.NotificationService;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Log4j2
public class UserEventListener {


    private final NotificationService emailService;
    @Autowired
    public UserEventListener(NotificationService emailService) {
        this.emailService = emailService;
    }
    @RabbitListener(queues = "${app.rabbit.queue}")
    public void handleUserEvent(UserEvent event) {
        var admins = emailService.getAllAdminEmails();
        String subject = "Изменение пользователей";
        String text = "Пользователь " + event.username() + " был " + event.action().toLowerCase() + ".";

        admins.forEach(email -> emailService.sendEmail(email, subject, text));
    }
}
