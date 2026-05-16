package com.ubi.pt.LojaComercial.services;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

import org.hibernate.boot.model.source.internal.hbm.Helper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    
    @Autowired
    private JavaMailSender mailSender;

    public void sentResetPasswordEmail(String recipientEmail, String resetLink) throws MessagingException{
        //inicializar o email
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        //definir quem manda e quem recebe
        helper.setFrom("no-reply@yourcarshop.com");
        helper.setTo(recipientEmail);
        helper.setSubject("Reset Password - Your Car Shop");

        //corpo do email
        String htmlContent = "<h3>Hello!</h3>"
                + "<p>We received your request to reset your password.</p>"
                + "<p>Click the link below to initiate the process:</p>"
                + "<p><a href=\"" + resetLink + "\" style=\"color: #007bff; text-decoration: none; font-weight: bold;\">Change Password</a></p>"
                + "<br>"
                + "<p>If it wasn't you who made this request, ignore this email.</p>"
                + "<p>The link will expire in 1 hour.</p>";
        
        helper.setText(htmlContent, true);

        mailSender.send(message);
    }
}
