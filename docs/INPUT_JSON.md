# Input JSON per Narratia

[Indice](../README.md) · [Software](SOFTWARE.md) · [Ontologia](ONTOLOGIA.md)

Esempi presenti: [iscrizioni_segobriga.json](../json/iscrizioni_segobriga.json),
[teatro_segobriga.json](../json/teatro_segobriga.json) e
[Narratia.json](../json/Narratia.json). La specifica seguente deriva da
[`JsonToJava`](../src/narra/triplifier/model/JsonToJava.java) e
[`OWLOntologyPopulator`](../src/narra/triplifier/model/OWLOntologyPopulator.java).
Le chiavi JSON sono sensibili alle maiuscole; le categorie sono normalizzate
dal parser. L'input è letto in UTF-8. Non è implementata una validazione JSON Schema completa.

Nei diagrammi i nomi locali rappresentano i termini costruiti da `Vocabulary.narra`.
La costante corrente è `"https://w3id.org/narratia/ontology/narrative#"`, senza
spazi iniziali: vedere il [namespace effettivo](SOFTWARE.md#namespace-narratia-effettivo).
Gli IRI degli individui restano sotto `https://dlnarratives.eu/`.

## 1. Struttura

```json
{
  "narra": {"id": "99002", "name": "Narrazione Narratia", "author": "demo"},
  "events": {
    "ev1": {
      "_id": "ev1", "title": "Un bene archeologico",
      "start": "", "end": "", "type": "no type",
      "props": {"epigraph-demo": {"class": "epigraph"}}
    }
  },
  "entities": {
    "epigraph-demo": {
      "enName": "Demonstration epigraph", "itName": "Epigrafe dimostrativa",
      "enDesc": "A physical epigraphic carrier",
      "inscriptionText": "Testo di esempio"
    }
  }
}
```

`narra`, `events` ed `entities` sono oggetti, non array. Fornire sempre
`narra.id/name/author` e `_id/title/start/end` per gli eventi; usare stringhe
vuote per date sconosciute. L'ID della narrazione riceve il prefisso `N` se assente.
Per date complete usare `YYYY-MM-DD`; se start è valorizzato fornire anche end.

Campi opzionali degli eventi: `description`, `notes`, `props` (oggetto),
`latitud`/`longitud` (coppia di stringhe numeriche), `polygon` (WKT),
`rels` con array `causedBy`/`partOf`, media e campi 3D.

Le etichette delle entità provengono dal catalogo: `enName`, oppure `itName` se
enName è vuoto; la descrizione usa `enDesc`. Fornire tali campi come stringhe
anche quando vuoti. La chiave del catalogo deve coincidere con la chiave in props.
`entities.*.type` di Wikidata non sostituisce `props.*.class`.

### Eventi, date e relazioni

L'IRI di un evento è `https://dlnarratives.eu/narrative/{Nid}/event/{_id}`:
il parser usa `_id`, non la chiave esterna dell'oggetto `events`.

| Campo | Effetto principale |
|---|---|
| `title` | Appellation collegata con `is_identified_by`, testo tramite `has_note` |
| `description` | `hasDescription` sull'evento |
| `notes` | `has_note` sull'evento |
| `type` | Classe dell'evento, dichiarata sottoclasse di Event |
| `rels.causedBy` | Array di ID: evento corrente → `causallyDependsOn` → causa |
| `rels.partOf` | Array di ID: evento contenitore → `consists_of` → evento corrente |
| `latitud`, `longitud` | Coordinate per la localizzazione geometrica |
| `polygon` | Geometria WKT, con rappresentazioni spaziali CRMgeo/GeoSPARQL |

Per `type`, `creation` usa Creation locale; `birth`, `death`, `joining`,
`leaving` usano le classi CRM corrispondenti. Sono mappati a Wikidata baptism,
battle, crowning, divorce, education, election, exile, expedition, lawmaking,
lecture, legation, marriage, meeting, residence, sentence, travel, war, history
e nature. Gli altri valori, incluso `no type`, usano
`https://dlnarratives.eu/event-type/{valore_con_spazi_sostituiti_da_underscore}`.
Il tipo evento non usa la normalizzazione delle categorie delle entità.

Con `start` non vuoto vengono creati Time-Span e istanti iniziale/finale con
`inXSDDate` (`xsd:date`). Gli anni brevi vengono adattati dal ramo legacy e
gli anni senza mese/giorno completati con inizio/fine anno; per input prevedibili
usare date complete valide e fornire entrambi gli estremi. Con solo `end`
non viene creato l'intervallo. Queste date sono distinte da `entities.*.timeSpan`.

Gli ID nei riferimenti causali/mereologici non sono risolti tramite un controllo
preventivo dell'esistenza dell'evento: mantenere coerenti `_id` e riferimenti.
Il campo `position` non viene letto per ordinare gli eventi.

### Proposizioni e attori

Ogni voce `props.{idEntità}` produce una proposizione che descrive soggetto
(evento), predicato e oggetto, oltre alle relazioni dirette previste dal popolatore.
Il valore di `propPredicate` è `hadParticipant` per persone/organizzazioni,
`took_place_at` per luoghi e `occurred_in_the_presence_of` per le altre categorie.
Questa reificazione non asserisce da sola la stessa relazione diretta evento–oggetto;
il popolatore aggiunge anche i collegamenti generici `hasEntity`/`isEntityOf`.
Per gli attori l'IRI intermedio è `.../resource/{id}/{ruolo_con_underscore}`,
collegato all'attore `.../resource/{id}` tramite `hasSubject` e al Role tramite
`hasRole`. `props.*.notes` aggiunge note alla proposizione.

Nel blocco `narra` sono letti anche `country` (oggetto con `id`, `name`,
`description`) e `place` (stringa geometrica WKT), usati dai rami geografici
`isAboutCountry`/`isAboutLAU`. Sono metadati distinti da `locatedIn` delle entità.

## 2. Categorie Narratia

| Valore di `props.*.class` | Classe locale popolata |
|---|---|
| `building` | Building |
| `church` | Church, anche Building |
| `castle` | Castle, anche Building |
| `monastery` | Monastery, anche Building |
| `epigraph` | Epigraph: supporto fisico |
| `rock engraving` / `RockEngraving` | RockEngraving: bene fisico |
| `archaeological site` / `site` | Site, equivalente a CRM E27 |

Queste risorse ricevono anche Tangible_Heritage_Entity, Heritage_Entity e
Physical_Thing. Un sito non viene forzato a essere un Physical_Object E19.
`Monastry` è accettato come alias di `monastery`; `buildings` come alias di `building`.
Per RockEngraving sono accettati spazi, trattini e underscore.
La stessa normalizzazione vale per `archaeological site`, `ArchaeologicalSite`
e `archaeological_site`, tutti ricondotti internamente a `site`.

Restano le categorie generali `person`, `organization` (anche `organisation`),
`place`, `object`, `concept`, `work`, `other`. Gli attori usano `role`, con valore
predefinito `participant`, e sono distinti dalle risorse ActorWithRole.

Le categorie PlaceMUS eliminate non vengono più riconosciute come attori o beni
tangibili. Non sono convertite automaticamente in persone o edifici: gli input
storici vanno adattati. Il fallback generico per categorie non riconosciute è
quello legacy Other/Propositional_Object. I campi MusicalGenre e
MusicalEnvironment dentro narra sono ignorati.

## 3. Parti dei siti e iscrizioni

Questi metadati opzionali si trovano nel catalogo **`entities.{QID}`**, non nella
proposizione. I campi assenti, nulli, vuoti o senza elementi validi non generano
relazioni aggiuntive. I riferimenti QID possono riguardare entità non presenti
né nel catalogo né nelle proposizioni.

| Chiave | Formato | Categoria sorgente | Risultato |
|---|---|---|---|
| `partsOfSite` | Array di oggetti `{qid,label,url}` | archaeological site / site | P46 verso componenti Physical_Thing e Tangible_Heritage_Entity |
| `inscriptionText` | Stringa o array di stringhe | epigraph | P128 verso Inscription e P3 per ogni testo |
| `inscriptionDedicatedTo` | QID stringa o array di QID | epigraph | Inscription → P67 → Person |
| `inscriptionClient` | Array di oggetti `{qid,label,url}` | epigraph | Inscription → P67 → Person |
| `inscriptionWorkReference` | Array di oggetti | — | **Ignorato: nessuna tripla generata da questo campo** |

### Componenti dei siti

```json
{
  "partsOfSite": [
    {
      "qid": "Q1529452",
      "label": "Delos Synagogue",
      "url": "https://www.wikidata.org/wiki/Q1529452"
    }
  ]
}
```

Per il sito Q131911880:

```text
https://dlnarratives.eu/resource/Q131911880
    --is_physically_composed_of--> https://dlnarratives.eu/resource/Q1529452
```

Ogni componente riceve esplicitamente `Physical_Thing` e `Tangible_Heritage_Entity`
nel namespace Narratia definito dalla costante descritta sopra.
Non viene forzato E24
Physical_Human_Made_Thing: l'elenco può contenere sia manufatti sia componenti
naturali. Se la stessa risorsa compare altrove con ulteriori tipi, viene
riutilizzato il medesimo IRI locale, mantenendo anche quelle classificazioni.

Negli oggetti partsOfSite possono essere presenti anche `enDesc` e `itDesc`:
solo **enDesc**, se stringa non vuota, viene riportato come `rdfs:comment`,
conservandone il testo. `itDesc` non viene utilizzato come fallback. Se enDesc
è assente, nullo o vuoto, questa regola non aggiunge commenti. `rdfs:label`
continua a usare `label`, non enName. Il ramo partsOfSite **non emette seeAlso**,
anche se il campo url è presente.

### Iscrizione: contenuto distinto dal supporto fisico

```json
{
  "inscriptionText": ["Prima trascrizione", "Seconda trascrizione"],
  "inscriptionDedicatedTo": ["Q39957"],
  "inscriptionClient": [
    {"qid": "Q39957", "label": "Tolomeo V", "url": "https://www.wikidata.org/wiki/Q39957"}
  ]
}
```

Per una epigrafe Q48584 viene creato un solo individuo stabile del contenuto:

```text
https://dlnarratives.eu/resource/Q48584                 [Epigraph]
    --carries--> https://dlnarratives.eu/resource/Q48584/inscription [Inscription]
                       ├── has_note --> "Prima trascrizione"
                       ├── has_note --> "Seconda trascrizione"
                       └── refers_to --> https://dlnarratives.eu/resource/Q39957 [Person]
```

- È sufficiente almeno un testo, destinatario o committente valido: il testo
  non è obbligatorio per creare Inscription.
- Più testi sono letterali dello stesso individuo, non iscrizioni distinte.
  Il formato non attribuisce lingua o ruolo alle diverse trascrizioni.
- Il testo non viene pre-escapato né ripulito dagli spazi: si conserva il
  contenuto originale, incluse virgolette, Unicode e markup. Una stringa
  composta soltanto da spazi viene invece ignorata.
- Destinatari e committenti ricevono **Person e Actor**. Si usa il loro IRI
  reale locale, non una risorsa ActorWithRole.
- Dedica e committenza sono entrambe rappresentate da `refers_to`: il grafo
  non conserva la distinzione del ruolo fra i due campi. Se la persona è la
  stessa, il collegamento viene riutilizzato.
- Un'epigrafe con il solo inscriptionWorkReference non genera Inscription né
  crea una risorsa per l'opera referenziata.

### Identità, etichette e validazione dei riferimenti

Per parti, destinatari e committenti si usano IRI
`https://dlnarratives.eu/resource/{QID}`, coerenti con le normali entità del
catalogo. Il `qid` deve essere `Q` seguito da cifre. I valori non validi sono
ignorati; i casi non vuoti malformati vengono segnalati nel log.

`label` fornisce l'etichetta. Se manca, si cerca `enName`, poi `itName` nel
catalogo se la risorsa vi compare. Un riferimento con solo QID è comunque
utilizzabile e può rimanere senza etichetta. Non si interrogano servizi esterni.

Viene aggiunto `owl:sameAs` verso `http://www.wikidata.org/entity/{QID}`, come
per le entità già presenti. Per i committenti l'eventuale `url` HTTP/HTTPS viene
conservato come annotazione `rdfs:seeAlso`, non come equivalenza con la pagina web.
Per le parti dei siti seeAlso è invece disabilitato. La ripetizione
dei dati o delle entità in più eventi non duplica le stesse triple.

### Esempio reale e verifiche previste

[`json/Narratia.json`](../json/Narratia.json) contiene parti del sito di Delo,
un cliente per la Stele di Rosetta e un'opera di riferimento per il Monumentum
Ancyranum. Le regole di popolamento associano le parti tramite P46 e il cliente
dell'iscrizione tramite P67 verso una Person. L'opera di riferimento viene
ignorata. Il file non contiene inscriptionText né inscriptionDedicatedTo:
le suite contengono test sintetici per questi formati, ma non sono state eseguite
in questa revisione e richiedono le dipendenze descritte in [Verifiche](../tests/README.md).

### Campi ancora da definire

Restano disponibili soltanto nello schema i collegamenti dedicati
`RockEngraving --shows_visual_item--> Visual_Item` e
`Tangible_Heritage_Entity --has_type--> Material`. Non è ancora stato definito
il relativo formato JSON.

## 4. Inizio/fine esistenza e localizzazione

### historicalPeriod e timeSpan

Nel catalogo dell'entità:

```json
{
  "historicalPeriod": {"qid": "Q11768", "label": "Ancient Egypt"},
  "timeSpan": {"start": "1400", "end": null}
}
```

Il popolamento degli eventi di esistenza si applica a `object` e alle categorie tangibili Narratia sopra
elencate, solo se citate dalle proposizioni. Identità classificate anche con
categorie incompatibili, come work/concept, vengono escluse da questo popolamento.
Il filtro non corregge eventuali classificazioni contraddittorie preesistenti.

- historicalPeriod richiede un `qid` valido (`Q` + cifre); il valore viene usato
  in `https://www.wikidata.org/wiki/{qid}` con tipo Period e label opzionale.
- historicalPeriod si collega **solo a Beginning_of_Existence**, mai automaticamente alla fine.
- timeSpan stringa: il valore non vuoto descrive **solo l'inizio** ed è conservato
  integralmente. Non si tenta di separarlo in due date: `"1400/1500"` rimane
  un'unica descrizione di inizio. Per distinguere le date usare l'oggetto JSON.
- timeSpan oggetto: `start` ed `end` vengono conservati separatamente. Un estremo
  nullo, assente o vuoto non genera il corrispondente Time-Span.
- Se entrambi gli estremi sono nulli, assenti o vuoti (anche per `{}`), non
  si genera alcun Time-Span: niente `/null/null`, `/start/null` o `/null/end`.
- Campo timeSpan nullo/assente: nessun intervallo. startSource/endSource non
  contano come estremi temporali e non attivano la creazione di un intervallo.
- historicalPeriods al plurale non è letto da questa regola.

IRI e relazioni:

```text
entità --was_brought_into_existence_by--> https://dlnarratives.eu/Beginning_of_Existence/{ID_ENTITÀ}
inizio --falls_within--> https://www.wikidata.org/wiki/{QID_PERIODO}
inizio --has_time-span--> https://dlnarratives.eu/Time-span/{ID_ENTITÀ}/{START}

entità --was_taken_out_of_existence_by--> https://dlnarratives.eu/End_of_Existence/{ID_ENTITÀ}
fine --has_time-span--> https://dlnarratives.eu/Time-span/{ID_ENTITÀ}/{END}
```

Esempio: `{"start":"1400","end":"1500"}` produce due eventi e i Time-Span
`.../{ID}/1400` e `.../{ID}/1500`. Ogni IRI contiene il solo valore del suo
estremo. Se i valori coincidono, i due eventi possono condividere un Time-Span.
Le stringhe ISO complete sono conservate, inclusa l'eventuale parte oraria;
non vengono dedotte date XSD da testo libero.

| Dati disponibili | Individui aggiuntivi |
|---|---|
| solo start | Beginning e Time-Span di inizio |
| solo end, senza periodo | End e Time-Span di fine |
| start ed end | Beginning ed End con i rispettivi Time-Span |
| solo periodo valido | Beginning e Period, nessun Time-Span |
| periodo ed end, senza start | Beginning con Period; End con Time-Span di fine |
| nessuna data e nessun periodo valido | Nessun evento di esistenza |

Le etichette conservano il testo dei singoli valori; negli IRI si codificano i
caratteri necessari. `end` deve indicare la fine dell'esistenza dell'entità,
non semplicemente la fine di un suo utilizzo, restauro o intervallo documentato.
Non vengono più emessi gli individui sotto `/Production/` né `was_produced_by`.

### locatedIn

```json
"locatedIn": "Q42942"
```

Genera `entità --has_former_or_current_location-->
https://wikidata.org/entity/Q42942`. Il target è classificato come Place;
la forma dell'IRI è HTTPS senza www, diversa da quella dei periodi storici.
Campo assente, nullo o vuoto: nessuna relazione. Un QID testuale non valido è
ignorato con un messaggio nel log. La regola è indipendente dagli eventi di esistenza e
non è limitata a Building; resta applicabile il dominio Physical_Thing di P53.

## 5. Modelli 3D e Digital_Area

Dentro l'evento:

```json
{
  "sketchfabid": "demo-rock",
  "annotationNumber3DModel": "1",
  "3DmodelEntityId": "rock-demo",
  "props": {"rock-demo": {"class": "rock engraving"}}
}
```

Il modello completo è `nnont:3D_Model` (costruito come `Vocabulary.narra + "3D_Model"`),
la regione è Digital_Area nello stesso namespace. Il target deve essere
una proposizione tangibile dello stesso evento (oppure object). Senza target
valido viene usato `.../event/{id}/tangible_heritage_entity/null`.

```text
https://dlnarratives.eu/resource/rock-demo/model_3d/demo-rock
    --is_3D_representation_output_of--> https://dlnarratives.eu/resource/rock-demo
    --is_composed_of--> .../model_3d/demo-rock/digital_area/1
```

Senza annotazione non viene creata un'area; `0` è un identificatore valido.
Il modello viene deduplicato nello stesso contesto entità/Sketchfab ID. In caso
di fallback il modello è sotto `.../narrative/{Nid}/model_3d/{sketchfabid}`.
Non si genera il precedente collegamento diretto modello → evento.

## 6. Media, fonti e metadati generali

`eventMedia`, `eventVideo`, `objurl` accettano URL, oggetti o array misti:

```json
{
  "url": "https://example.org/interview.wav",
  "title": "Intervista sul sito",
  "type": "interview",
  "mediaType": "audio/wav"
}
```

Le risorse dei primi due campi sono HC7 e usano HP9 verso l'evento. In objurl,
mediaType audiovisivo o le tipologie interview, historical recordings, modern
performances, reconstructions determinano HC7; gli altri link seguono la
convenzione HC15 e P67. type, quando presente, aggiunge P2 verso un individuo
Type. Immagini e video coesistono; URL con virgole restano integri nel formato
strutturato. Gli URL non vengono scaricati.

Le proposizioni possono avere `primary` e `secondary`, array di fonti con
`author`, `title`, `text`, `reference`. Fornire author/title come stringhe;
per fonti assenti usare `[]`. Il ramo bibliografico usa identificatori UUID e
il modello di credenze/frammenti preesistente. Una fonte generica non è
automaticamente un Provenance_Statement HDT.

I frammenti testuali e di riferimento vengono classificati come Symbolic_Object
(e ContentAsText per il contenuto), non come Expression_Fragment. Le proprietà
hasTextFragment e hasReference hanno entrambe dominio/range Symbolic_Object.

Nel catalogo, un ID `Q` seguito da cifre genera sameAs verso Wikidata; per
esempi locali usare ID non-Q stabili, senza spazi o slash. Il parser costruisce
le entità a partire dalle proposizioni e aggiunge risorse per fonti e paese;
parti e persone delle iscrizioni possono essere risolte anche dal catalogo senza
una proposizione dedicata. Le restanti voci del catalogo non sono esportate in blocco.
Diversi campi dell'editor (`coverImg`, layout, immagini e biografie delle entità,
ecc.) non hanno una mappatura automatica.

## 7. Identità della narrazione e del grafo

Per `id: "99002"`, `author: "demo"`:

```text
Narrative: https://dlnarratives.eu/narrative/N99002
HC1:       https://dlnarratives.eu/narrative/N99002/heritage_entity
HC2:       https://dlnarratives.eu/narrative/N99002/heritage_digital_twin
HC16:      https://tool.dlnarratives.eu/demo_N99002
```

HC1 ha la storia Narrative e il twin HC2; HC2 contiene HC16. L'IRI HC16 è quello
del named graph previsto, distinto dalla narrazione e non automaticamente
pubblicato. Il campo position non ordina ancora gli eventi: disporre le voci
JSON nell'ordine desiderato per isPresentedBefore.

## 8. Limiti di conversione e riproducibilità

- Molti testi legacy (titoli, nomi, descrizioni, fonti) ricevono escape XML nel
  parser prima della serializzazione OWLAPI. Non presumere un round-trip testuale
  identico per quei campi. I testi delle iscrizioni hanno una gestione distinta,
  che conserva il contenuto originale.
- Le fonti bibliografiche ricevono UUID: due esecuzioni sullo stesso input
  possono quindi produrre IRI e grafi diversi in quel ramo.
- La stessa identità può comparire con categorie diverse; il filtro degli
  eventi di esistenza evita alcune combinazioni incompatibili ma non corregge
  in generale i conflitti di classificazione del JSON.
- I campi obbligatori sono dereferenziati direttamente e valori malformati
  possono causare eccezioni. Il popolatore intercetta errori interni e può
  lasciare dati parziali: un controllo di consistenza positivo non prova che
  tutti gli eventi e le proposizioni siano stati convertiti.
- Gli esempi di triple descrivono le asserzioni del popolatore. La loro presenza
  nel file finale dipende anche dalla [modalità di export](SOFTWARE.md#4-che-cosa-contiene-il-file-salvato).
