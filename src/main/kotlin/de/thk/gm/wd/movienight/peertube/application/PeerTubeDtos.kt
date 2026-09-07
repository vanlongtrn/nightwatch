package de.thk.gm.wd.movienight.peertube.application

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty

@JsonIgnoreProperties(ignoreUnknown = true)
data class OAuthClient(
    @JsonProperty("client_id") val clientId: String,
    @JsonProperty("client_secret") val clientSecret: String,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class OAuthToken(
    @JsonProperty("access_token") val accessToken: String,
    @JsonProperty("expires_in") val expiresIn: Long,
    @JsonProperty("token_type") val tokenType: String,
)

data class VideoSummary(
    val id: Int,
    val uuid: String,
    val name: String,
    val description: String?,
    val duration: Int?,
    val thumbnailUrl: String?,
    val hlsUrl: String?,
)

@JsonIgnoreProperties(ignoreUnknown = true)
internal data class VideoListResponse(
    val total: Int,
    val data: List<VideoRaw>,
)

@JsonIgnoreProperties(ignoreUnknown = true)
internal data class VideoRaw(
    val id: Int,
    val uuid: String,
    val name: String,
    val description: String?,
    val duration: Int?,
    val thumbnailPath: String?,
    val streamingPlaylists: List<StreamingPlaylist>?,
)

@JsonIgnoreProperties(ignoreUnknown = true)
internal data class StreamingPlaylist(
    val playlistUrl: String?,
)
