<#import "../layout.ftlh" as base>
<@base.layout>
    <header>
        <h1>Filmabend bearbeiten</h1>
    </header>
    <form action="/movienights/${movienight.id}/edit" method="post">
        <b>Titel</b><input name="name" value="${movienight.name}">
        <#if errors?? && errors["name"]??>
            <span style="color: red">${errors["name"]}</span>
        </#if><br>

        <b>Film</b>
        <select name="movieId">
            <option value="">-- kein Film --</option>
            <#list movies as movie>
                <option value="${movie.id}" <#if movienight.movie?? && movienight.movie.id == movie.id>selected</#if>>${movie.title}</option>
            </#list>
        </select><br>

        <b>Termin</b><input name="date" value="${formattedDate}">
        <#if errors?? && errors["date"]??>
            <span style="color: red">${errors["date"]}</span>
        </#if><br>

        <b>Ort</b><input name="location" value="${movienight.location}">
        <#if errors?? && errors["location"]??>
            <span style="color: red">${errors["location"]}</span>
        </#if><br>

        <b>Info</b><input name="information" value="${movienight.information}">
        <#if errors?? && errors["information"]??>
            <span style="color: red">${errors["information"]}</span>
        </#if><br>

        <button>Änderung speichern</button>
        <button type="button" onclick="updateMovienight()">Änderung speichern via AJAX</button>
    </form>
    <a href="/movienights/${movienight.id}"><button>Abbrechen</button></a><br>

    <script>
        function updateMovienight() {
            var movienight = {
                name: document.querySelector("input[name='name']").value,
                date: document.querySelector("input[name='date']").value,
                location: document.querySelector("input[name='location']").value,
                information: document.querySelector("input[name='information']").value
            }
            var xhr = new XMLHttpRequest()
            xhr.open("PUT", "/api/v1/movienights/${movienight.id}")
            xhr.setRequestHeader("Content-Type", "application/json")
            xhr.send(JSON.stringify(movienight))
            xhr.onreadystatechange = function () {
                if (this.readyState == 4 && this.status == 204) {
                    window.location.href = "/movienights/${movienight.id}"
                }
            }
        }
    </script>

</@base.layout>
