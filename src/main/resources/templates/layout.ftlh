<#macro layout>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Movienight</title>
</head>
<body>
    <main>
        <#nested>
    </main>
    <footer>
        <a href="/">Home</a>
        <a href="/movies">Filme</a>
        <a href="/login">Login</a>
        <a href="/register">Registrieren</a>
        <form action="/logout" method="post" style="display:inline">
            <button>Logout</button>
        </form>
        <p>Instanz: <b>${instanceName!"?"}</b></p>
    </footer>

    <script>
        // Beim Seitenaufruf: offene Benachrichtigungen holen und anzeigen.
        fetch("/api/notifications/unread")
            .then(function (response) { return response.ok ? response.json() : [] })
            .then(function (messages) {
                messages.forEach(function (msg) {
                    // Kern: Alert
                    alert(msg)
                    // Bonus: Browser-Notification
                    if ("Notification" in window) {
                        if (Notification.permission === "granted") {
                            new Notification("Filmabend", { body: msg })
                        } else if (Notification.permission !== "denied") {
                            Notification.requestPermission().then(function (permission) {
                                if (permission === "granted") new Notification("Filmabend", { body: msg })
                            })
                        }
                    }
                })
            })
    </script>
</body>
</html>
</#macro>