<#import "../layout.ftlh" as base>
<@base.layout>
    <header>
        <h1>Registrieren</h1>
    </header>

    <#if error??>
        <p style="color: red">${error}</p>
    </#if>

    <form action="/register" method="post">
        <b>Benutzername</b><input name="username" placeholder="Benutzername"><br>
        <b>E-Mail</b><input name="email" type="email" placeholder="fuer Benachrichtigungen"><br>
        <b>Passwort</b><input name="password" type="password"><br>
        <b>Passwort bestätigen</b><input name="passwordConfirm" type="password"><br>
        <button type="submit">Registrieren</button>
    </form>

    <p><a href="/login">Schon registriert? Zum Login</a></p>

</@base.layout>
