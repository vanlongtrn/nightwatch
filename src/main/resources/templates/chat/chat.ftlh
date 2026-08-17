<#import "../layout.ftlh" as base>
<@base.layout>
    <header>
        <h1>Chat: ${movienight.name}</h1>
    </header>

    <input type="text" id="username" placeholder="Benutzername" value="${username}">
    <input type="text" id="text" placeholder="Nachricht">
    <button type="button" onclick="sendMessage()">Senden</button>

    <div id="chat">
        <#list messages as message>
            <p><b>${message.username}:</b> ${message.text}</p>
        </#list>
    </div>

    <a href="/movienights/${movienight.id}"><button>Zurück</button></a>

    <script>
        // WebSocket-Adresse passend zum Protokoll (ws bzw. wss) und Host aufbauen.
        // Die Raum-ID (= Filmabend-ID) haengt als ?id=... an -> trennt die Raeume.
        var protocol = location.protocol === "https:" ? "wss://" : "ws://"
        var ws = new WebSocket(protocol + location.host + "/rooms?id=${movienight.id}")
        var chat = document.getElementById("chat")

        function sendMessage() {
            var message = {
                username: document.getElementById("username").value,
                text: document.getElementById("text").value
            }
            ws.send(JSON.stringify(message))
            document.getElementById("text").value = ""
        }

        // Ankommende Nachrichten (von allen im selben Raum) live anhaengen
        ws.onmessage = function (event) {
            var message = JSON.parse(event.data)
            chat.innerHTML += "<p><b>" + message.username + ":</b> " + message.text + "</p>"
        }
    </script>

</@base.layout>
