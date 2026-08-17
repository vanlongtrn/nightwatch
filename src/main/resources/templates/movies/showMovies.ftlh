<#import "../layout.ftlh" as base>
<@base.layout>
    <header>
        <h1>Filme</h1>
    </header>

    <#if info??>
        <p style="color: green">${info}</p>
    </#if>

    <#list movies as movie>
        <p>
            <b>${movie.title}</b>
            <form action="/movies/${movie.id}/subscribe" method="post" style="display:inline">
                <button>Benachrichtigen, wenn gezeigt</button>
            </form>
        </p>
    <#else>
        <p>Noch keine Filme vorhanden. Über „Film suchen" welche hinzufügen.</p>
    </#list>

    <a href="/movies/search"><button>Film suchen</button></a>
    <a href="/"><button>Zurück</button></a>

</@base.layout>
