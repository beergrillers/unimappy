# UniMappy

UniMappy è un'applicazione JavaFX per la visualizzazione e l'esplorazione interattiva della mappa d'Italia, con informazioni su città, collegamenti stradali e punti di interesse.

## Caratteristiche principali

- Visualizzazione della mappa d'Italia con città collegate graficamente
- Elenco delle principali città italiane
- Dettagli su ogni città: coordinate, collegamenti, punti di interesse (hotel, ristoranti, stazioni di servizio, ecc.)
- Overlay grafico di connessioni e punti sulla mappa
- Interfaccia moderna
- Navigazione tra homepage, mappa e impostazioni

### Calcolo e Visualizzazione di Percorsi
UniMappy integra un potente sistema di routing per pianificare viaggi tra le città:
- **Selezione di partenza e arrivo**: L'utente può scegliere due città per calcolare il percorso più breve.
- **Evidenziazione del tragitto**: Il percorso calcolato viene disegnato e messo in risalto direttamente sulla mappa.
- **Gestione degli errori**: Se non esiste un collegamento diretto o se vengono inseriti dati non validi, il sistema fornisce un feedback chiaro e non bloccante.

### Gestione dei Punti di Interesse (POI)
Per arricchire l'esplorazione, è possibile visualizzare diversi tipi di punti di interesse:
- **Filtro per categoria**: L'utente può scegliere di mostrare o nascondere categorie di POI come hotel, ristoranti e stazioni di servizio.
- **Visualizzazione sulla mappa**: I POI selezionati appaiono come icone specifiche sulla mappa, fornendo un contesto visivo immediato.

### Requisiti
- Java 17 o superiore
- Maven

### Compilazione

Per compilare il progetto:

```sh
mvn clean compile
```

oppure

```sh
mvn compile
```

### Esecuzione

Per avviare l'applicazione:

```sh
mvn exec:java -Dexec.mainClass="change.it.Runner"
```

Se il plugin `org.codehaus.mojo.exec-maven-plugin` è configurato nel `pom.xml`, il parametro `-Dexec.mainClass` può essere omesso.

Per passare argomenti da linea di comando:

```sh
mvn exec:java -Dexec.mainClass="change.it.Runner" -Dexec.args="arg1 arg2"
```

### Creazione archivio JAR

Per generare il file JAR eseguibile nella cartella `target`:

```sh
mvn package
```

### Installazione nel repository locale

```sh
mvn install
```

## Casi d'uso

- Esplorazione delle città italiane e delle loro connessioni principali
- Visualizzazione di hotel, ristoranti e altri punti di interesse per ogni città
- Analisi delle distanze e delle tipologie di collegamento tra città
- Consultazione rapida di informazioni geografiche e turistiche

## Note aggiuntive

- L'interfaccia grafica consente di navigare tra homepage, mappa e impostazioni tramite pulsanti dedicati.
- I dati della mappa sono caricati da file JSON e visualizzati dinamicamente.
- L'applicazione è pensata per progetti universitari, demo o come base per sistemi informativi turistici.



