# Negozio – REST API

Applicazione Back-End per la gestione delle principali operazioni di un'attività commerciale, sviluppata con **Java e Spring Boot** e integrata con un database relazionale **PostgreSQL**.

Il progetto ha l'obiettivo di realizzare un servizio REST strutturato, con separazione delle responsabilità tra Controller, Service e Repository, gestione dei dati tramite JPA/Hibernate e autenticazione basata su JWT.

## Tecnologie utilizzate

| Tecnologia | Utilizzo |
|---|---|
| Java 17 | Linguaggio di programmazione |
| Spring Boot 4.1.2 | Framework Back-End |
| Spring Web MVC | Realizzazione delle API REST |
| Spring Data JPA | Accesso e gestione dei dati |
| Hibernate | ORM |
| PostgreSQL | Database relazionale |
| Spring Security | Sicurezza e protezione degli endpoint |
| JWT | Autenticazione tramite token |
| Swagger / OpenAPI | Documentazione e consultazione delle API |
| OpenPDF | Generazione di documenti PDF |
| Maven | Gestione delle dipendenze e build |
| Postman | Test delle API |

## Funzionalità principali

### Gestione dei dati
- Operazioni CRUD per la gestione dei prodotti e dei reparti.
- Gestione delle informazioni tramite database PostgreSQL.
- Relazioni tra le entità attraverso JPA/Hibernate.

### Gestione degli ordini
- Gestione degli ordini e dei relativi dettagli.
- Calcolo del totale dell'ordine.
- Gestione dei prezzi dei prodotti in funzione della data.
- Calcolo dell'IVA.
- Controllo della disponibilità delle quantità richieste.

### Fatturazione
- Generazione delle fatture in formato PDF.
- Recupero delle fatture associate agli ordini.

### Sicurezza
- Autenticazione tramite credenziali.
- Generazione di token JWT.
- Protezione degli endpoint mediante Spring Security.
- Accesso alle risorse protette tramite header HTTP `Authorization: Bearer`.

## Architettura

L'applicazione segue un'architettura a livelli, con responsabilità separate:

- **Controller:** espone gli endpoint REST e gestisce le richieste HTTP.
- **Service:** contiene la logica applicativa.
- **Repository:** gestisce l'accesso ai dati attraverso Spring Data JPA.
- **Entity:** rappresenta le entità persistenti del database.
- **Response / DTO:** gestisce i dati restituiti e scambiati attraverso le API.
- **Security:** gestisce l'autenticazione e la protezione degli endpoint.

## Documentazione API

Il progetto integra Swagger / OpenAPI per consultare la documentazione degli endpoint e provare le richieste HTTP.

## Test delle API

Le API sono state verificate utilizzando **Postman**, con particolare attenzione a:

- Richieste HTTP GET, POST, PUT e DELETE.
- Verifica delle risposte e dei codici HTTP.
- Controllo delle operazioni di inserimento, modifica e cancellazione.
- Autenticazione JWT.
- Accesso agli endpoint protetti tramite token.

La cartella `postman` contiene i materiali relativi ai test del progetto.

## Requisiti

Per eseguire il progetto sono necessari:

- JDK 17 o superiore.
- PostgreSQL.
- Maven.
- Un ambiente di sviluppo Java, ad esempio Spring Tool Suite.

## Configurazione e avvio

1. Clonare il repository:

   ```bash
   git clone https://github.com/sarno2099/negozio.git
   ```

2. Aprire il progetto nell'ambiente di sviluppo oppure importarlo come progetto Maven.

3. Creare e configurare il database PostgreSQL `NEGOZIO`.

4. Configurare le proprietà di connessione al database nel file `application.properties`, inserendo le proprie credenziali locali.

5. Verificare che lo schema del database sia coerente con le entità dell'applicazione. Il progetto utilizza la modalità Hibernate `ddl-auto=validate`.

6. Configurare la chiave segreta JWT secondo le impostazioni previste dall'applicazione.

7. Avviare l'applicazione tramite Spring Tool Suite oppure Maven.

## Obiettivi del progetto

Il progetto rappresenta un'esperienza pratica di sviluppo Back-End, finalizzata all'applicazione dei principali concetti della programmazione Java e dell'ecosistema Spring:

- Progettazione e sviluppo di API REST.
- Persistenza dei dati con PostgreSQL e JPA.
- Organizzazione del codice secondo un'architettura a livelli.
- Gestione delle relazioni tra entità.
- Gestione delle eccezioni e delle risposte HTTP.
- Autenticazione e sicurezza con JWT.
- Generazione di documenti PDF.
- Test e verifica delle API con Postman.

---

**Autore:** Giuseppe Sarno

**Repository:** [github.com/sarno2099/negozio](https://github.com/sarno2099/negozio)
