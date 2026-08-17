package de.thk.gm.wd.movienight.config

import  org.springframework.http.HttpStatus
import org.springframework.validation.BindException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.bind.annotation.RestControllerAdvice

// Gilt nur fuer die REST-Controller. Die HTML-Controller behandeln ihre Fehler
// selbst ueber BindingResult und zeigen sie im Formular an.
@RestControllerAdvice(annotations = [RestController::class])
class ValidationExceptionHandler(private val validationErrors: ValidationErrors) {

    // Wird geworfen, wenn @Valid in einem RestController fehlschlaegt.
    // BindException ist die Oberklasse von MethodArgumentNotValidException,
    // deshalb werden beide Faelle abgedeckt.
    @ExceptionHandler(BindException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleValidationErrors(exception: BindException): Map<String, String> {
        return validationErrors.toMap(exception.bindingResult)
    }
}
