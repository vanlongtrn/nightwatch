package de.thk.gm.wd.movienight.participant.dtos

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.PastOrPresent
import jakarta.validation.constraints.Size
import org.springframework.format.annotation.DateTimeFormat
import java.time.LocalDate

class ParticipantDto {
    @NotBlank(message = "Vorname darf nicht leer sein")
    @Size(max = 50, message = "Vorname darf höchstens 50 Zeichen lang sein")
    var firstName: String = ""

    @NotBlank(message = "Nachname darf nicht leer sein")
    @Size(max = 50, message = "Nachname darf höchstens 50 Zeichen lang sein")
    var lastName: String = ""

    @NotNull(message = "Geburtsdatum darf nicht leer sein (Format: dd.MM.yyyy)")
    @DateTimeFormat(pattern = "dd.MM.yyyy")
    @PastOrPresent(message = "Du kannst nicht in der Zukunft geboren sein")
    var birthday: LocalDate? = null
}
