package com.campusepulse.campus_pulse.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @org.springframework.beans.factory.annotation.Value("${campus.mail.enabled:false}")
    private boolean enabled;
    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendEmail(String to, String subject, String body) {

        if (!enabled) return;
        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);

        try {
            mailSender.send(message);
        } catch (org.springframework.mail.MailException ex) {
            org.slf4j.LoggerFactory.getLogger(EmailService.class).warn("Email delivery failed", ex);
        }
    }
    public void sendTestEmail(String recipient) {

        sendEmail(
                recipient,
                "Campus Pulse - Test Email",
                "Congratulations! Your Campus Pulse email service is working."
        );
    }
}