# Negozio – REST API

Back-End per la gestione di un'attività commerciale: anagrafica prodotti e reparti, listini con validità temporale, clienti con carta fedeltà e sconti, ordini con calcolo automatico dei totali e fatture in PDF. È sviluppato con **Java 17 e Spring Boot** e usa **PostgreSQL** come database. L'autenticazione è basata su **JWT** e, per ora, protegge solo la gestione dei reparti (vedi [Autenticazione](#autenticazione)).

## Indice

- [Funzionalità](#funzionalità)
- [Tecnologie](#tecnologie)
- [Struttura del progetto](#struttura-del-progetto)
- [Modello dati](#modello-dati)
- [Requisiti](#requisiti)
- [Installazione e avvio](#installazione-e-avvio)
- [Autenticazione](#autenticazione)
- [Endpoint](#endpoint)
- [Importazione clienti da CSV](#importazione-clienti-da-csv)
- [Regole di business](#regole-di-business)
- [Documentazione e test delle API](#documentazione-e-test-delle-api)
- [Log](#log)
- [Build e deploy](#build-e-deploy)
- [Possibili sviluppi](#possibili-sviluppi)
- [Autore](#autore)

## Funzionalità

- **CRUD** per reparti, prodotti, prezzi, clienti, carte fedeltà, sconti, ordini e dettagli ordine.
- **Listino con date di validità**: ogni prodotto ha prezzo e IVA validi in un intervallo di date.
- **Sconti fedeltà** collegati alla carta del cliente, con periodo di validità.
- **Ordini** con totale di riga e totale ordine calcolati dal sistema.
- **Gestione della giacenza**: la quantità del prodotto si aggiorna a ogni inserimento, modifica o cancellazione di una riga ordine.
- **Fatture PDF** generate con OpenPDF, numerate per anno e progressivo e salvate nel database.
- **Importazione clienti da file CSV**: il file viene caricato via API e un'elaborazione automatica periodica lo valida e inserisce i clienti nel database.
- **Autenticazione JWT** stateless con Spring Security, attualmente applicata solo agli endpoint `/reparti/**`.
- **Log su console e su file** con rotazione.

## Tecnologie

| Tecnologia | Utilizzo |
|---|---|
| Java 17 | Linguaggio |
| Spring Boot 4.1.2 | Framework |
| Spring Web MVC | API REST |
| Spring Data JPA / Hibernate | Accesso ai dati e ORM |
| PostgreSQL | Database |
| Spring Security + JJWT 0.12.6 | Autenticazione e token JWT |
| springdoc-openapi 3.2.0 | Swagger UI / OpenAPI |
| OpenPDF 2.0.5 | Generazione PDF delle fatture |
| Lombok | Riduzione del codice ripetitivo |
| Logback | Logging |
| Maven (wrapper incluso) | Build e dipendenze |
| Postman | Test manuali delle API |

## Struttura del progetto

```
negozio/
├── database/
│   └── NegozioDB.sql            # backup PostgreSQL (formato custom, si ripristina con pg_restore)
├── postman/collections/Negozio/ # collezione Postman, una cartella per risorsa
├── src/
│   ├── main/
│   │   ├── java/it/corsospring/
│   │   │   ├── NegozioApplication.java
│   │   │   ├── controller/      # endpoint REST e gestione eccezioni
│   │   │   ├── service/         # logica applicativa, JWT, generazione PDF
│   │   │   ├── repository/      # interfacce Spring Data JPA
│   │   │   ├── scheduler/       # elaborazione periodica dei file CSV dei clienti
│   │   │   ├── entità/          # entità JPA
│   │   │   ├── chiaviComposte/  # chiavi primarie composte
│   │   │   ├── response/        # oggetti di risposta delle API
│   │   │   └── security/        # SecurityConfig e JwtFilter
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── logback-spring.xml
│   │       └── static/          # pagine HTML di esempio (gestione reparti)
│   └── test/
├── mvnw / mvnw.cmd
└── pom.xml
```

L'architettura è a livelli: **Controller → Service → Repository → Database**.

## Modello dati

Tabelle presenti nel backup del database:

| Tabella | Contenuto |
|---|---|
| `reparto` | Reparti del negozio |
| `prodotto` | Prodotti, reparto di appartenenza e quantità disponibile |
| `prezzi_prodotto` | Prezzo e IVA di un prodotto in un intervallo di date |
| `cliente` | Anagrafica clienti |
| `carta_fedelta` | Carta e punti del cliente |
| `sconti` | Percentuale di sconto legata a una carta, con data inizio e fine |
| `ordine` | Testata dell'ordine, totale calcolato e stato di fatturazione |
| `dettaglio_ordine` | Righe dell'ordine con quantità e totale di riga |
| `fatture` | Fattura (anno + progressivo) con il file PDF |
| `utenti` | Credenziali per il login |
| `configurazione` | Coppie chiave/valore di configurazione |

## Requisiti

- JDK 17 o superiore
- PostgreSQL (il backup è stato creato con la versione 18: usare `pg_restore` della stessa versione o successiva)
- Maven, oppure il wrapper `./mvnw` già incluso

## Installazione e avvio

### 1. Clonare il repository

```bash
git clone https://github.com/sarno2099/negozio.git
cd negozio
```

### 2. Creare e ripristinare il database

`database/NegozioDB.sql` non è uno script di testo: è un backup in formato custom e va ripristinato con `pg_restore`.

```bash
createdb -U postgres NEGOZIO
pg_restore -U postgres -d NEGOZIO database/NegozioDB.sql
```

Il nome del database è `NEGOZIO`, tutto maiuscolo. Si consiglia di creare il database a mano come sopra, senza l'opzione `-C` di `pg_restore`, perché il backup originale specifica una localizzazione Windows (`Italian_Italy.1252`) che su Linux e macOS può non esistere.

### 3. Configurare l'applicazione

Il file `src/main/resources/application.properties` contiene l'accesso al database:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/NEGOZIO
spring.datasource.username=postgres
spring.datasource.password=<la-tua-password>
spring.jpa.hibernate.ddl-auto=validate
```

Con `ddl-auto=validate` Hibernate non crea né modifica le tabelle: controlla solo che lo schema del database corrisponda alle entità. Per questo il database va ripristinato prima dell'avvio.

**Chiave JWT (obbligatoria).** L'applicazione legge la proprietà `jwt.secret` e **non parte se manca**. Deve essere una stringa in **Base64** che decodifica ad almeno 32 byte (richiesto dall'algoritmo HMAC-SHA256).

```bash
openssl rand -base64 32
```

È consigliato non scrivere password e chiave nel file, ma passarle come variabili d'ambiente, che Spring Boot riconosce automaticamente:

```bash
export SPRING_DATASOURCE_PASSWORD='la-tua-password'
export JWT_SECRET='valore-generato-con-openssl'
```

### 4. Avviare

```bash
./mvnw spring-boot:run        # Linux / macOS
mvnw.cmd spring-boot:run      # Windows
```

Oppure avviare `NegozioApplication` da Spring Tool Suite o da un altro IDE. L'applicazione risponde su `http://localhost:8080`.

## Autenticazione

L'autenticazione JWT è attiva **solo sugli endpoint dei reparti** (`/reparti/**`). Tutte le altre classi (prodotti, prezzi, clienti, carte fedeltà, sconti, ordini, dettagli ordine, fatture e importazione CSV) sono al momento **accessibili senza token**.

| Percorso | Token JWT |
|---|---|
| `POST /api/log/login` | Non richiesto (pubblico) |
| `/reparti/**` | **Obbligatorio** |
| Tutti gli altri endpoint | Non richiesto |

Per questo motivo `JwtFilter` verifica il token solo sulle richieste che iniziano con `/reparti`: su tutte le altre un eventuale header `Authorization` viene ignorato. La regola è definita in `SecurityConfig` (`authorizeHttpRequests`) e in `JwtFilter.shouldNotFilter`; per proteggere altre risorse vanno aggiornati entrambi i punti.

**1. Ottenere il token**

```http
POST /api/log/login
Content-Type: application/json

{
  "utenza": "nome-utente",
  "password": "password"
}
```

Se le credenziali sono corrette la risposta contiene il token come testo. Altrimenti si riceve `401 Unauthorized` con il messaggio `Credenziali non valide`. L'utente deve esistere nella tabella `utenti`:

```sql
INSERT INTO utenti (utenza, password) VALUES ('admin', 'password');
```

**2. Usare il token**

```http
GET /reparti/get-reparti
Authorization: Bearer <token>
```

Il token è valido per **24 ore**. Su `/reparti/**` un token non valido o scaduto produce `401`, mentre una richiesta senza token viene rifiutata da Spring Security (`403`).

## Endpoint

Ogni risorsa segue lo stesso schema: `POST /add`, `PUT /update/...`, `GET /get-...`, `GET /<risorsa>/...` e `DELETE /delete/...`.

| Risorsa | Base path | Inserimento | Modifica | Elenco | Dettaglio | Eliminazione |
|---|---|---|---|---|---|---|
| Reparti | `/reparti` | `POST /add` | `PUT /update/{id}` | `GET /get-reparti` | `GET /reparto/{id}` | `DELETE /delete/{id}` |
| Prodotti | `/prodotti` | `POST /add` | `PUT /update/{id}` | `GET /get-prodotti` | `GET /prodotto/{id}` | `DELETE /delete/{id}` |
| Prezzi | `/prezzi-prodotti` | `POST /add` | `PUT /update/{codiceProdotto}/{dataInizio}/{dataFine}` | `GET /get-prezzi` | `GET /prezzo/{codiceProdotto}/{dataInizio}/{dataFine}` | `DELETE /delete/{codiceProdotto}/{dataInizio}/{dataFine}` |
| Clienti | `/clienti` | `POST /add` | `PUT /update/{id}` | `GET /get-clienti` | `GET /cliente/{id}` | `DELETE /delete/{id}` |
| Carte fedeltà | `/carte-fedelta` | `POST /add` | `PUT /update/{codiceCarta}` | `GET /get-carte` | `GET /carta/{codiceCarta}` | `DELETE /delete/{codiceCarta}` |
| Sconti | `/sconti` | `POST /add` | `PUT /update/{id}` | `GET /get-sconti` | `GET /sconto/{id}` | `DELETE /delete/{id}` |
| Ordini | `/ordini` | `POST /add` | `PUT /update/{id}` | `GET /get-ordini` | `GET /ordine/{id}` | `DELETE /delete/{id}` |
| Dettagli ordine | `/dettagli-ordine` | `POST /add` | `PUT /update/{codiceOrdine}/{progressivo}` | `GET /get-dettagli` | `GET /dettaglio/{codiceOrdine}/{progressivo}` | `DELETE /delete/{codiceOrdine}/{progressivo}` |

Altri endpoint:

| Metodo | Percorso | Descrizione |
|---|---|---|
| `POST` | `/api/log/login` | Login e generazione del token (pubblico) |
| `GET` | `/api/fatture/ordine/{codiceOrdine}` | Genera o recupera la fattura PDF dell'ordine |
| `POST` | `/api/clienti/importa-csv` | Carica un file CSV di clienti (`multipart/form-data`, campo `file`); vedi [Importazione clienti da CSV](#importazione-clienti-da-csv) |

Solo gli endpoint `/reparti/**` richiedono il token JWT (vedi [Autenticazione](#autenticazione)).

## Importazione clienti da CSV

I clienti possono essere inseriti in blocco caricando un file CSV. Il caricamento e l'elaborazione sono due fasi separate: l'API salva il file in una cartella di ingresso, poi uno scheduler lo prende in carico, lo valida e lo importa.

### Fase 1: caricamento

```http
POST /api/clienti/importa-csv
Content-Type: multipart/form-data

file=<clienti.csv>
```

Il file viene copiato nella cartella `INGRESSO` senza essere ancora elaborato. Risposte possibili:

| Codice | Significato |
|---|---|
| `202 Accepted` | File caricato, in attesa di elaborazione |
| `400 Bad Request` | File vuoto o mancante, nome del file mancante, estensione diversa da `.csv` |
| `409 Conflict` | Esiste già un file con lo stesso nome nella cartella `INGRESSO` |
| `500 Internal Server Error` | Errore durante la scrittura del file |

La risposta `202` indica solo che il file è stato ricevuto: l'esito dell'importazione non viene restituito dall'API, ma va controllato nelle cartelle `SUCCESSO` e `SCARTO` (e sulla console).

### Fase 2: elaborazione automatica

`ClienteScheduler` (abilitato con `@EnableScheduling`) controlla la cartella `INGRESSO` **ogni 10 secondi** (`fixedDelay`, quindi 10 secondi dopo la fine dell'esecuzione precedente) e per ogni file `.csv` trovato:

1. lo sposta in `TEMPORANEA`;
2. lo legge e lo valida (`ElaborazioneCsvService.leggiFile`);
3. salva tutti i clienti nel database (`saveAll`);
4. sposta il file in `SUCCESSO`, oppure in `SCARTO` se qualunque passo precedente fallisce.

La validazione è **tutto o niente**: al primo errore l'intero file viene scartato e non viene inserito nessun cliente.

| Cartella | Contenuto |
|---|---|
| `INGRESSO` | File caricati in attesa di elaborazione |
| `TEMPORANEA` | File in lavorazione |
| `SUCCESSO` | File importati correttamente |
| `SCARTO` | File non validi o non importabili |

### Formato del file

- Codifica **UTF-8** (un eventuale BOM viene ignorato) e separatore **virgola**.
- Prima riga di intestazione, esattamente `nome,cognome,mail,data_nascita` (senza distinzione tra maiuscole e minuscole).
- Le righe vuote vengono ignorate.
- Data di nascita nel formato `yyyy-MM-dd`.

```csv
nome,cognome,mail,data_nascita
Mario,Rossi,mario.rossi@example.com,1985-03-12
Giulia,Bianchi,giulia.bianchi@example.com,1992-11-30
```

Il file viene scartato se:

- è vuoto, non contiene righe di dati o ha un'intestazione diversa da quella attesa;
- una riga non ha esattamente 4 colonne (per questo i valori **non possono contenere virgole**);
- nome o cognome sono mancanti;
- l'email è vuota o non ha un formato valido;
- la data non è nel formato `yyyy-MM-dd` oppure è nel futuro.

Il messaggio di errore, con il numero della riga, viene stampato sulla console: lo scheduler usa `System.out` e `printStackTrace`, quindi questi messaggi non finiscono in `logs/negozio.log`. Non c'è alcun controllo sui duplicati: caricare due volte lo stesso contenuto (con nomi di file diversi) inserisce i clienti due volte.

### Configurazione delle cartelle

I percorsi delle quattro cartelle sono **scritti direttamente nel codice** e puntano a una cartella Windows:

```
C:\Users\sarno\Desktop\import\clienti\{INGRESSO,TEMPORANEA,SUCCESSO,SCARTO}
```

Su un'altra macchina vanno modificati in tutte e tre le classi che li usano: `ClienteCsvController`, `ClienteScheduler` ed `ElaborazioneCsvService`. All'avvio e durante l'elaborazione le cartelle mancanti vengono create automaticamente.

## Regole di business

**Calcolo del totale di riga.** Per ogni riga ordine il sistema:

1. cerca il prezzo del prodotto valido alla data dell'ordine (errore se non esiste);
2. cerca il miglior sconto valido per il cliente alla data dell'ordine, tramite la sua carta fedeltà;
3. applica lo sconto al prezzo, poi l'IVA indicata nel listino;
4. moltiplica per la quantità e arrotonda a 2 decimali.

Il totale dell'ordine è la somma dei totali di riga.

**Giacenza.** Inserire una riga scala la quantità dal prodotto. Modificarla o eliminarla riallinea la giacenza. Se la quantità richiesta supera quella disponibile, l'operazione fallisce con l'errore `Quantità disponibile insufficiente`.

**Ordini.** La testata di un ordine non può essere modificata se contiene già dei prodotti. Eliminando un ordine vengono eliminate anche le sue righe.

**Fatture.**
- Una fattura è identificata da anno e progressivo annuale.
- Un ordine senza prodotti non può essere fatturato.
- Se l'ordine è già fatturato, l'endpoint restituisce il PDF già salvato invece di generarne uno nuovo.
- Il PDF viene scaricato come `fattura_<codiceOrdine>.pdf`.

## Documentazione e test delle API

**Swagger / OpenAPI.** Il progetto include springdoc-openapi. Con la configurazione predefinita la UI è raggiungibile su `http://localhost:8080/swagger-ui.html`. `SecurityConfig` richiede il token solo per `/reparti/**`, quindi la UI di Swagger è raggiungibile senza autenticazione.

**Postman.** La cartella `postman/collections/Negozio` contiene una collezione con le richieste per tutte le risorse (inserimento, modifica, elenco, dettaglio, eliminazione), la generazione della fattura e il caricamento del CSV dei clienti (`ControlloCsv`; il campo del form-data deve chiamarsi `file`). Per usarla importare la cartella in Postman, eseguire il login con `POST /api/log/login` e inserire il token nell'header `Authorization: Bearer` per le richieste ai reparti.

**Test automatici.** È presente un solo test (`NegozioApplicationTests.contextLoads`) che verifica l'avvio del contesto Spring; richiede quindi database raggiungibile e `jwt.secret` configurato.

```bash
./mvnw test
```

## Log

La configurazione in `logback-spring.xml` scrive su console e su file `logs/negozio.log`, con rotazione per dimensione (1 MB) e giorno, conservazione di 7 giorni e tetto totale di 100 MB. I file più vecchi vengono compressi in `.gz`.

## Build e deploy

Il progetto è impostato con packaging **WAR** e `NegozioApplication` estende `SpringBootServletInitializer`, quindi può essere distribuito su un Tomcat esterno oltre che avviato in locale.

```bash
./mvnw clean package
```

Il file generato si trova in `target/` (`negozio-0.0.1-SNAPSHOT.war`).

## Possibili sviluppi

- Estendere la protezione JWT a tutte le classi (oggi solo `/reparti/**`), ad esempio con `anyRequest().authenticated()` in `SecurityConfig` e rimuovendo la restrizione in `JwtFilter.shouldNotFilter`.
- Rendere configurabili i percorsi delle cartelle CSV (ad esempio tramite `application.properties`) e usare un solo punto di elaborazione, evitando la logica duplicata tra `ClienteScheduler` ed `ElaborazioneCsvService.importaCsv`.
- Controllare i duplicati (ad esempio per email) durante l'importazione dei clienti e restituire l'esito dell'elaborazione al chiamante.
- Salvare le password con hash (ad esempio BCrypt) invece che in chiaro.
- Spostare credenziali del database e chiave JWT fuori da `application.properties`.
- Aggiungere test di unità e di integrazione per le regole di calcolo degli ordini.
- Definire ruoli e permessi per distinguere gli utenti.

## Autore

**Giuseppe Sarno** – [github.com/sarno2099](https://github.com/sarno2099)
