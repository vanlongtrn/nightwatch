package de.thk.gm.wd.movienight

import org.json.JSONObject
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

fun main (args: Array<String>){
    val client = HttpClient.newBuilder().build();
    val request = HttpRequest.newBuilder()
        .GET()
        //.header("Test", "testen des headers")
        //.uri(URI.create("https://postman-echo.com/get"))
        .uri(URI.create("https://api.kinocheck.de/movies?tmdb_id=299534&language=de"))
        .build()
    val response = client.send(request, HttpResponse.BodyHandlers.ofString());
    println(response.body())
}