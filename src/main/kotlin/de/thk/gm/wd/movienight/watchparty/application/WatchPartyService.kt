package de.thk.gm.wd.movienight.watchparty.application

import org.springframework.stereotype.Service
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Verwaltet den Status offener WatchParty-Raeume im Speicher.
 *
 * Nur die Info "laeuft ein Raum fuer diese Movienight?" wird gehalten.
 * Der eigentliche Play/Pause/Seek-Sync laeuft in Schritt 13 ueber STOMP.
 */
@Service
class WatchPartyService {

    private val activeRooms: MutableSet<UUID> = ConcurrentHashMap.newKeySet()

    fun start(movienightId: UUID): Boolean = activeRooms.add(movienightId)

    fun stop(movienightId: UUID): Boolean = activeRooms.remove(movienightId)

    fun isActive(movienightId: UUID): Boolean = movienightId in activeRooms
}
