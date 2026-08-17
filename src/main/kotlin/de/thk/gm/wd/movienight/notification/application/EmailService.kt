package de.thk.gm.wd.movienight.notification.application

import org.slf4j.LoggerFactory
import org.springframework.mail.SimpleMailMessage
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.stereotype.Service

@Service
class EmailService(private val mailSender: JavaMailSender) {
    private val log = LoggerFactory.getLogger(EmailService::class.java)

    fun send(to: String, subject: String, text: String) {
        // Fehlertolerant: laeuft kein SMTP (z.B. lokal ohne Mailpit), soll die
        // App nicht abstuerzen - dann nur eine Warnung ins Log.
        try {
            val message = SimpleMailMessage()
            message.setTo(to)
            message.setFrom("noreply@movienight.de")
            message.setSubject(subject)
            message.setText(text)
            mailSender.send(message)
            log.info("E-Mail an {} gesendet", to)
        } catch (e: Exception) {
            log.warn("E-Mail an {} konnte nicht gesendet werden: {}", to, e.message)
        }
    }
}
