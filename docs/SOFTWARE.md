# Software Narratia

[Indice](../README.md) · [JSON](INPUT_JSON.md) · [Ontologia](ONTOLOGIA.md) · [Verifiche](../tests/README.md)

Questa guida descrive il codice presente nel repository. I percorsi di sorgente
citati sotto sono relativi a `src/narra/triplifier/`.

## 1. Architettura e pipeline

| Componente | Responsabilità |
|---|---|
| `Triplify.java` | Orchestrazione, argomenti, configurazione, salvataggio e connessione Fuseki |
| `model/JsonToJava.java` | Lettura UTF-8 del JSON e costruzione degli oggetti applicativi |
| `resource/` | Narrative, Event, Proposition, Entity, fonti, media e riferimenti Wikidata |
| `resource/Vocabulary.java` | Namespace e nomi dei termini ontologici |
| `resource/CrmNamespace.java` | Scelta CRM immutabile per classloader/esecuzione |
| `model/OWLOntologyCreator.java` | Dichiarazioni, gerarchie, domini/range ed equivalenze dello schema |
| `model/OWLOntologyPopulator.java` | Individui, relazioni e letterali ricavati dalla narrazione |
| `model/ReferenceOntologyMigration.java` | Normalizzazione CRM e rimozione dei frammenti ritirati dalla base in memoria |
| `model/OntologyExportModels.java` | Separazione del modello compatto da quello di validazione |
| `model/ModelMerger.java` | Fusione nel ramo `swrl_rules` |
| `reasoner/ExplanationReasonerModel.java` | Openllet non-buffering, consistenza e spiegazioni |
| `reasoner/OWLReasonerAndTest.java`, `ImportAxioms.java` | Generazione opzionale delle inferenze e report |
| `util/Log4JClass.java` | Inizializzazione del logging |

### Sequenza di `Triplify.main`

1. Inizializza il logger e legge la risorsa classpath `config.properties`.
2. Crea un manager OWLAPI condiviso dall'esecuzione e un `AutoIRIMapper`
   ricorsivo su `folderOntologies`.
3. Risolve gli argomenti CLI e individua un file o i `.json` immediatamente
   contenuti nella directory di input, senza ricorsione né ordinamento esplicito.
4. Per ogni input chiama `JsonToJava.loadJSON`.
5. Se `swrl_rules` è assente/vuoto carica `imported_ontologies`; altrimenti fonde
   i due percorsi `importedOntologies` e `swrl_rules`, con IRI risultante
   `https://dlnarratives.eu`. `importedOntologies` è un singolo percorso:
   la suddivisione di una lista separata da virgole è commentata.
6. Prepara `OntologyExportModels`, il report delle classi e il reasoner.
7. Con `expanseOntology=true`, crea lo schema e popola gli individui. In modalità
   compatta copia gli assiomi generati nel modello completo per validarli.
8. Controlla la consistenza. Con `doReasoning=true` precomputa inferenze,
   registra l'albero delle classi e invoca i generatori selezionati.
9. Se l'esito finale è positivo salva il modello scelto in RDF/XML.
10. Costruisce la connessione Fuseki; non esegue un caricamento remoto.

Il controllo di consistenza rimane attivo con `doReasoning=false`.
`expanseOntology=false` salta sia schema sia popolamento, ma il JSON viene
comunque letto. Il ramo di fusione usa un manager interno distinto: il mapper
registrato dalla main non viene trasferito automaticamente a quel manager.

## 2. Compilazione e avvio

Il POM usa `src/` come directory Java e copia nel classpath le sue risorse non
Java. Dichiara source/target `1.8`, OWLAPI 5.1.19, Openllet 2.6.5, Gson 2.8.9,
Log4j 1.2.17, JTS 1.19.0, JGraphT 1.2.0 e dipendenze GeoTools, Blazegraph e
Sesame. Le dichiarazioni Jena includono `apache-jena` 4.3.2 e
`apache-jena-libs` 4.2.0; la risoluzione effettiva dipende da Maven.
GeoTools usa anche il repository OSGeo dichiarato nel POM.

Usare JDK 17 come ambiente di lavoro; il target bytecode Java 8 non prova la
compatibilità Java 8 dell'intero insieme di dipendenze.

### Terminale PowerShell

Dalla root, con Maven nel PATH:

```powershell
mvn -DskipTests compile dependency:build-classpath "-Dmdep.outputFile=target/runtime-classpath.txt"
# Continuare solo se il comando termina con successo.
$cp = "target/classes;" + (Get-Content -Raw "target/runtime-classpath.txt").Trim()
java -cp $cp narra.triplifier.Triplify `
  "json/iscrizioni_segobriga.json" `
  "target/iscrizioni_segobriga.owl" `
  "http://localhost:3030/narratives" `
  "target/classTrees-segobriga.txt"
```

Su Linux/macOS il separatore del classpath è `:` anziché `;`; i percorsi sono
case-sensitive. La configurazione contiene `Target/`, mentre la directory
presente è `target/`: adattare `owl_path` e `folderOntologies` all'ambiente.
Il manifest Maven indica `com.mypackage.MyClass` e il packaging non raccoglie
tutte le dipendenze: `java -jar` non è l'avvio operativo previsto.

### Eclipse

Importare come progetto Maven, aggiornare le dipendenze, impostare la working
directory alla root ed eseguire `narra.triplifier.Triplify` come Java Application.
Inserire i quattro valori sotto nei Program arguments; gli override `-D...`
vanno nei VM arguments. Dopo modifiche alle risorse, aggiornare/buildare il
progetto per aggiornare la copia nel classpath.

### Argomenti posizionali

| Indice | Significato | Fallback se assente o stringa vuota |
|---|---|---|
| 0 | File JSON oppure directory JSON | `jsonpath` |
| 1 | Percorso del file RDF/XML | `owl_path` |
| 2 | URL del dataset Fuseki, non nome del grafo | Stringa vuota |
| 3 | Report classi/spiegazioni | `classTreesReportFile` |

Non esiste un argomento per scegliere un file properties esterno o una modalità
«solo locale». L'endpoint non ha una chiave di fallback nel properties.
La stringa vuota non è un'opzione esplicita per disabilitare la connessione.

## 3. Configurazione

La main carica `config.properties` tramite classloader: il sorgente è
[`src/config.properties`](../src/config.properties), la copia Maven è
`target/classes/config.properties`. I percorsi al suo interno sono risolti
rispetto alla working directory, non alla directory del file properties.

### Parametri della pipeline

| Chiave | Funzione e valore nella copia corrente |
|---|---|
| `jsonpath` | Input di fallback: `./json/iscrizioni_segobriga.json` |
| `owl_path` | Output di fallback: `./Target/n.owl` |
| `imported_ontologies` | Base del ramo normale: `modelDoc/imported-ontologies.owl` |
| `folderOntologies` | Ricerca ricorsiva degli IRI locali: `Target/` |
| `expanseOntology` | `true`: aggiunge schema e dati; confronto case-insensitive con `true` |
| `doReasoning` | `false`: materializzazione disabilitata; confronto case-insensitive con `true` |
| `export_reference_ontologies` | `false` nella copia; default implementato `true` se assente |
| `crm_namespace` | `cidoc-crm`; alternativa `erlangen` |
| `classTreesReportFile` | `/tmp/classTrees.txt`; aperto anche con materializzazione disabilitata |
| `reportFile` | `/tmp/report.txt`; report dei generatori nel ramo di materializzazione |
| `fusekiUser`, `fusekiPsw` | Utente/password passati a `RDFConnection.connectPW` |
| `swrl_rules` | Percorso opzionale che attiva il ramo di fusione; commentato nella copia |
| `importedOntologies` | Altro percorso del ramo di fusione; distinto da `imported_ontologies` |
| `expandOntology` | Prefissi dell'export completo; assente nella copia, distinto da `expanseOntology` |

Per `expanseOntology`, `doReasoning` e `expandOntology`, qualsiasi valore diverso
da `true` (anche assente) non attiva il ramo; non viene applicato `trim()`.
`export_reference_ontologies` rimuove spazi, ignora maiuscole e accetta solo
`true`/`false`; valori diversi, inclusa stringa vuota, causano un errore.

Le chiavi presenti `conn_str`, `imported_ontologies2`, `ontology1`, `ontology2`,
`login`, `pw`, `baseURI`, `ontoUtility_path`, `trigFile_path` non governano il
flusso attivo della main `Triplify`. In particolare `login`/`pw` non sono le
credenziali Fuseki e `trigFile_path` non abilita un export TriG.

### Selezione dei generatori di inferenze

Tutte le chiavi seguenti hanno valore corrente `no`. Soltanto `yes`, senza
distinzione di maiuscole e senza trim, attiva il relativo generatore; vengono
utilizzate solo con `doReasoning=true`.

| Chiave | Assiomi generati |
|---|---|
| `InferClassAssertionAxiom` | Tipi degli individui |
| `InferSubClassAxiom` | Sottoclassi |
| `InferEquivalentClassAxiom` | Equivalenze di classi |
| `InferDisjointClassesAxiom` | Disgiunzioni di classi |
| `InferPropertyAssertion` | Asserzioni di proprietà |
| `InferInverseObjectPropertiesAxiom` | Proprietà oggetto inverse |
| `InferEquivalentObjectPropertyAxiom` | Equivalenze di proprietà oggetto |
| `InferSubObjectPropertyAxiom` | Sottoproprietà oggetto |
| `InferEquivalentDataPropertiesAxiom` | Equivalenze di proprietà dato |
| `InferSubDataPropertyAxiom` | Sottoproprietà dato |
| `InferObjectPropertyCharacteristicAxiom` | Caratteristiche di proprietà oggetto |
| `InferDataPropertyCharacteristicAxiom` | Caratteristiche di proprietà dato |

### Selezione CRM

`CrmNamespace` legge prima l'override JVM `narra.crm.namespace`, poi la risorsa
properties se l'override è assente/vuoto. Normalizza spazi e maiuscole; una
configurazione assente/vuota seleziona `cidoc-crm`. Altri valori causano errore.

```powershell
java -Dnarra.crm.namespace=erlangen -cp $cp narra.triplifier.Triplify ...
```

La scelta è statica: occorre riavviare l'applicazione per cambiarla.
`ReferenceOntologyMigration.prepare` normalizza in memoria gli IRI CRM,
comprese le forme Man-Made/Human-Made di E24/E71/E22/E25, e ripulisce
Expression_Fragment. Non modifica i file OWL in `modelDoc/` e non aggiorna
integralmente la versione del CRM. In export compatto la preparazione riguarda
anche la base di validazione, oltre al modello usato dal creatore.

### Namespace Narratia effettivo

`Vocabulary.narra` vale
`"https://w3id.org/narratia/ontology/narrative#"`, senza spazi iniziali.
Non è selezionabile tramite properties ed è concatenato ai nomi dei termini.
È una costante Java `static final`: dopo una modifica ricompilare anche le
classi che la usano, perché il compilatore può incorporarne il valore.
Un rebuild completo in Eclipse o `mvn clean compile` evita il riuso di bytecode
con il vecchio namespace; aggiornare soltanto `config.properties` non basta.

Il cambio della costante riguarda gli assiomi generati nelle nuove esecuzioni.
Non rinomina i termini negli OWL già salvati o nei modelli di riferimento caricati:
`ReferenceOntologyMigration` normalizza gli IRI CRM, non effettua una migrazione
generale da `https://dlnarratives/NNont#` al namespace Narratia corrente.
Una base con vecchi termini Narratia può quindi conservarli accanto ai nuovi.
Rigenerare gli output e aggiornare i prefissi delle query SPARQL che usano il
vecchio namespace. Gli IRI degli individui sotto `https://dlnarratives.eu/`
e la convenzione del grafo HC16 sono distinti da questo cambio di vocabolario.
Alcune asserzioni dei test usano ancora il vecchio namespace.

## 4. Che cosa contiene il file salvato

| `export_reference_ontologies` | `doReasoning` | Modello selezionato per il salvataggio |
|---|---|---|
| `false` | `false` | Soli assiomi espliciti dello schema e del popolatore |
| `false` | `true` | Stesso modello compatto; le inferenze restano fuori dall'export |
| `true` | `false` | Ontologia caricata e modificata da schema/popolamento |
| `true` | `true` | Nuova ontologia riempita dai generatori di inferenze selezionati |

L'ultima combinazione **non esegue un'unione esplicita con gli assiomi originali**:
`ImportAxioms.ontologyFromOpenllet` crea un'ontologia vuota e la riempie con
`InferredOntologyGenerator`. Se tutti i generatori sono disabilitati il modello
risultante non riceve assiomi dai generatori. Non presumere quindi che
«export completo + reasoning» conservi tutte le annotazioni, gli import e i dati
asseriti. Nel ramo senza materializzazione il salvataggio della root ontology
non equivale a incorporare fisicamente tutti gli assiomi della chiusura degli import.

L'export compatto conserva equivalenze e riferimenti esterni generati dal Java,
compresi assiomi scritti direttamente su termini esterni. Non è un filtro per
namespace: nasce come modello separato e non eredita import o metadati della
base. Le ontologie esterne restano necessarie per la validazione completa.
Con `expanseOntology=false` il modello compatto rimane privo di schema e dati.

I prefissi del compatto vengono impostati sempre; quelli del completo dipendono
da `expandOntology`. I prefissi non cambiano l'identità degli IRI.

## 5. Fuseki: connessione e grafo

Il codice attivo, dopo `manager.saveOntology`, esegue:

```java
RDFConnection conn = RDFConnection.connectPW(
    local, properties.getProperty("fusekiUser"), properties.getProperty("fusekiPsw"));
```

`local` è il terzo argomento CLI. Le operazioni `put`, `load`, `delete` e gli
esempi di aggiornamento presenti nelle vicinanze sono commentati. Non c'è una
chiusura esplicita della connessione e non c'è una verifica di pubblicazione.
La costruzione del client non dimostra né un'autenticazione riuscita né un upload.

Il popolatore crea un individuo `Heritage_Proposition_Set` con IRI:

```text
https://tool.dlnarratives.eu/{autore_codificato}_{Nid_codificato}
```

Questo individuo è contenuto nel digital twin e identifica il grafo previsto.
Una tripla su tale individuo in RDF/XML **non crea un named graph su Fuseki**.
Gli esempi commentati di `put` suggeriscono la sostituzione del grafo indicato,
ma non sono parte del comportamento attivo. Anche il blocco Blazegraph nella
main è commentato. Eventuali futuri interventi sull'upload dovranno mantenere
coerenti l'IRI HC16 generato e il nome del grafo remoto.

## 6. Output, diagnostica e input multiplo

- Creare prima le directory di output e report; adattare i percorsi `/tmp/`
  alla piattaforma. Il report classi può essere vuoto quando il modello è
  consistente e `doReasoning=false`.
- `Log4JClass` legge `log4j.properties`: console e file rotante
  `/tmp/triplify.log`, livello INFO nella copia corrente. La main richiama
  inoltre `PropertyConfigurator.configure` con le proprietà applicative.
- JSON e caricamento della base sono prima del `try/catch` principale per il
  singolo input; alcuni errori interrompono quindi la main. Altri errori vengono
  soltanto registrati. Anche creatore e popolatore intercettano eccezioni interne:
  un modello parziale può raggiungere il controllo di consistenza.
- La consistenza logica non garantisce la completezza della conversione. Controllare
  log, data di modifica e contenuto dell'OWL, non soltanto il codice di uscita.
  Un errore dopo il salvataggio può lasciare un file valido; un errore prima può
  lasciare un vecchio output preesistente.
- Nel costruttore di `ExplanationReasonerModel`, un errore di apertura report
  tenta di usare un logger non inizializzato: può manifestarsi come
  `NullPointerException` anziché come un messaggio chiaro sul percorso.
- Con input directory, output OWL e report vengono riutilizzati e il manager
  mantiene le ontologie caricate. Sono possibili sovrascritture, riuso di stato
  o errori di ontologia già caricata. Per risultati indipendenti usare una nuova
  esecuzione per file con destinazioni distinte.

## 7. Utility e risorse secondarie

| Componente | Stato |
|---|---|
| `TriplifyMoreJsons` | Variante batch con directory `./454json2/` codificata nel sorgente, manager per iterazione e upload commentato |
| `OWLOntologyPopulator2Nuova` | Popolatore alternativo, non istanziato dalla main principale |
| `MaterializeOntology` | Utility separata con percorsi Windows codificati nel sorgente; materializza tipi e relazioni oggetto e salva Turtle |
| `store/BlazegraphLoader` | Utility legacy; nessuna chiamata attiva dalla pipeline principale |
| `NarratiaDescriptions` | Lettura della risorsa `src/narratia-descriptions.json`; chiamata `applyTo` commentata nel creatore principale |

`MaterializeOntology` non legge i parametri della main e il suo controllo
esplicito di consistenza è commentato, nonostante stampi un messaggio di
consistenza. Non va confusa con `doReasoning` di `Triplify`.

Le classi `OWLOntologyCreatorNoSupport` e `VocabularyNoSupport`, citate da vecchi
documenti e dai test, non sono presenti tra i sorgenti. Non esiste un selettore
di variante nella CLI. Le descrizioni dello schema attivo provengono dal Java;
la risorsa JSON di descrizioni non viene applicata dalla pipeline corrente.

## 8. Verifica di questa revisione

Analisi statica di entry point, parser, creatore, popolatore, export e reasoning,
con controllo dei riferimenti locali. Java rilevato: OpenJDK 17.0.4.1.
Maven non disponibile nel PATH nell'ambiente di revisione: i comandi di build
sono istruzioni operative, non un build certificato da questa revisione.
Per lo stato delle suite consultare [Verifiche](../tests/README.md).
