# Narratia — triplificatore JSON → RDF/OWL

Applicazione Java che converte narrazioni JSON in un'ontologia popolata secondo
il modello Narratia, allineato alla Narrative Ontology, a CIDOC CRM e a HDT.
Il punto di ingresso è [`narra.triplifier.Triplify`](src/narra/triplifier/Triplify.java).

**Stato del codice:** il risultato viene salvato localmente in RDF/XML (`.owl`).
La connessione Fuseki è predisposta, ma tutte le chiamate di caricamento remoto
sono commentate: l'esecuzione corrente **non pubblica le triple nel triplestore**.

## Flusso

```text
config.properties + argomenti CLI
             │
JSON → JsonToJava → Narrative / Event / Proposition / Entity
             │
ontologia di riferimento + schema OWLOntologyCreator
             │
OWLOntologyPopulator → assiomi e individui
             │
Openllet: consistenza + materializzazione opzionale
             │
selezione del modello di export → file RDF/XML
             │
costruzione connessione Fuseki (nessun upload attivo)
```

Il popolamento comprende eventi, partecipanti con ruolo, fonti, luoghi,
geometrie, media, modelli 3D, edifici, siti e relative parti, epigrafi e iscrizioni.
Il catalogo JSON non viene esportato integralmente: sono utilizzate le entità
richiamate dal flusso di popolamento. Per campi e limitazioni vedere la guida JSON.

## Documentazione

| Documento | Contenuto |
|---|---|
| [Software](docs/SOFTWARE.md) | Architettura, configurazione completa, avvio, export, Fuseki e diagnostica |
| [Input JSON](docs/INPUT_JSON.md) | Formato, campi letti, mappature RDF, IRI e fallback |
| [Ontologia](docs/ONTOLOGIA.md) | Schema generato, gerarchie e allineamenti |
| [Verifiche](tests/README.md) | Stato delle suite e condizioni per eseguirle |

## Avvio rapido

Servono un JDK e Maven con le dipendenze del [`pom.xml`](pom.xml). Il POM compila
con source/target Java 8; questo non garantisce un runtime Java 8 per tutte le
dipendenze. Per l'ambiente di lavoro usare JDK 17. Il JAR non è autonomo e il
manifest contiene una main class segnaposto: usare Eclipse oppure il classpath.

1. Importare in Eclipse come progetto Maven, oppure predisporre Maven da terminale.
2. Aggiornare [`src/config.properties`](src/config.properties) e
   [`src/log4j.properties`](src/log4j.properties): adattare soprattutto i percorsi
   dei report e del log (`/tmp/...` nella copia corrente).
3. Eseguire dalla root del progetto, con directory di output/report già esistenti.

Esempio PowerShell (proseguire dopo il successo della compilazione):

```powershell
mvn -DskipTests compile dependency:build-classpath "-Dmdep.outputFile=target/runtime-classpath.txt"
$cp = "target/classes;" + (Get-Content -Raw "target/runtime-classpath.txt").Trim()
java -cp $cp narra.triplifier.Triplify `
  "json/iscrizioni_segobriga.json" `
  "target/iscrizioni_segobriga.owl" `
  "http://localhost:3030/narratives" `
  "target/classTrees-segobriga.txt"
```

L'endpoint è esemplificativo. Il file viene scritto prima della costruzione
della connessione e non viene caricato sul server. L'interfaccia CLI e le
condizioni di riuscita sono spiegate in [SOFTWARE.md](docs/SOFTWARE.md).

La configurazione corrente usa `expanseOntology=true`, `doReasoning=false`,
`export_reference_ontologies=false` e `crm_namespace=cidoc-crm`. Produce quindi
schema e dati espliciti in un export compatto, validandoli insieme alla base
ontologica. **Disabilitare la materializzazione non disabilita la consistenza.**

## Namespace

| Uso | IRI |
|---|---|
| Narratia | `https://w3id.org/narratia/ontology/narrative#` |
| Narrative Ontology | `https://dlnarratives.eu/ontology#` |
| Individui locali | `https://dlnarratives.eu/` |
| CRM predefinito | `http://www.cidoc-crm.org/cidoc-crm/` |
| CRM alternativo | `http://erlangen-crm.org/current/` |

La costante `Vocabulary.narra` usa il namespace Narratia indicato sopra,
senza spazi iniziali. Il precedente `https://dlnarratives/NNont#` non è più il
valore attivo; gli OWL preesistenti non vengono migrati automaticamente.
Dopo modifiche a questa costante ricompilare i sorgenti e rigenerare gli output.
CRM si seleziona con
`crm_namespace` oppure con l'override JVM `-Dnarra.crm.namespace=erlangen`.

## Stato delle verifiche

Questa documentazione è basata sui sorgenti presenti, non sugli OWL o `.class`
preesistenti in `target/`. Le suite in `tests/` richiamano due classi NoSupport
assenti e alcune fixture mancanti; non sono eseguite automaticamente dal POM.
Vedere [tests/README.md](tests/README.md) per i dettagli e i limiti delle verifiche.
