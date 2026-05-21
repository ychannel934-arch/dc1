<h2>Chat</h2>

<input id="msg">
<button onclick="send()">Send</button>

<p id="res"></p>

<script>
function send() {
    let m = document.getElementById("msg").value;

    fetch("chat", {
        method: "POST",
        headers: {"Content-Type": "application/x-www-form-urlencoded"},
        body: "message=" + m
    })
    .then(r => r.text())
    .then(d => document.getElementById("res").innerText = d);
}
</script>