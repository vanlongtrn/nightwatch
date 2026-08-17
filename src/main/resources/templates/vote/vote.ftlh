<#import "../layout.ftlh" as base>
<@base.layout>
    <header>
        <h1>Voting: ${movienight.name}</h1>
    </header>

    <#if !loggedIn>
        <p><i>Zum Abstimmen bitte <a href="/login">einloggen</a>.</i></p>
    </#if>

    <h2>Zur Auswahl</h2>
    <div id="candidates">
        <#list tally as row>
            <p>
                <b>${row.title}</b> —
                <span class="votes" data-movie="${row.movieId}">${row.votes}</span> Stimme(n)
                <#if loggedIn>
                    <button type="button" onclick="vote('${row.movieId}')">Abstimmen</button>
                </#if>
            </p>
        <#else>
            <p>Noch keine Filme zur Auswahl. Füge unten welche hinzu.</p>
        </#list>
    </div>

    <#if loggedIn>
        <h3>Film als Option hinzufügen</h3>
        <form method="post" action="/movienights/${movienight.id}/movie-options">
            <select name="movieId">
                <#list movies as movie>
                    <option value="${movie.id}">${movie.title}</option>
                </#list>
            </select>
            <button>Hinzufügen</button>
        </form>
    </#if>

    <a href="/movienights/${movienight.id}"><button>Zurück</button></a>

    <#if loggedIn>
    <script>
        // WebSocket zum Voting-Raum dieses Filmabends (Raum-ID = Filmabend-ID)
        var protocol = location.protocol === "https:" ? "wss://" : "ws://"
        var ws = new WebSocket(protocol + location.host + "/vote?id=${movienight.id}")

        function vote(movieId) {
            ws.send(JSON.stringify({ movieId: movieId, username: "${username}" }))
        }

        // Neue Auswertung kommt live -> Stimmenzahlen aktualisieren (ohne Neuladen)
        ws.onmessage = function (event) {
            var tally = JSON.parse(event.data)
            tally.forEach(function (row) {
                var el = document.querySelector('.votes[data-movie="' + row.movieId + '"]')
                if (el) el.textContent = row.votes
            })
        }
    </script>
    </#if>

</@base.layout>
