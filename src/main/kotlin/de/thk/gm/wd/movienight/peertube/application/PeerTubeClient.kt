package de.thk.gm.wd.movienight.peertube.application

import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.http.client.JdkClientHttpRequestFactory
import org.springframework.stereotype.Service
import org.springframework.util.LinkedMultiValueMap
import org.springframework.web.client.RestClient
import org.springframework.web.client.body
import java.net.http.HttpClient

@Service
class PeerTubeClient(
    @Value("\${peertube.base-url}") private val baseUrl: String,
    @Value("\${peertube.username}") private val username: String,
    @Value("\${peertube.password}") private val password: String,
    // Im Docker verbindet sich das Backend zu peertube:9000, PeerTube erwartet aber den
    // Host localhost:9000. Ist diese Property gesetzt, ueberschreiben wir den Host-Header.
    @Value("\${peertube.host-header:}") private val hostHeader: String,
) {
    private val log = LoggerFactory.getLogger(PeerTubeClient::class.java)
    private val http: RestClient = run {
        val builder = RestClient.builder()
            .baseUrl(baseUrl)
            .requestFactory(JdkClientHttpRequestFactory(
                HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build()
            ))
        if (hostHeader.isNotBlank()) {
            builder.requestInterceptor { request, body, execution ->
                request.headers.set("Host", hostHeader)
                execution.execute(request, body)
            }
        }
        builder.build()
    }

    @Volatile private var cachedClient: OAuthClient? = null
    @Volatile private var cachedToken: OAuthToken? = null
    @Volatile private var tokenExpiryEpochMs: Long = 0L

    fun listVideos(): List<VideoSummary> {
        val response = get("/api/v1/videos?count=50&sort=-publishedAt")
            .body<VideoListResponse>()
            ?: return emptyList()
        return response.data.map { it.toSummary() }
    }

    fun getVideo(idOrUuid: String): VideoSummary? {
        return get("/api/v1/videos/$idOrUuid")
            .body<VideoRaw>()
            ?.toSummary()
    }

    private fun get(path: String): RestClient.ResponseSpec {
        val token = accessToken()
        return http.get()
            .uri(path)
            .header("Authorization", "Bearer $token")
            .retrieve()
    }

    private fun accessToken(): String {
        val existing = cachedToken
        if (existing != null && System.currentTimeMillis() < tokenExpiryEpochMs - 30_000L) {
            return existing.accessToken
        }
        return fetchToken().accessToken
    }

    private fun fetchToken(): OAuthToken {
        val client = oauthClient()
        val form = LinkedMultiValueMap<String, String>().apply {
            add("client_id", client.clientId)
            add("client_secret", client.clientSecret)
            add("grant_type", "password")
            add("response_type", "code")
            add("username", username)
            add("password", password)
        }
        val token = http.post()
            .uri("/api/v1/users/token")
            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .body(form)
            .retrieve()
            .body<OAuthToken>()
            ?: error("PeerTube gab keinen Access-Token zurueck")
        cachedToken = token
        tokenExpiryEpochMs = System.currentTimeMillis() + token.expiresIn * 1000L
        log.info("PeerTube-Token erneuert, gueltig fuer {} Sekunden", token.expiresIn)
        return token
    }

    private fun oauthClient(): OAuthClient {
        cachedClient?.let { return it }
        val fetched = http.get()
            .uri("/api/v1/oauth-clients/local")
            .retrieve()
            .body<OAuthClient>()
            ?: error("PeerTube gab keinen OAuth-Client zurueck")
        cachedClient = fetched
        return fetched
    }

    private fun VideoRaw.toSummary() = VideoSummary(
        id = id,
        uuid = uuid,
        name = name,
        description = description,
        duration = duration,
        thumbnailUrl = thumbnailPath?.let { "$baseUrl$it" },
        hlsUrl = streamingPlaylists?.firstOrNull()?.playlistUrl,
    )
}
