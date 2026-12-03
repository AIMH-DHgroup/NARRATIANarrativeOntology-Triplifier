# Ontologia Narratia: schema generato e popolamento

[Indice](../README.md) · [Software](SOFTWARE.md) · [JSON](INPUT_JSON.md)

Le fonti dello schema attivo sono
[`OWLOntologyCreator.java`](../src/narra/triplifier/model/OWLOntologyCreator.java)
e [`Vocabulary.java`](../src/narra/triplifier/resource/Vocabulary.java).
Le asserzioni sui dati provengono da
[`OWLOntologyPopulator.java`](../src/narra/triplifier/model/OWLOntologyPopulator.java).
`≡` indica equivalenza, `⊑` sottoclasse/sottoproprietà; le frecce fra individui
indicano asserzioni. Le tabelle descrivono i moduli principali, non un elenco
esaustivo di ogni assioma della base importata.

## 1. Namespace e base ontologica

| Prefisso documentale | Namespace |
|---|---|
| nnont | `https://w3id.org/narratia/ontology/narrative#` |
| nont | `https://dlnarratives.eu/ontology#` |
| base degli individui | `https://dlnarratives.eu/` |
| crm | `http://www.cidoc-crm.org/cidoc-crm/` oppure `http://erlangen-crm.org/current/` |
| hdto | `http://isl.ics.forth.gr/ontology/echoes/` |
| crmdig | `http://www.cidoc-crm.org/extensions/crmdig/` |
| crminf | `http://www.cidoc-crm.org/extensions/crminf/` |
| crminfHdt | `http://www.cidoc-crm.org/extensions/crminf/` |
| crmsci | `http://www.cidoc-crm.org/extensions/crmsci/` |
| crmsciHdt | `http://www.cidoc-crm.org/extensions/crmsci/` |
| crmgeo | `http://www.ics.forth.gr/isl/CRMgeo/` |
| geo | `http://www.opengis.net/ont/geosparql#` |
| efrbroo (nome storico Java) | `http://iflastandards.info/ns/lrm/lrmoo/` |
| time | `http://www.w3.org/2006/time#` |
| cnt | `http://www.w3.org/2011/content#` |

Si usano inoltre RDF/RDFS/OWL/XSD e Dublin Core. I nomi locali nelle sezioni
seguenti appartengono a **nnont**, salvo indicazione diversa. La costante Java
esatta è `Vocabulary.narra = "https://w3id.org/narratia/ontology/narrative#"`,
senza spazi iniziali. Per esempio, la classe Narrative generata usa l'IRI
`https://w3id.org/narratia/ontology/narrative#Narrative`.
Il namespace `https://dlnarratives/NNont#` della vecchia documentazione non è
quello della costante corrente.

La pipeline carica normalmente `modelDoc/imported-ontologies.owl`.
`ReferenceOntologyMigration` normalizza in memoria gli IRI CRM secondo
`crm_namespace`, inclusi i nomi Man-Made/Human-Made di E24/E71/E22/E25, e rimuove
Expression_Fragment/F23 dal profilo trattato. Non riscrive i file di riferimento
né aggiorna integralmente la versione del CRM. Le costanti CRMinf/CRMsci attive
coincidono ora con quelle del modulo HDT; i vecchi valori sono commentati.
La base caricata può comunque contenere termini storici: il selettore CRM non
costituisce una migrazione generale delle estensioni.

Non è implementata una rinomina generale dei termini del precedente namespace
Narratia verso w3id. Anche la pulizia di Expression_Fragment usa un elenco
esplicito di IRI: quello nel namespace Narratia corrente, quello della Narrative
Ontology e F23 nei namespace LRMoo/Erlangen. Non comprende esplicitamente
`https://dlnarratives/NNont#Expression_Fragment`. Un'ontologia storica con quel
termine non va quindi considerata automaticamente ripulita o migrata.
Per ricompilazione, rigenerazione e query vedere
[Namespace Narratia effettivo](SOFTWARE.md#namespace-narratia-effettivo).

La dichiarazione di equivalenza a un termine esterno non scarica da sola la sua
ontologia. La validazione usa gli assiomi caricati e la chiusura degli import;
gli assiomi della base e quelli generati sono distinti nell'export compatto.

## 2. Nucleo narrativo

Sono allineate alle classi omonime della Narrative Ontology: Narrative,
Narration, Biography, Fabula, Proposition, ActorWithRole e Role.
Le equivalenze delle proprietà sono assiomi di equivalenza fra proprietà,
distinti da quelli fra classi.

```text
Narrative ⊑ Information_Object ≡ CRM E73
Biography ⊑ Narrative
Narration ⊑ Work                     Work allineato a LRMoo F1
Fabula ⊑ Period ≡ CRM E4
Event ≡ CRM E5
Actor ≡ CRM E39; Person ≡ CRM E21; Place ≡ CRM E53

Event --partOfNarrative--> Narrative
Proposition --propSubject--> Event
Proposition --propPredicate--> proprietà della relazione
Proposition --propObject--> entità coinvolta
Proposition --propPredicate--> hadParticipant
Proposition --propObject--> ActorWithRole
ActorWithRole --hasSubject--> Actor
ActorWithRole --hasRole--> Role
```

`hadParticipant` usa la risorsa intermedia con ruolo; non è una semplice
equivalenza a CRM P11 verso l'attore. Il ruolo è un individuo, anche se una
descrizione testuale legacy nel creatore lo chiama letterale: fanno fede gli assiomi.

Le proposizioni reificano il predicato: la presenza di `propPredicate`
non equivale ad asserire direttamente quella relazione fra evento e oggetto.
Il popolatore aggiunge i collegamenti generici `hasEntity`/`isEntityOf`, la creazione della
narrazione con narratore, e il modello di credenze/fonti. `isPresentedBefore`
segue l'ordine delle voci JSON, non `position` né l'ordinamento cronologico.
La presenza di una classe nello schema non implica che ogni JSON ne produca
istanze: per esempio la definizione di Fabula non sostituisce una regola di popolamento.

## 3. Patrimonio tangibile

```text
Tangible_Heritage_Entity ≡ HDT HC3
├── Building
│   ├── Church
│   ├── Castle
│   └── Monastery
├── Epigraph
├── RockEngraving
└── Site ≡ CRM E27
```

Building, Epigraph e RockEngraving sono anche sottoclassi di
Physical_Human_Made_Thing (CRM E24). Castle e Monastery sono edifici.
Site è una Physical_Feature e non viene forzato a essere un Physical_Object E19.
L'allineamento E27 → HC3 esprime il profilo patrimoniale di questa applicazione.

| Supporto locale | Equivalente | Gerarchia locale principale |
|---|---|---|
| Physical_Feature | E26 | Physical_Thing |
| Physical_Human_Made_Thing | E24 | Physical_Thing |
| Inscription | E34 | Linguistic_Object e Mark |
| Linguistic_Object | E33 | Information_Object |
| Mark | E37 | Visual_Item |
| Visual_Item | E36 | Information_Object |
| Material | E57 | Type |

Il supporto fisico **Epigraph** è distinto dal contenuto simbolico
**Inscription**. Analogamente RockEngraving è distinto dal Visual_Item mostrato.
Information_Object appartiene ai rami Propositional_Object e Symbolic_Object;
la base di riferimento contribuisce alle gerarchie generali.

### Proprietà fisiche e simboliche

| Proprietà locale | Equivalente CRM | Dominio → range |
|---|---|---|
| is_physically_composed_of | P46_is_composed_of | Physical_Thing → Physical_Thing |
| carries | P128_carries | Physical_Thing → Symbolic_Object |
| shows_visual_item | P65_shows_visual_item | Physical_Human_Made_Thing → Visual_Item |
| shows_features_of | P130_shows_features_of | Thing → Thing |
| is_composed_of | P106_is_composed_of | Symbolic_Object → Symbolic_Object |
| has_note | P3_has_note | Entity → letterale xsd:string |
| refers_to | P67_refers_to | Propositional_Object → Entity |
| has_type | P2_has_type | Entity → Type |

P46 è transitiva; `shows_visual_item ⊑ carries ⊑ shows_features_of`.
P46 (composizione fisica) e P106 (composizione simbolica/digitale) sono distinte.
`has_note` è una **data property**, allineata a P3 come tale.

Il popolamento implementa:

```text
Site --is_physically_composed_of--> componente Physical_Thing + Tangible_Heritage_Entity
Epigraph --carries--> Inscription
Inscription --has_note--> testo
Inscription --refers_to--> Person + Actor
```

Non tutti i componenti del sito sono assunti manufatti E24. Dedica e committenza
confluiscono entrambe in `refers_to`, senza distinzione di ruolo nel grafo.
Le proprietà per contenuti visuali delle incisioni e per classificazione tramite
Material esistono nello schema, ma non hanno campi JSON dedicati nel popolatore.
`inscriptionWorkReference` viene ignorato.

## 4. Tempo ed eventi di esistenza

| Termine/proprietà | Allineamento e vincoli |
|---|---|
| Beginning_of_Existence | E63, sottoclasse di Event |
| End_of_Existence | E64, sottoclasse di Event |
| was_brought_into_existence_by | P92i: Persistent_Item → Beginning_of_Existence |
| was_taken_out_of_existence_by | P93i: Persistent_Item → End_of_Existence |
| has_time-span | P4: Temporal_Entity (E2) → Time-Span (E52) |
| falls_within | P10: Spacetime_Volume (E92) → Spacetime_Volume; transitiva |

Le inverse dirette P92/P93 vanno dagli eventi alle entità. I domini generali
non sono ristretti ai soli beni tangibili: è il popolatore a selezionare `object`
e categorie tangibili per i metadati di esistenza.

```text
entità --was_brought_into_existence_by--> Beginning_of_Existence
inizio --has_time-span--> intervallo etichettato con timeSpan.start
inizio --falls_within--> Period da historicalPeriod
entità --was_taken_out_of_existence_by--> End_of_Existence
fine --has_time-span--> intervallo etichettato con timeSpan.end
```

Il periodo si collega solo all'inizio. Una stringa `timeSpan` descrive solo
l'inizio; non viene interpretata come coppia di date. Questi metadati non
generano automaticamente letterali XSD date. Le date degli eventi narrativi
`events.*.start/end` hanno invece un ramo separato con istanti OWL-Time e
`inXSDDate`, descritto nella [guida JSON](INPUT_JSON.md).

Nel creatore corrente `before` e `after` hanno dominio e range **Instant** e
sono equivalenti alle omonime proprietà OWL-Time. La definizione locale di
`TemporalEntity ≡ time:TemporalEntity` e la relativa gerarchia di Instant sono
commentate. Rimane attiva `Temporal_Entity ≡ CRM E2`, usata per P4: non va
confusa con quel supporto OWL-Time commentato.

## 5. Modulo HDT e CRMdig

| Classe locale | Equivalente |
|---|---|
| Heritage_Entity | HC1_Heritage_Entity |
| Heritage_Digital_Twin | HC2_Heritage_Digital_Twin |
| Tangible_Heritage_Entity | HC3_Tangible_Heritage_Entity |
| Intangible_Heritage_Entity | HC4_Intangible_Heritage_Entity |
| Digital_Representation | HC5_Digital_Representation |
| Digital_Audiovisual_Object | HC7_Digital_Audiovisual_Object |
| 3D_Model | HC8_3D_Model |
| Volatile_Digital_Object | HC14_Volatile_Digital_Object |
| Persistent_Digital_Object | HC15_Persistent_Digital_Object |
| Heritage_Proposition_Set | HC16_Heritage_Proposition_Set |
| Provenance_Statement | HC18_Provenance_Statement |
| Provenance_Assessment | HC19_Provenance_Assessment |
| Digital_Object / Data_Object / Digital_Area | CRMdig D1 / D9 / D35 |

3D_Model e Digital_Audiovisual_Object sono Digital_Representation, quindi
Data_Object e Digital_Object. Data_Object appartiene anche a Document.
Heritage_Digital_Twin è un Volatile_Digital_Object; Heritage_Proposition_Set è
Persistent_Digital_Object e Proposition_Set. Provenance_Statement ne è sottoclasse.

| Proprietà | Allineamento | Uso principale |
|---|---|---|
| has_digital_twin | HP1 | Heritage_Entity → Heritage_Digital_Twin |
| has_story | HP2 | Heritage_Entity → Narrative |
| has_intangible_heritage_entity | HP5 | Collegamento tangibile → intangibile nello schema |
| has_manifestation_event | HP6 | Intangible_Heritage_Entity → Event |
| is_visual_representation_of | HP9 | Media audiovisivo → Observable_Entity, inclusi eventi |
| is_3D_representation_output_of | HP21 | 3D_Model → Heritage_Entity |
| digitally_represents | HP22 | Digital_Representation → Observable_Entity |
| contains | HP33 | Heritage_Digital_Twin → Heritage_Proposition_Set |
| is_about_the_provenance_of | HP36 | Provenance_Statement → Thing |
| concluded_provenance | HP37 | Provenance_Assessment → Provenance_Statement |

HP9 e HP21 sono sottoproprietà di HP22, collegata a P138 e P67.
Il popolatore crea la catena HC1 → Narrative/HC2 → HC16 per la narrazione.
L'IRI HC16 identifica il named graph previsto, ma la sua asserzione nel file
non pubblica quel grafo: vedere [Fuseki](SOFTWARE.md#5-fuseki-connessione-e-grafo).

L'enum Java `Model_3D` restituisce il nome ontologico `3D_Model`.
Le aree sono collegate al modello tramite P106; non c'è una proprietà dedicata
che colleghi l'evento alla specifica Digital_Area annotata.

## 6. Geometrie, fonti e altri termini CRM

Geometry è equivalente a GeoSPARQL Geometry; `asWKT` rappresenta la geometria
tramite letterale WKT. Il popolatore usa inoltre CRMgeo, `hasGeometry`,
`hasDefaultGeometry`, coordinate CRS84 e conversioni WKT/GML.
`locatedIn` produce P53 verso un Place; non è la geometria dell'evento.

Le fonti bibliografiche usano Work, autori, credenze e frammenti Symbolic_Object,
con ContentAsText/chars per il testo. `hasTextFragment` e `hasReference` hanno
dominio e range Symbolic_Object. Non viene più usato Expression_Fragment.
Una fonte bibliografica non diventa automaticamente un Provenance_Statement HDT.

Altri allineamenti principali: P1 `is_identified_by`, P7 `took_place_at`, P9
`consists_of`, P12 `occurred_in_the_presence_of`, P14 `carried_out_by`, P48
`has_preferred_identifier`, P53 `has_former_or_current_location`, P74
`has_current_or_former_residence`, P94 `has_created`, P129 `is_about`.

## 7. Export, descrizioni e limiti

Con `export_reference_ontologies=false` si esportano solo gli assiomi espliciti
generati: equivalenze e termini esterni referenziati restano, import/metadati
della base e inferenze materializzate no. La validazione usa il modello completo.
Con `true` e `doReasoning=false` si salva il modello caricato e popolato;
con `true` e `doReasoning=true` si salva il modello prodotto dai generatori,
senza unione esplicita con la base. Vedere la [matrice di export](SOFTWARE.md#4-che-cosa-contiene-il-file-salvato).

La chiamata `NarratiaDescriptions.applyTo` è commentata nel creatore:
`src/narratia-descriptions.json` è presente, ma non sostituisce i commenti Java
nella pipeline corrente. Nessun HTML viene letto per derivare assiomi.

I sorgenti delle varianti `OWLOntologyCreatorNoSupport` e `VocabularyNoSupport`
non sono presenti. Lo schema descritto qui è quello dell'unico creatore usato
da `Triplify`. Le categorie musicali applicative della copia PlaceMUS non sono
riconosciute dal parser corrente. I tipi evento birth/death/joining/leaving
usano direttamente CRM; gli alias locali Production, Birth, Death, Joining,
Leaving ed Expression_Fragment non costituiscono il modello di popolamento attuale.

Il controllo di consistenza riguarda gli assiomi effettivamente caricati e
generati; non certifica la completezza del JSON convertito o la conformità
integrale OWL 2 DL. Le [suite presenti](../tests/README.md) hanno dipendenze
mancanti e non costituiscono una verifica eseguita per questa revisione.

Riferimenti esterni: [CIDOC CRM](https://www.cidoc-crm.org/),
[CRMdig](https://www.cidoc-crm.org/extensions/crmdig/),
[HDT 1.1](https://isl.ics.forth.gr/ontology/echoes/html/HDT_v1.1.html).
