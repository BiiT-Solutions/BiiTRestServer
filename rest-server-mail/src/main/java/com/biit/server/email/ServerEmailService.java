package com.biit.server.email;

import com.biit.logger.mail.SendEmail;
import com.biit.logger.mail.exceptions.EmailNotSentException;
import com.biit.logger.mail.exceptions.InvalidEmailAddressException;
import com.biit.server.logger.EmailServiceLogger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Locale;
import java.util.Objects;

@Service
public class ServerEmailService {

    @Value("${mail.server.smtp.server:#{null}}")
    private String smtpServer;

    @Value("${mail.server.smtp.port:587}")
    private String smtpPort;

    @Value("${mail.server.smtp.username:#{null}}")
    private String emailUser;

    @Value("${mail.server.smtp.password:#{null}}")
    private String emailPassword;

    @Value("${mail.sender:#{null}}")
    private String emailSender;

    @Value("${mail.copy.address:#{null}}")
    private String mailCopy;


    @Value("#{new Boolean('${mail.access.account.enabled}')}")
    private Boolean mailAccessAccountEnabled;

    @Value("${spring.application.name:#{null}}")
    private String applicationName;

    private final EmailSendPool emailSendPool;

    private final MessageSource messageSource;

    public ServerEmailService(EmailSendPool emailSendPool, MessageSource messageSource) {
        this.emailSendPool = emailSendPool;
        this.messageSource = messageSource;
    }


    public void sendAccessAccount(String email, String ip) throws EmailNotSentException, InvalidEmailAddressException {
        if (emailSendPool.getElement(email) == null || !Objects.equals(ip, emailSendPool.getElement(email))) {
            if (smtpServer != null && emailUser != null && mailAccessAccountEnabled != null && mailAccessAccountEnabled) {
                SendEmail.sendEmail(smtpServer, smtpPort, emailUser, emailPassword, emailSender, Collections.singletonList(email), null,
                        mailCopy != null ? Collections.singletonList(mailCopy) : null,
                        messageSource.getMessage("user.access.mail.subject", null, Locale.US),
                        null,
                        messageSource.getMessage("user.access.mail.body", new String[]{email, applicationName, ip}, Locale.US));
                EmailServiceLogger.warning(this.getClass(), "An access to account '{}' at '{}' from ip '{}' has been detected.", email, applicationName, ip);
            } else {
                EmailServiceLogger.debug(this.getClass(), "Email settings not set. Emails will be ignored.");
                EmailServiceLogger.debug(this.getClass(), "Values are smtpServer '{}', emailUser '{}', mailAccessAccountEnabled '{}'.",
                        smtpServer, emailUser, mailAccessAccountEnabled);
                throw new EmailNotSentException("Email settings not set. Emails will be ignored.");
            }
            emailSendPool.addElement(email, ip);
        }
    }
}
