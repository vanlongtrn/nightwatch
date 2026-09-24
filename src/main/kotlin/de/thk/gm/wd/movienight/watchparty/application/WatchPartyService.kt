package de.thk.gm.wd.movienight.watchparty.application

import org.springframework.stereotype.Service
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@Service
class WatchPartyService {

    private val activeRooms: MutableSet<UUID> = ConcurrentHashMap.newKeySet()

    // Wer ist gerade in welchem Raum. Pro STOMP-Session merken wir uns Raum + User,
    // damit wir bei Disconnect (Tab zu, Reload) wieder aufraeumen koennen.
    private val membersByRoom = ConcurrentHashMap<UUID, MutableSet<String>>()
    private val sessionInfo = ConcurrentHashMap<String, Pair<UUID, String>>()

    fun start(movienightId: UUID): Boolean = activeRooms.add(movienightId)
    fun stop(movienightId: UUID): Boolean = activeRooms.remove(movienightId)
    fun isActive(movienightId: UUID): Boolean = movienightId in activeRooms

    fun join(sessionId: String, roomId: UUID, username: String): Set<String> {
        sessionInfo[sessionId] = roomId to username
        membersByRoom.getOrPut(roomId) { ConcurrentHashMap.newKeySet() }.add(username)
        return membersOf(roomId)
    }

    /** Entfernt die Session; gibt Raum + aktualisierte Mitgliederliste zurueck (oder null, wenn unbekannt). */
    fun leave(sessionId: String): Pair<UUID, Set<String>>? {
        val (roomId, username) = sessionInfo.remove(sessionId) ?: return null
        // Nur entfernen, wenn der User nicht noch mit einer anderen Session im selben Raum ist.
        val stillPresent = sessionInfo.values.any { it.first == roomId && it.second == username }
        if (!stillPresent) membersByRoom[roomId]?.remove(username)
        return roomId to membersOf(roomId)
    }

    fun membersOf(roomId: UUID): Set<String> =
        (membersByRoom[roomId] ?: emptySet()).toSortedSet()
}
