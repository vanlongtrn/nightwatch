package de.thk.gm.wd.movienight.movie.application

import de.thk.gm.wd.movienight.movie.domain.Movie
import org.json.JSONObject
import org.springframework.stereotype.Service
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

@Service
class KinoCheckService {

    fun fetchByTmdbId(tmdbId: Int): Movie? {
        val client = HttpClient.newBuilder().build()
        val request = HttpRequest.newBuilder()
            .GET()
            .uri(URI.create("https://api.kinocheck.de/movies?tmdb_id=$tmdbId&language=de"))
            .build()
        val response = client.send(request, HttpResponse.BodyHandlers.ofString())

        if (response.statusCode() != 200) return null

        val json = JSONObject(response.body())
        val trailer = json.optJSONObject("trailer")

        val movie = Movie()
        movie.title = json.optString("title", "")
        movie.tmdbId = json.optInt("tmdb_id", 0)
        movie.information = json.optString("url", "")

        if (movie.title.isBlank()) return null

        if (trailer != null) {
            movie.thumbnailUrl = trailer.optString("thumbnail", "")
            val genresArray = trailer.optJSONArray("genres")
            if (genresArray != null) {
                movie.genres = (0 until genresArray.length())
                    .map { genresArray.getString(it) }
                    .toMutableList()
            }
        }

        return movie
    }
}
