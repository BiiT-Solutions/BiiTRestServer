package com.biit.server.email;

/*-
 * #%L
 * Rest Server Mail Features
 * %%
 * Copyright (C) 2021 - 2025 BiiT Sourcing Solutions S.L.
 * %%
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 * #L%
 */

import com.biit.logger.mail.SendEmail;
import com.biit.logger.mail.exceptions.EmailNotSentException;
import com.biit.logger.mail.exceptions.InvalidEmailAddressException;
import com.biit.server.logger.EmailServiceLogger;
import com.biit.utils.file.FileReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

import java.io.FileNotFoundException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

@Service
public class ServerEmailService {

    private static final String USER_ACCESS_EMAIL_TEMPLATE = "email-templates/cauldron.html";

    protected static final String EMAIL_TITLE_TAG = "EMAIL:TITLE";
    protected static final String EMAIL_SUBTITLE_TAG = "EMAIL:SUBTITLE";
    protected static final String EMAIL_BODY_TAG = "EMAIL:PARAGRAPH_1";
    protected static final String EMAIL_SECOND_PARAGRAPH = "EMAIL:PARAGRAPH_2";
    protected static final String EMAIL_FOOTER_TAG = "EMAIL:FOOTER";

    @Value("#{new Boolean('${mail.server.enabled:true}')}")
    private boolean mailEnabled;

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
    private List<String> mailCopy;

    @Value("${mail.hidden.copy.address:#{null}}")
    private List<String> mailHiddenCopy;

    @Value("${mail.access.account.enabled:false}")
    private boolean mailAccessAccountEnabled;

    @Value("${spring.application.name:#{null}}")
    private String applicationName;

    @Value("${server.domain:#{null}}")
    private String serverDomain;

    private final EmailSendPool emailSendPool;

    private final MessageSource messageSource;

    private final Locale locale = Locale.ENGLISH;

    public ServerEmailService(Optional<EmailSendPool> emailSendPool, MessageSource messageSource) {
        this.emailSendPool = emailSendPool.orElse(null);
        this.messageSource = messageSource;
    }


    public void sendAccessAccount(String email, String ip) throws EmailNotSentException, InvalidEmailAddressException, FileNotFoundException {
        if (!mailEnabled) {
            return;
        }
        if (mailAccessAccountEnabled && email != null && (emailSendPool == null || (emailSendPool.getElement(email) != null
                && !Objects.equals(ip, emailSendPool.getElement(email))))) {
            if (smtpServer != null && emailUser != null) {
                final String emailTemplate = populateUserAccessMailFields(FileReader.getResource(USER_ACCESS_EMAIL_TEMPLATE, StandardCharsets.UTF_8),
                        new String[]{email, applicationName, ip, serverDomain}, locale);
                sendTemplate(email, getMessage("user.access.mail.subject", null, locale),
                        emailTemplate, getMessage("user.access.mail.text", new String[]{email, applicationName, ip, serverDomain}, locale));
                EmailServiceLogger.warning(this.getClass(), "An access to account '{}' at '{}' from ip '{}' has been detected.", email, applicationName, ip);
            } else {
                EmailServiceLogger.debug(this.getClass(), "Email settings not set. Emails will be ignored.");
                EmailServiceLogger.debug(this.getClass(), "Values are smtpServer '{}', emailUser '{}', mailAccessAccountEnabled '{}'.",
                        smtpServer, emailUser, mailAccessAccountEnabled);
                throw new EmailNotSentException("Email settings not set. Emails will be ignored.");
            }
            if (emailSendPool != null) {
                emailSendPool.addElement(ip, email);
            }
        }
    }

    protected void sendTemplate(String email, String mailSubject, String emailTemplate, String plainText)
            throws EmailNotSentException, InvalidEmailAddressException {
        sendTemplate(email, mailSubject, emailTemplate, plainText, false);
    }


    protected void sendTemplate(String email, String mailSubject, String emailTemplate, String plainText, boolean forceSent)
            throws EmailNotSentException, InvalidEmailAddressException {
        if (!mailEnabled && !forceSent) {
            throw new EmailNotSentException("Emails are disabled. Emails will be ignored.");
        }
        if (!mailEnabled) {
            EmailServiceLogger.debug(this.getClass(), "Email forced to be sent, settings ignored!");
        }
        if (smtpServer != null && emailUser != null) {
            SendEmail.sendEmail(smtpServer, smtpPort, emailUser, emailPassword, emailSender, Collections.singletonList(email),
                    mailCopy != null && !mailCopy.isEmpty() ? mailCopy : null,
                    mailHiddenCopy != null && !mailHiddenCopy.isEmpty() ? mailHiddenCopy : null, mailSubject,
                    emailTemplate, plainText);
        } else {
            EmailServiceLogger.warning(this.getClass(), "Email settings not set. Emails will be ignored.");
            EmailServiceLogger.debug(this.getClass(), "Values are smtpServer '{}', emailUser '{}'.",
                    smtpServer, emailUser);
            throw new EmailNotSentException("Email settings not set. Emails will be ignored.");
        }
    }


    private String populateUserAccessMailFields(String html, Object[] args, Locale locale) {
        return html.replace(EMAIL_TITLE_TAG, getMessage("user.access.mail.title", null, locale))
                .replace(EMAIL_SUBTITLE_TAG, getMessage("user.access.mail.subtitle", null, locale))
                .replace(EMAIL_BODY_TAG, getMessage("user.access.mail.body", args, locale))
                .replace(EMAIL_SECOND_PARAGRAPH, getMessage("user.access.mail.body.second.paragraph", args, locale))
                .replace(EMAIL_FOOTER_TAG, getMessage("user.access.mail.footer", null, locale));
    }


    protected String getMessage(String key, Object[] args, Locale locale) {
        try {
            return messageSource.getMessage(key, args, locale);
        } catch (Exception e) {
            EmailServiceLogger.severe(this.getClass(), e.getMessage());
            return key;
        }
    }
}
