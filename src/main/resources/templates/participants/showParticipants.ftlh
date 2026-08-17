<#import "../layout.ftlh" as base>
<@base.layout>
    <header>
        <h1>Teilnehmerliste</h1>
    </header>

    <p><b>Anzahl</b> ${participants?size}</p>
    <b>Teilnehmer</b>


    <#list participants as participant>
        <p>
            ${participant.firstName} ${participant.lastName}
            <form action="/movienights/${movienightId}/participants/${participant.id}/remove" method="post" style="display:inline">
                <button>Entfernen</button>
                <button type="button" onclick="removeParticipant('${participant.id}')">Entfernen via AJAX</button>
            </form>
        </p>
    </#list>

    <p><a href="/movienights/${movienightId}/participants/add"><button>Teilnehmer hinzufügen</button></a></p>

    <script>
        function removeParticipant(participantId) {
            var xhr = new XMLHttpRequest()
            xhr.open("DELETE", "/api/v1/movienights/${movienightId}/participants/" + participantId)
            xhr.send()
            xhr.onreadystatechange = function () {
                if (this.readyState == 4 && this.status == 204) {
                    window.location.reload()
                }
            }
        }
    </script>

</@base.layout>
