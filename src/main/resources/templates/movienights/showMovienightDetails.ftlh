<#import "../layout.ftlh" as base>
<@base.layout>
    <header>
        <h1>Filmdetails</h1>
    </header>
    <p>
        <b>Titel</b> ${movienight.name} <br>
        <b>Film</b> ${(movienight.movie.title)!"-"} <br>
        <b>Termin</b> ${movienight.date} <br>
        <b>Ort</b> ${movienight.location} <br>
        <b>Genres</b> ${(movienight.movie.genres?join(", "))!"-"} <br>
        <b>Infos</b> ${movienight.information} <br>
    </p>

    <a href="/movienights/${movienight.id}/participants"><button>Teilnehmerliste anzeigen</button></a>

    <a href="/movienights/${movienight.id}/chat"><button>Chat öffnen</button></a>

    <a href="/movienights/${movienight.id}/vote"><button>Abstimmen</button></a>

    <a href="/movienights/${movienight.id}/edit"><button>Filmabend bearbeiten</button></a>

    <form action="/movienights/${movienight.id}" method="post">
        <button>Filmabend löschen</button>
        <button type="button" onclick="deleteMovienight()">Filmabend löschen via AJAX</button>
    </form>

    <script>
        function deleteMovienight() {
            var xhr = new XMLHttpRequest()
            xhr.open("DELETE", "/api/v1/movienights/${movienight.id}")
            xhr.send()
            xhr.onreadystatechange = function () {
                if (this.readyState == 4 && this.status == 204) {
                    window.location.href = "/"
                }
            }
        }
    </script>

</@base.layout>
