package com.biit.server.email;

import com.biit.logger.mail.SendEmail;
import com.biit.logger.mail.exceptions.EmailNotSentException;
import com.biit.logger.mail.exceptions.InvalidEmailAddressException;
import com.biit.server.logger.RestServerLogger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Collections;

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

    @Value("${mail.access.account.subject:#{null}}")
    private String mailAccessAccountSubject;


    public void sendAccessAccount(String email, String ip) throws EmailNotSentException, InvalidEmailAddressException {
        if (smtpServer != null && emailUser != null && mailAccessAccountSubject != null && !mailAccessAccountSubject.isBlank()) {
            SendEmail.sendEmail(smtpServer, smtpPort, emailUser, emailPassword, emailSender, Collections.singletonList(email), null,
                    mailCopy != null ? Collections.singletonList(mailCopy) : null, mailAccessAccountSubject,
                    null, "An access to your account '" + email + "' from ip '" + ip + "' has been detected.");
            RestServerLogger.warning(this.getClass(), "An access to account '{}' from ip '{}' has been detected.", email, ip);
        } else {
            RestServerLogger.debug(this.getClass(), "Email settings not set. Emails will be ignored.");
            RestServerLogger.debug(this.getClass(), "Values are smtpServer '{}', emailUser '{}', mailAccessAccountSubject '{}'.",
                    smtpServer, emailUser, mailAccessAccountSubject);
            throw new EmailNotSentException("Email settings not set. Emails will be ignored.");
        }
    }
}
