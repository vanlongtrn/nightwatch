package de.thk.gm.wd.movienight.vote.application

import org.json.JSONArray
import org.json.JSONObject
import org.springframework.web.socket.CloseStatus
import org.springframework.web.socket.TextMessage
import org.springframework.web.socket.WebSocketSession
import org.springframework.web.socket.handler.TextWebSocketHandler
import org.springframework.web.util.UriComponentsBuilder
import java.util.UUID

class VoteHandler(private val voteService: VoteService) : TextWebSocketHandler() {

    // Pro Filmabend (Raum-ID) alle offenen Verbindungen -> Live-Update nur im eigenen Raum
    private val sessionsByRoom: HashMap<String, ArrayList<WebSocketSession>> = HashMap()

    override fun afterConnectionEstablished(session: WebSocketSession) {
        val roomId = roomId(session) ?: return
        sessionsByRoom.getOrPut(roomId) { ArrayList() }.add(session)
    }

    override fun handleTextMessage(session: WebSocketSession, message: TextMessage) {
        val roomId = roomId(session) ?: return
        val json = JSONObject(message.payload)

        // 1. Stimme dauerhaft speichern
        voteService.saveVote(
            UUID.fromString(roomId),
            UUID.fromString(json.getString("movieId")),
            json.optString("username", "Gast"),
        )

        // 2. Neue Auswertung als JSON aufbauen und an ALLE im selben Raum senden
        val tally = voteService.getTally(UUID.fromString(roomId))
        val array = JSONArray()
        tally.forEach {
            array.put(
                JSONObject()
                    .put("movieId", it.movieId.toString())
                    .put("title", it.title)
                    .put("votes", it.votes),
            )
        }
        val update = TextMessage(array.toString())
        sessionsByRoom[roomId]?.forEach { it.sendMessage(update) }
    }

    override fun afterConnectionClosed(session: WebSocketSession, status: CloseStatus) {
        val roomId = roomId(session) ?: return
        sessionsByRoom[roomId]?.remove(session)
    }

    private fun roomId(session: WebSocketSession): String? {
        return UriComponentsBuilder.fromUri(session.uri!!).build().queryParams.getFirst("id")
    }
}
