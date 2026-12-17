# Security Policy — WoundApp Docs

**Versione app:** v1.7.0-docs (versionCode 62) · `com.daveide.wounddocs` · aggiornato a dicembre 2026 (libreria del database: SQLCipher per Android 4.17.0, SQLite 3.53.3; dipendenze controllate sul database OSV il 17/12/2026: 108 librerie, nessuna vulnerabilità nota; OSV non vede SQLite dentro SQLCipher, vedi la sezione 3)

> **EN summary** — Coordinated vulnerability disclosure for the WoundApp Docs repository and
> APK. Report security issues to **dev.davide@pm.me**; expect an acknowledgement and initial
> assessment within ~30 days. The app is 100% offline (no INTERNET permission). Dependencies
> are pinned in `app/build.gradle.kts`. A CycloneDX SBOM is planned. The EU Cyber Resilience
> Act (Reg. (EU) 2024/2847, fully applicable December 2027) is tracked as an upcoming
> obligation. Exports (PDF and single-patient backup) are tracked in the local audit log.
> Planned hardening: full crypto-binding of the DB key to biometrics (with a re-enrollment
> recovery strategy). Known limitation (checked 17 December 2026): the SQLite inside SQLCipher for
> Android 4.17.0 (3.53.3) is affected by ten vulnerabilities fixed in SQLite 3.54.0; exposure
> is believed to be low but has not been tested, and the move to SQLCipher 4.20 or later is
> the next planned work (see section 3). A security review of the 1.7.0 changes (17 December
> 2026), done by reading the code without running it, confirmed no vulnerabilities. Two
> hypotheses about the login, already present in 1.6.9 and not tested on a device, remain
> open. The review also found that Barthel Index values are not re-checked when a backup is
> restored (see section 6).

---

## 1. Segnalazione di vulnerabilità (vulnerability disclosure)

- **Contatto:** dev.davide@pm.me (indicare "SECURITY" nell'oggetto).
- **Finestra di risposta:** presa in carico e prima valutazione entro **~30 giorni** dalla
  segnalazione. Trattandosi di un progetto a sviluppatore singolo, tempi di correzione e
  rilascio dipendono dalla gravità; le vulnerabilità che compromettono la cifratura dei dati
  paziente hanno priorità massima.
- **Cosa includere:** versione app/branch, passi di riproduzione, impatto stimato, eventuale
  PoC. È gradita la divulgazione coordinata (nessuna pubblicazione prima del fix o della
  scadenza concordata).

## 2. Ambito (scope)

- L'**APK** dell'applicazione e il **codice di questo repository**.
- L'app è **100% offline**: nessun permesso INTERNET, nessun server, nessuna API remota.
  Non esistono quindi superfici di rete lato sviluppatore; le classi di rischio rilevanti
  sono: cifratura locale (DB SQLCipher, foto, backup), autenticazione, gestione chiavi,
  parsing dei file di backup importati, permessi/IPC Android.
- Fuori ambito: vulnerabilità del sistema operativo o del dispositivo dell'utente,
  social engineering, accesso fisico a dispositivo sbloccato.

## 3. Dipendenze

- Le dipendenze sono **pinnate a versioni esatte** in [`app/build.gradle.kts`](app/build.gradle.kts)
  (nessun range dinamico). Stack principale: Kotlin, Jetpack Compose, Room + SQLCipher,
  AndroidX Security Crypto, AndroidX Biometric.
- Una **SBOM in formato CycloneDX è pianificata** (non ancora pubblicata): sarà generata a
  partire dal grafo Gradle e allegata alle release.
- **Limite noto (controllo del 17/12/2026).** SQLCipher per Android 4.17.0 contiene SQLite
  3.53.3. L'elenco pubblico di sqlite.org riporta dieci vulnerabilità corrette nella 3.54.0
  (da CVE-2026-119371 a CVE-2026-119379, e CVE-2026-119591), che quindi riguardano anche la
  3.53.3. Per sfruttarle servono istruzioni SQL scritte dall'attaccante, file di database,
  WAL o changeset costruiti apposta, oppure le estensioni FTS e R-Tree. L'app esegue solo
  interrogazioni fisse sul proprio database cifrato, non usa quelle estensioni e importa i
  backup come JSON, non come file SQLite: l'esposizione è ritenuta bassa, ma non è stata
  verificata con prove. La correzione è passare a SQLCipher 4.20 o successivo (SQLite 3.54.1
  o successivo), che richiede strumenti di compilazione più recenti: è il prossimo lavoro
  pianificato.

## 4. Cyber Resilience Act (CRA)

Il **Reg. (UE) 2024/2847 (CRA)** si applicherà **direttamente anche alle micro-imprese**,
con piena applicazione a **dicembre 2027**. Adempimenti futuri tracciati per questo
prodotto: SBOM, processo documentato di gestione delle vulnerabilità (questa policy ne è la
base), aggiornamenti di sicurezza per il periodo di supporto, marcatura CE ai sensi del CRA.
(La NIS2 non è direttamente applicabile allo sviluppatore; può rilevare come requisito di
supply-chain dei clienti sanitari.)

## 5. Misure attuali (sintesi)

- DB Room + SQLCipher AES-256; chiave 256-bit casuale in EncryptedSharedPreferences
  (MasterKey Keystore AES256_GCM), applicata correttamente (con migrazione rekey dei DB
  legacy); DB aperto **solo dopo il login** nel percorso normale di avvio (due ipotesi
  aperte: sezione 6, punto 2).
- Foto cifrate (EncryptedFile AES-256-GCM, nomi UUID); backup cifrato
  PBKDF2-HMAC-SHA256 600.000 iterazioni + AES-256-GCM, password ≥12 caratteri, limiti
  anti-OOM (600 MB file / 500 MB decompresso).
- Login biometrico (BIOMETRIC_STRONG) o credenziale dispositivo, CryptoObject su chiave
  Keystore auth-bound; FLAG_SECURE sempre attivo; allowBackup=false; timeout sessione 5 min;
  root detection; R8 in release; firma release da `keystore.properties` (gitignorato).
- Audit log locale delle principali operazioni su pazienti e sessione, **incluse le
  esportazioni** (`EXPORT_PDF`, `EXPORT_PATIENT_BACKUP`) e le operazioni documentali su
  lesioni/medicazioni (`DELETE_WOUND`, `DELETE_DRESSING`, `UPDATE_DRESSING`, `UPDATE_WOUND`).
- **Bozza anti-timeout** dei form in corso salvata cifrata in **EncryptedSharedPreferences**
  (stessa protezione delle preferenze cifrate), con ripresa al rientro.

Dettagli completi in [`docs/DOCUMENTAZIONE_TECNICA_SICUREZZA.md`](docs/DOCUMENTAZIONE_TECNICA_SICUREZZA.md).

## 6. Hardening pianificato

Dichiarato esplicitamente come **non ancora implementato**:

1. **Binding crittografico completo della chiave DB alla biometria** — oggi la chiave DB è
   custodita in EncryptedSharedPreferences e l'autenticazione esercita un CryptoObject
   auth-bound; il passo successivo è derivare/avvolgere la chiave DB direttamente con una
   chiave Keystore richiedente autenticazione, con una **strategia di recupero documentata
   per il re-enrollment biometrico** (evitare lock-out dei dati clinici).
2. **Controllo della sessione su ogni schermata interna.** Oggi il login è la prima
   schermata dell'app; le schermate interne non controllano di nuovo la sessione. Due
   controlli di sicurezza del codice (8/11/2026 sulla 1.6.9; 17/12/2026 sulle modifiche della
   1.7.0) hanno lasciato aperte due ipotesi, lette nel codice e **non provate su un
   dispositivo**. Nella prima, un'altra app installata sullo stesso telefono potrebbe avviare
   WoundApp Docs direttamente su una schermata interna, senza il login. Nella seconda, le
   schermate interne potrebbero tornare senza login quando Android ricrea l'app (per esempio
   dopo averla chiusa in secondo piano per liberare memoria), e il conteggio dei 5 minuti di
   inattività ripartirebbe. In tutti e due i casi il database si aprirebbe, perché la sua
   chiave non dipende ancora dall'autenticazione (punto 1). La correzione pianificata è far
   verificare la sessione a ogni schermata interna prima di aprire i dati.
3. **Controllo dei valori dell'indice di Barthel al ripristino di un backup.** Il modulo
   dell'app accetta solo i punteggi previsti per ogni voce. Al ripristino, invece, l'app
   salva i valori e il totale così come sono scritti nel file. Un file di backup preparato o
   modificato fuori dall'app può quindi portare un totale che il modulo non produce, e l'app
   lo mostra nel grafico e nel report PDF. Per ripristinare un file serve comunque la sua
   password. La correzione pianificata è ricalcolare il totale dalle dieci voci e scartare le
   valutazioni con valori non previsti.

(L'audit dell'export, in precedenza elencato qui come mancante, è stato **implementato**:
l'export del report di documentazione PDF e del backup del singolo paziente sono tracciati
nel registro attività con le azioni `EXPORT_PDF` ed `EXPORT_PATIENT_BACKUP`.)

(L'AAD sull'intestazione del backup, in precedenza elencata qui, è **implementata** dal
formato v3: magic, versione, sale e IV sono autenticati nel GCM.)

## 7. Ringraziamenti

Le segnalazioni responsabili saranno accreditate (se gradito al segnalante) nelle note di
rilascio.
