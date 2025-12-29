package com.shreyasnandurkar.TicketingSystem.event;

import com.shreyasnandurkar.TicketingSystem.service.EmailService;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class TicketEventListener {

    private final EmailService emailService;

    public TicketEventListener(EmailService emailService) {
        this.emailService = emailService;
    }

    @Async
    @EventListener
    public void handleTicketCreatedEvent(TicketCreatedEvent event) {
        String userMail = event.getTicket().getUser().getEmail();
        String subject = "Ticket Created: " + event.getTicket().getTicketId();
        String body = "Dear " + event.getTicket().getUser().getUsername() + ",\n\n" +
                "Your ticket has been created successfully.\n" +
                "Title: " + event.getTicket().getTitle() + "\n\n" +
                "Best Regards,\nSupport Team";

        emailService.sendMail(userMail, subject, body);
    }
}
