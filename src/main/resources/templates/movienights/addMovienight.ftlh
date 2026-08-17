<#import "../layout.ftlh" as base>
<@base.layout>
    <header>
        <h1>Filmabend planen</h1>
    </header>
    <form action="/movienights/add" method="post">
        <input placeholder="Titel" name="name">
        <#if errors?? && errors["name"]??>
            <span style="color: red">${errors["name"]}</span>
        </#if><br>

        <input placeholder="Datum (dd.MM.yyyy HH:mm)" name="date">
        <#if errors?? && errors["date"]??>
            <span style="color: red">${errors["date"]}</span>
        </#if><br>

        <input placeholder="Ort" name="location">
        <#if errors?? && errors["location"]??>
            <span style="color: red">${errors["location"]}</span>
        </#if><br>

        <input placeholder="Info" name="information">
        <#if errors?? && errors["information"]??>
            <span style="color: red">${errors["information"]}</span>
        </#if><br>

        <select name="movieId">
            <option value="">-- kein Film --</option>
            <#list movies as movie>
                <option value="${movie.id}">${movie.title}</option>
            </#list>
        </select><br>
        <button>Filmabend planen</button>
    </form>

</@base.layout>
