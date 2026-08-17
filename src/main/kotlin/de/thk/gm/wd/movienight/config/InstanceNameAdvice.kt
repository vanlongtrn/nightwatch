package de.thk.gm.wd.movienight.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ModelAttribute

// Stellt den Namen der Instanz (A oder B) allen HTML-Templates zur Verfuegung.
// Dadurch sieht man im Layout, welche Instanz die Anfrage beantwortet hat
// -> macht das Round-Robin des Load Balancers sichtbar.
@ControllerAdvice(annotations = [Controller::class])
class InstanceNameAdvice(
    @Value("\${instance.name}") private val instanceName: String,
) {
    @ModelAttribute("instanceName")
    fun instanceName(): String = instanceName
}
