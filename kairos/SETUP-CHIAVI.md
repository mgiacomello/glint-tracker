# Kair.OS — attivare Gmail, dati live e traffico (una volta sola, ~30 minuti)

Alla fine: i voli arrivano da soli da Gmail (con posto, PNR, carta d'imbarco), lo stato è live,
e "Quando partire" usa gli orari reali dei mezzi. Le chiavi stanno solo nei **Secrets** di GitHub:
mai nel codice, mai in chat.

---

## 0. Rendi privato il repository (obbligatorio, 1 minuto)

Il repository `glint-tracker` oggi è **pubblico**: i file d'installazione con le tue chiavi sarebbero
scaricabili da chiunque abbia un account GitHub. La build con le chiavi è bloccata finché è pubblico.

1. github.com/mgiacomello/glint-tracker → **Settings** → **General** → in fondo *Danger Zone* →
   **Change repository visibility** → **Make private**.
2. Il repository contiene anche Chiaro/Marco OS: dopo il cambio controlla che i deploy su **Render** e
   **Vercel** ripartano (di norma sì: hanno accesso tramite la loro GitHub App).

---

## 1. Gmail → voli automatici (10 minuti)

Uno script che gira **nel tuo account Google** legge le email di prenotazione e carta d'imbarco
(ultimi 2 anni) e passa all'app solo i dati dei voli.

1. Apri **script.google.com** con l'account Gmail dove arrivano le conferme di volo
   → **Nuovo progetto** → rinominalo `Kair.OS bridge`.
2. Cancella il codice di esempio e incolla tutto il file **`gmail-bridge/Code.gs`**. Salva (icona dischetto).
3. In alto scegli la funzione **`setup`** → **Esegui** → *Rivedi autorizzazioni* → scegli il tuo account
   → *Avanzate* → *Vai a Kair.OS bridge (non sicuro)* → **Consenti**.
   È "non sicuro" solo perché lo script è tuo e non verificato da Google: legge la tua Gmail e non invia nulla a terzi.
4. In basso, nel **Log di esecuzione**, copia il valore dopo `TOKEN =`.
5. **Esegui il deployment** → **Nuovo deployment** → ingranaggio → **App web**:
   - *Esegui come*: **Me**
   - *Chi ha accesso*: **Chiunque** (protetto dal token)
   → **Esegui il deployment** → copia l'**URL dell'app web** (finisce con `/exec`).
6. Componi il valore finale (ti serve al passo 4):
   ```
   https://script.google.com/macros/s/....../exec?token=IL_TUO_TOKEN
   ```
   Prova: incollalo nel browser → deve comparire un JSON con i tuoi voli.

---

## 2. Dati voli live — AeroDataBox (5 minuti, gratis)

1. Vai su **rapidapi.com** → registrati.
2. Cerca **AeroDataBox** → scheda **Pricing** → piano **Basic** (gratuito, 400 unità/mese) → **Subscribe**.
3. Apri un endpoint qualsiasi: nel riquadro a destra copia il valore di **`X-RapidAPI-Key`**.

Quanto consuma: ogni volo seguito usa poche richieste; lo storico importato da Gmail ne usa una per volo,
una volta sola. Se superi la soglia, il piano Pro costa circa 8 $/mese.

---

## 3. Traffico e mezzi pubblici — Google Routes (10 minuti)

1. Vai su **console.cloud.google.com** → crea un progetto `Kairos`.
2. Google Maps Platform richiede un **account di fatturazione** (anche per la quota gratuita):
   *Fatturazione* → collega una carta. Consigliato: *Budget e avvisi* → budget di 5 € con avviso.
3. **API e servizi** → **Libreria** → cerca **Routes API** → **Abilita**.
4. **API e servizi** → **Credenziali** → **Crea credenziali** → **Chiave API** → copia la chiave.
5. Clicca la chiave per **limitarla** (consigliato, così è inutilizzabile fuori dalla tua app):
   - *Restrizioni API*: **Limita chiave** → solo **Routes API**
   - *Restrizioni applicazioni*: **App Android** → **Aggiungi**:
     - Nome pacchetto: `digital.giacomello.kairos`
     - Impronta SHA-1: `9A:48:53:11:04:D9:EA:87:0C:88:5F:43:B3:2D:E2:DA:1F:1F:81:A5`
   → **Salva**.
6. Facoltativo: *Quote* della Routes API → limite giornaliero (es. 300 richieste/giorno).

---

## 4. Inserisci le chiavi su GitHub (3 minuti)

github.com/mgiacomello/glint-tracker → **Settings** → **Secrets and variables** → **Actions** →
**New repository secret**, tre volte:

| Name | Secret |
|---|---|
| `GMAIL_BRIDGE_URL` | l'URL del passo 1.6 (con `?token=...`) |
| `AERODATABOX_KEY` | la chiave del passo 2.3 |
| `GOOGLE_MAPS_KEY` | la chiave del passo 3.4 |

---

## 5. Compila e installa (5 minuti)

1. **Actions** → workflow **Kair.OS build** → apri l'esecuzione più recente → **Re-run all jobs**.
   (Le esecuzioni rilanciate usano i Secrets attuali.)
2. Dopo ~5 minuti, in fondo alla pagina dell'esecuzione, sezione **Artifacts** → scarica **KairOS-apk** (zip).
3. Sul telefono apri lo zip:
   - **KairOS-telefono.apk** → installa: si aggiorna **sopra** la versione demo (stessa firma).
   - **KairOS-watch.apk** → installalo sull'orologio con Wear Installer 2.
4. Nell'app: **Impostazioni** → *Indirizzo di partenza* → **Salva**. In *Collegamenti* devono risultare
   tutti e tre **✓ attivo**. Poi tocca l'icona **busta**: importa i voli da Gmail.

Da qui in poi è tutto automatico: ogni ora lo script legge Gmail, ogni 15 minuti l'app aggiorna voli,
piano di uscita, scioperi e avvisi.
