package de.thk.gm.wd.movienight.config

import org.springframework.context.MessageSource
import org.springframework.stereotype.Component
import org.springframework.validation.BindingResult
import java.util.Locale

// Wandelt die Feldfehler eines BindingResult in eine einfache Map "feld -> meldung" um.
// Wird von den HTML-Controllern (Anzeige im Formular) und vom ValidationExceptionHandler
// (Antwort der REST-API) benutzt, damit beide dieselben Meldungen liefern.
@Component
class ValidationErrors(private val messageSource: MessageSource) {

    fun toMap(bindingResult: BindingResult): Map<String, String> {
        return bindingResult.fieldErrors.associate { fieldError ->
            // getMessage loest zuerst messages.properties auf (z.B. typeMismatch.date)
            // und faellt sonst auf die Meldung aus der Annotation zurueck.
            fieldError.field to messageSource.getMessage(fieldError, Locale.GERMAN)
        }
    }
}
