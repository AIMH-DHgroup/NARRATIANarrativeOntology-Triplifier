# Verifiche Narratia

[Indice](../README.md) · [Software](../docs/SOFTWARE.md)

## Stato attuale

Sono presenti due suite Java **standalone**, con metodo `main`:

- `NarratiaOntologyTest.java`: schema, namespace, parsing, popolamento e reasoning;
  richiama anche `OntologyExportTest`.
- `OntologyExportTest.java`: separazione dei modelli completo/compatto,
  validazione con import/SWRL, inferenze e serializzazione.

Il POM non configura `tests/` come directory di test. **`mvn test` non esegue
automaticamente queste suite**, anche se JUnit è dichiarato fra le dipendenze.

Le suite non sono riproducibili dai soli sorgenti attuali:

| Dipendenza richiamata | Problema |
|---|---|
| `narra.triplifier.model.OWLOntologyCreatorNoSupport` | Sorgente assente; importato da entrambe le suite |
| `narra.triplifier.resource.VocabularyNoSupport` | Sorgente assente; usato da NarratiaOntologyTest |
| `json/1montecastelli.json` | Fixture assente |
| `json/narratia-example.json` | Fixture assente |

Prima di eseguirle occorre riallinearle al creatore disponibile oppure recuperare
le dipendenze e fixture richieste. Eventuali `.class` preesistenti in `target/`
non dimostrano che le classi siano ricostruibili dai sorgenti consegnati.
Occorre inoltre riesaminare le aspettative: i test conservano riferimenti al
vecchio namespace Narratia, mentre la costante corrente usa
`https://w3id.org/narratia/ontology/narrative#`; anche i vincoli before/after
del creatore sono diversi dalle descrizioni
storiche. Recuperare le sole classi mancanti non garantisce quindi suite superate.

## Copertura prevista dal codice dei test

Le asserzioni delle suite riguardano, fra l'altro:

- selettore CRM, precedenza JVM, migrazione degli IRI e rimozione dei frammenti legacy;
- equivalenze Narratia/Narrative e gerarchie CRM/HDT, nelle due varianti richiamate;
- edifici, siti, epigrafi, P46/P106 distinti e gerarchia P65/P128/P130;
- testi delle iscrizioni, destinatari/committenti, parti di siti e riferimenti Wikidata;
- inizio/fine esistenza, periodo, localizzazione, modelli 3D, aree e media;
- isolamento dell'export compatto, prefissi, assiomi condivisi e round-trip RDF/XML;
- consistenza usando basi/import/regole SWRL e separazione dalle inferenze esportate.

Questo elenco descrive **l'intento delle asserzioni presenti**, non risultati
ottenuti nella revisione documentale. I controlli delle classi di export non
sostituiscono inoltre una prova end-to-end delle combinazioni dei flag in `Triplify`.

## Comandi dopo il ripristino dei prerequisiti

Con Maven nel PATH, JDK 17 e dalla root del progetto, compilare prima la pipeline.
Continuare a ogni passo soltanto dopo esito positivo:

```powershell
mvn -DskipTests compile dependency:build-classpath "-Dmdep.outputFile=target/test-classpath.txt"
$cp = "target/classes;" + (Get-Content -Raw "target/test-classpath.txt").Trim()
New-Item -ItemType Directory -Force "target/test-classes"
javac --release 8 -encoding UTF-8 -cp $cp -d "target/test-classes" tests/*.java
java -Dnarra.crm.namespace=cidoc-crm -cp "target/test-classes;$cp" NarratiaOntologyTest cidoc-crm
java -Dnarra.crm.namespace=erlangen -cp "target/test-classes;$cp" NarratiaOntologyTest erlangen
```

Per la sola suite di export sostituire la classe main con `OntologyExportTest`,
mantenendo override e argomento del namespace. Anche questa suite richiede il
creatore NoSupport mancante. Conservare il classpath risolto dal POM, in particolare
JGraphT 1.2.0, anziché aggiungere indiscriminatamente JAR di altre versioni.

## Controllo manuale della pipeline

Seguire l'[avvio documentato](../docs/SOFTWARE.md#2-compilazione-e-avvio) con un
file presente, per esempio `json/iscrizioni_segobriga.json`, un output dedicato
e percorsi di report/log validi. Verificare:

1. caricamento del JSON e della base senza eccezioni nel log;
2. messaggio di consistenza e assenza di errori interni del popolatore;
3. aggiornamento dell'output, rilettura RDF/XML e presenza della narrazione attesa;
4. contenuto coerente con la [matrice di export](../docs/SOFTWARE.md#4-che-cosa-contiene-il-file-salvato).

Non aspettarsi un named graph su Fuseki: l'upload nella main è commentato.
Un file esistente o un processo terminato senza errore non bastano a provare una
conversione completa, perché alcune eccezioni sono intercettate e solo registrate.

## Verifiche effettuate per la documentazione

Analisi statica del codice e controllo dei riferimenti locali. Nell'ambiente
di revisione è disponibile OpenJDK 17.0.4.1, ma `mvn` non è nel PATH.
Non sono stati eseguiti compilazione Maven, suite Java o pubblicazione su Fuseki.
