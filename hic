<!DOCTYPE html>
<html lang="pt-br">
<head>
<meta charset="UTF-8" />
<meta name="viewport" content="width=device-width, initial-scale=1.0"/>
<title>Painel de Atendimentos - Oncologia</title>

<style>
body {
    font-family: Arial, sans-serif;
    margin: 0;
    background: #f4f7fb;
}

header {
    background: #0b8f83;
    color: white;
    padding: 15px;
    display: flex;
    justify-content: space-between;
    align-items: center;
}

h1 {
    font-size: 18px;
    margin: 0;
}

.container {
    padding: 20px;
}

.card {
    background: white;
    padding: 15px;
    margin-bottom: 15px;
    border-radius: 10px;
    box-shadow: 0 2px 5px rgba(0,0,0,0.1);
}

input {
    padding: 8px;
    margin: 5px;
}

button {
    padding: 8px 10px;
    margin: 3px;
    cursor: pointer;
    border: none;
    border-radius: 6px;
}

.btn {
    background: #0b8f83;
    color: white;
}

.btn2 { background: #ff9800; color: white; }
.btn3 { background: #3f51b5; color: white; }
.btn4 { background: #4caf50; color: white; }

.paciente {
    border-left: 5px solid #0b8f83;
    padding: 10px;
    margin-bottom: 10px;
    background: #fff;
}

.timer {
    font-weight: bold;
    color: #333;
}

.small {
    font-size: 12px;
    color: gray;
}
</style>
</head>

<body>

<header>
<h1>🏥 PAINEL DE ATENDIMENTOS - HIC SALVADOR ONCOLOGIA AMBULATORIAL</h1>
<div id="clock"></div>
</header>

<div class="container">

<div class="card">
<h3>Novo Paciente</h3>
<input id="nome" placeholder="Nome paciente"/>
<input id="atendimento" placeholder="Nº atendimento"/>
<button class="btn" onclick="addPaciente()">Adicionar</button>
</div>

<div id="lista"></div>

</div>

<script>

let pacientes = JSON.parse(localStorage.getItem("pacientes")) || [];

function salvar() {
    localStorage.setItem("pacientes", JSON.stringify(pacientes));
}

function addPaciente() {
    let nome = document.getElementById("nome").value;
    let atendimento = document.getElementById("atendimento").value;

    pacientes.push({
        nome,
        atendimento,
        chegada: new Date().toISOString(),
        punção: null,
        preqt: null,
        qt: null
    });

    salvar();
    render();
}

function tempo(ms) {
    let s = Math.floor(ms/1000);
    let h = Math.floor(s/3600);
    let m = Math.floor((s%3600)/60);
    let sec = s%60;
    return `${h.toString().padStart(2,'0')}:${m.toString().padStart(2,'0')}:${sec.toString().padStart(2,'0')}`;
}

function marcar(index, campo) {
    pacientes[index][campo] = new Date().toISOString();
    salvar();
    render();
}

function render() {
    let div = document.getElementById("lista");
    div.innerHTML = "";

    pacientes.forEach((p,i) => {

        let now = new Date();

        let chegada = new Date(p.chegada);
        let pun = p.punção ? new Date(p.punção) : null;
        let pre = p.preqt ? new Date(p.preqt) : null;
        let qt = p.qt ? new Date(p.qt) : null;

        let tempoPunPre = pun && pre ? tempo(pre - pun) : "—";
        let tempoPreQt = pre && qt ? tempo(qt - pre) : "—";

        let live = pun && !qt ? tempo(now - pun) : "—";

        div.innerHTML += `
        <div class="paciente">
            <b>${p.atendimento} - ${p.nome}</b><br><br>

            🏥 Chegada: ${chegada.toLocaleTimeString()}<br>

            💉 Punção: ${p.punção ? new Date(p.punção).toLocaleTimeString() : `<button class='btn2' onclick='marcar(${i},"punção")'>Registrar</button>`}<br>

            💊 Pré-QT: ${p.preqt ? new Date(p.preqt).toLocaleTimeString() : `<button class='btn3' onclick='marcar(${i},"preqt")'>Registrar</button>`}<br>

            🧪 QT: ${p.qt ? new Date(p.qt).toLocaleTimeString() : `<button class='btn4' onclick='marcar(${i},"qt")'>Registrar</button>`}<br>

            <br>
            ⏱ Tempo desde punção: <span class="timer">${live}</span><br>
            💉→💊: ${tempoPunPre}<br>
            💊→🧪: ${tempoPreQt}<br>

        </div>
        `;
    });
}

function clock() {
    document.getElementById("clock").innerText = new Date().toLocaleTimeString();
}

setInterval(() => {
    render();
    clock();
}, 1000);

render();
clock();

</script>

</body>
</html>
