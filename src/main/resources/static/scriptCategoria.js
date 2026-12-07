
function gestisciRisposta(response) {

    console.log("STATUS:", response.status);

    return response.text().then(function(data) {

        console.log("RISPOSTA SERVER:", data);

        if (!response.ok) {

            let messaggio = "Errore durante l'operazione";

            if (data !== "") {
                try {
                    let errore = JSON.parse(data);
                    messaggio = errore.messaggio || errore.message || data;
                } catch (error) {
                    messaggio = data;
                }
            }

            throw new Error(messaggio);
        }

        if (data === "") {
            return null;
        }

        try {
            return JSON.parse(data);
        } catch (error) {
            return data;
        }

    });
}


// CARICAMENTO REPARTI

function caricaReparti() {

    fetch('reparti/get-reparti')
        .then(function(response) {
            return gestisciRisposta(response);
        })
        .then(function(reparti) {

            let lista = document.getElementById("listaReparti");
            lista.innerHTML = "";

            reparti.forEach(function(reparto) {

                let riga = document.createElement("tr");

                riga.innerHTML = `
                    <td>${reparto.codiceReparto}</td>
                    <td>${reparto.descrizione}</td>
                    <td>
                        <button onclick="modificaReparto(${reparto.codiceReparto})">Modifica</button>
                        <button onclick="eliminaReparto(${reparto.codiceReparto})">Elimina</button>
                    </td>
                `;

                lista.appendChild(riga);
            });
        })
        .catch(function(error) {
            alert(error.message);
        });
}


// INSERIMENTO E MODIFICA

function salvaReparto() {

    let id = document.getElementById("codiceReparto").value;
    let descrizione = document.getElementById("descrizione").value;

    let reparto = {
        descrizione: descrizione
    };

    let url = 'reparti/add';
    let metodo = 'POST';

    if (id !== "") {
        url = 'reparti/update/' + id;
        metodo = 'PUT';
    }

    fetch(url, {
        method: metodo,
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify(reparto)
    })
    .then(function(response) {
        return gestisciRisposta(response);
    })
    .then(function(data) {

        if (metodo === 'POST') {
            alert("Reparto inserito correttamente!");
        } else {
            alert("Reparto modificato correttamente!");
        }

        pulisciForm();
        caricaReparti();
    })
    .catch(function(error) {
        alert(error.message);
    });
}


// RICERCA REPARTO PER ID

function modificaReparto(id) {

    fetch('reparti/reparto/' + id)
        .then(function(response) {
            return gestisciRisposta(response);
        })
        .then(function(reparto) {

            document.getElementById("codiceReparto").value =
                reparto.codiceReparto;

            document.getElementById("descrizione").value =
                reparto.descrizione;
        })
        .catch(function(error) {
            alert(error.message);
        });
}


// ELIMINAZIONE

function eliminaReparto(id) {

    if (!confirm("Vuoi eliminare questo reparto?")) {
        return;
    }

    fetch('reparti/delete/' + id, {
        method: 'DELETE'
    })
    .then(function(response) {
        return gestisciRisposta(response);
    })
    .then(function(data) {

        alert("Reparto eliminato correttamente!");

        caricaReparti();
    })
    .catch(function(error) {
        alert(error.message);
    });
}


// PULIZIA FORM

function pulisciForm() {

    document.getElementById("codiceReparto").value = "";
    document.getElementById("descrizione").value = "";
}


// CARICAMENTO INIZIALE

caricaReparti();
