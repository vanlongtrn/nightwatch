<#import "../layout.ftlh" as layout>
<@layout.layout>
    <h1>Film hinzufügen</h1>

    <form method="post" action="/movies/search">
        <label for="tmdbId">TMDB-ID:</label>
        <input id="tmdbId" name="tmdbId" required placeholder="z.B. 550">
        <button>Hinzufügen</button>
    </form>

    <#if error??>
        <p style="color: red;">${error}</p>
    </#if>

    <#if movie??>
        <hr>
        <h2>${movie.title}</h2>
        <#if movie.thumbnailUrl?has_content>
            <img src="${movie.thumbnailUrl}" alt="${movie.title}" style="max-width: 300px;">
        </#if>
        <p><strong>TMDB-ID:</strong> ${movie.tmdbId}</p>
        <#if movie.genres?has_content>
            <p><strong>Genres:</strong> ${movie.genres?join(", ")}</p>
        </#if>
        <#if movie.information?has_content>
            <p><strong>Link:</strong> <a href="${movie.information}" target="_blank">${movie.information}</a></p>
        </#if>
        <p style="color: green;">Film wurde gespeichert.</p>
    </#if>
</@layout.layout>
