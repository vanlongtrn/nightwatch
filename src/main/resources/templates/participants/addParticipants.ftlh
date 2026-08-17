<#import "../layout.ftlh" as base>
<@base.layout>
    <header>
        <h1>Teilnehmer hinzufügen</h1>
    </header>

    <form action="/movienights/${movienightId}/participants/add" method="post">
        <b>Vorname</b><input name="firstName" placeholder="Vorname">
        <#if errors?? && errors["firstName"]??>
            <span style="color: red">${errors["firstName"]}</span>
        </#if><br>

        <b>Nachname</b><input name="lastName" placeholder="Nachname">
        <#if errors?? && errors["lastName"]??>
            <span style="color: red">${errors["lastName"]}</span>
        </#if><br>

        <b>Geburtsdatum</b><input name="birthday" placeholder="dd.mm.yyyy">
        <#if errors?? && errors["birthday"]??>
            <span style="color: red">${errors["birthday"]}</span>
        </#if><br>

        <button type="submit">Hinzufügen</button>
    </form>

    <a href="/movienights/${movienightId}/participants"><button>Abbrechen</button></a><br>

</@base.layout>
