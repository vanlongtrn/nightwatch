package de.thk.gm.wd.movienight.movienight.dtos

import com.fasterxml.jackson.annotation.JsonFormat
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import org.springframework.format.annotation.DateTimeFormat
import java.time.LocalDateTime
import java.util.UUID

class MovienightDto {
    @NotBlank(message = "Titel darf nicht leer sein")
    @Size(max = 50, message = "Titel darf höchstens 50 Zeichen lang sein")
    var name: String = ""

    // @DateTimeFormat -> Formulardaten (HTML), @JsonFormat -> JSON (Ajax). Beide nutzen dasselbe Format.
    @NotNull(message = "Datum darf nicht leer sein (Format: dd.MM.yyyy HH:mm)")
    @DateTimeFormat(pattern = "dd.MM.yyyy HH:mm")
    @JsonFormat(pattern = "dd.MM.yyyy HH:mm")
    var date: LocalDateTime? = null

    @NotBlank(message = "Ort darf nicht leer sein")
    @Size(max = 50, message = "Ort darf höchstens 50 Zeichen lang sein")
    var location: String = ""

    @Size(max = 200, message = "Infos dürfen höchstens 200 Zeichen lang sein")
    var information: String = ""

    // Optional: kein Film ausgewählt ist erlaubt
    var movieId: UUID? = null

    // Privater Modus: nur eingeladene / genehmigte Teilnehmer sehen den Filmabend.
    var isPrivate: Boolean = false

    // Referenz auf ein PeerTube-Video (Frontend spielt dessen HLS-URL ab).
    var peerTubeVideoId: String? = null
}
