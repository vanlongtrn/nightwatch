<#import "../layout.ftlh" as base>
<@base.layout>
    <header>
       <h1>Movienight</h1>
    </header>
    <#list movienights as movienight>
        <p>
            ${movienight.name} <br>
            ${(movienight.movie.title)!"-"}<br>
            ${movienight.date} <br>
            ${movienight.location} <br>
            <a href="/movienights/${movienight.id}"><button>Filmdetails ansehen</button></a>
        </p>
        <hr>
    </#list>

    <a href="/movienights/add"><button>Filmabend planen</button></a>
    <a href="/movies/search"><button>Film suchen</button></a>

</@base.layout>