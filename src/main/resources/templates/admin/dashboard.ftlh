<#import "../layout.ftlh" as base>
<@base.layout>
    <header>
        <h1>Admin-Dashboard</h1>
    </header>

    <h2>Alle Benutzer (${users?size})</h2>
    <ul>
    <#list users as user>
        <li>${user.username} — ${user.role}</li>
    </#list>
    </ul>

</@base.layout>
