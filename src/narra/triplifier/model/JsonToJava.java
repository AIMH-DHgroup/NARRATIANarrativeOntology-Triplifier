package narra.triplifier.model;

import java.io.FileReader;


import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.UUID;

import org.apache.commons.text.StringEscapeUtils;
import org.apache.commons.text.translate.NumericEntityEscaper;
import org.apache.log4j.Logger;
import org.codehaus.jettison.json.JSONObject;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

import narra.triplifier.resource.ActorWithRole;
import narra.triplifier.resource.Concept;
import narra.triplifier.resource.Other;
import narra.triplifier.resource.Entity;
import narra.triplifier.resource.WikidataReference;
import narra.triplifier.resource.DigitalObject;
import narra.triplifier.resource.Event;
import narra.triplifier.resource.Fragment;
import narra.triplifier.resource.Narrative;
import narra.triplifier.resource.NarrativeSource;
import narra.triplifier.resource.PhysicalObject;
import narra.triplifier.resource.Place;
import narra.triplifier.resource.Proposition;
import narra.triplifier.resource.Reference;
import narra.triplifier.resource.Vocabulary;
import narra.triplifier.resource.Work;
import narra.triplifier.util.Log4JClass;


public class JsonToJava {	
	/**
	 * Escape strings for XML
	 * @param string The string
	 * @return an escaped string
	 */
	protected static String escapeString(String string) {
		return NumericEntityEscaper.below(0x20).translate(StringEscapeUtils.escapeXml10(string));
	}
	
	/**
	 * Loads JSON from file and converts its contents to Java objects
	 * @param filepath The file path
	 * @return a narrative object
	 * @throws IOException 
	 */
	public static Narrative loadJSON(String filePath) throws IOException {
		
		Logger log = Log4JClass.getLogger();
		
		// Containers of Wikidata resources, events, fragments
		HashMap<String,Entity> wikiResources = new HashMap<>();
		ArrayList<Event> eventList = new ArrayList<Event>();
		ArrayList<Fragment> fragList = new ArrayList<Fragment>();
		        		
		// Load JSON object from path and parse it
		JsonParser parser = new JsonParser();
		JsonObject json;
		try (java.io.Reader reader = java.nio.file.Files.newBufferedReader(
				java.nio.file.Paths.get(filePath), java.nio.charset.StandardCharsets.UTF_8)) {
			json = parser.parse(reader).getAsJsonObject();
		}
		// Load events, entities, and relations from JSON object
		JsonObject narra = json.get("narra").getAsJsonObject();
		JsonObject resources = json.get("entities").getAsJsonObject();
		Set<Entry<String, JsonElement>> events = json.get("events").getAsJsonObject().entrySet();
		//Set<Entry<String, JsonElement>> relations = json.get("relations").getAsJsonObject().entrySet();
		
		Narrative narrative = new Narrative();
		String narrativeID = (narra.get("id").getAsString().startsWith("N")) ? narra.get("id").getAsString() : "N" + narra.get("id").getAsString();
		log.info("Narrative ID: " + narrativeID);
		
		narrative.setId(narrativeID);
		narrative.setName(narra.get("name").getAsString());
		narrative.setAuthor(narra.get("author").getAsString());
		narrative.setNarrativeSources(readNarrativeSources(narra.get("narrativeSources"), log));
		
		
		// For each event entry...
		for (Entry<String, JsonElement> eventEntry : events) {
			
			// Load JSON object (event) from event entry
			JsonObject event = (JsonObject) eventEntry.getValue();

			// Load object properties
			String id = escapeString(event.get("_id").getAsString());
			String start = escapeString(event.get("start").getAsString());
			String end = escapeString(event.get("end").getAsString());
			String title = escapeString(event.get("title").getAsString());
			String notes = "";
			String description = "";
			String latitude = "";
			String longitude="";
			String eventMedia="";
			String type="";
			String polygon=""; // NICO ADD 
			String id3DModel="";
			String annotation3DModel="";
			
			
			type = escapeString(optionalString(event, "type"));
			
			notes = escapeString(optionalString(event, "notes"));
			description = escapeString(optionalString(event, "description"));
			ArrayList<String> digitalObjects = new ArrayList<String>();
						
			ArrayList<DigitalObject> digitalObjectDetails = readDigitalObjects(event.get("objurl"), "");
			for (DigitalObject object : digitalObjectDetails) digitalObjects.add(object.getUrl());
			
			latitude = escapeString(optionalString(event, "latitud"));
			longitude = escapeString(optionalString(event, "longitud"));
			ArrayList<DigitalObject> mediaObjects = readDigitalObjects(event.get("eventMedia"), "image");
			mediaObjects.addAll(readDigitalObjects(event.get("eventVideo"), "video"));
			// Keep the legacy accessor for other populators, while preserving structured media here.
			ArrayList<String> mediaUrls = new ArrayList<String>();
			for (DigitalObject object : mediaObjects) mediaUrls.add(object.getUrl());
			eventMedia = String.join(",", mediaUrls);
	

			polygon = escapeString(optionalString(event, "polygon"));

			id3DModel = optionalString(event, "sketchfabid");
			annotation3DModel = optionalString(event, "annotationNumber3DModel");

						
			// Create event instance
			Event e = new Event();
			
			// Set event properties
			e.setUri("event/" + id);
			e.setEventType(type);
			e.setStartDate(start);
			e.setEndDate(end);
			e.setEventTitle(title);
			e.setEventNotes(notes);
			e.setDescription(description);
			e.setLatitude(latitude);
			e.setLongitude(longitude);
			e.setEventMedia(eventMedia);
			e.setPolygon(polygon); // NICO ADD 
			e.setAnnotation3DModel(annotation3DModel);
			e.setId3DModel(id3DModel);
			e.setModelEntityId(optionalString(event, "3DmodelEntityId"));
			e.setDigitalObjectDetails(digitalObjectDetails);
			e.setMediaObjects(mediaObjects);
			
			e.setDigitalObjects(digitalObjects);

			// Log event URI, type, dates, title
			log.debug(String.join("\n - ", "\nEVENT " + e.getUri(), e.getEventType(),
					e.getStartDate(), e.getEndDate(), e.getEventTitle()));
			
			// Log digital object and event notes if present
			//if (objurl != null && objurl.length() > 0) log.debug(" - " + e.getDigitalObject());
			if (notes.length() > 0) log.debug(" - " + e.getEventNotes());
			
			// Load causal and mereological relations attached to event
			if (event.getAsJsonObject("rels") != null) {
				JsonElement causedBy = event.getAsJsonObject("rels").get("causedBy");
				JsonElement partOf = event.getAsJsonObject("rels").get("partOf");
				
				if (causedBy != null)
					e.setCausedBy(new Gson().fromJson(causedBy, new TypeToken<ArrayList<String>>() {}.getType()));
				
				if (partOf != null)
					e.setPartOf(new Gson().fromJson(partOf, new TypeToken<ArrayList<String>>() {}.getType()));
			}

			// Load propositions attached to event
			JsonObject props = event.has("props") && event.get("props").isJsonObject()
					? event.getAsJsonObject("props") : new JsonObject();
			Set<Map.Entry<String,JsonElement>> keys = props.entrySet();
			ArrayList<Proposition> propositions = new ArrayList<Proposition>();
			
			// For each proposition...
			for (Entry<String, JsonElement> k: keys) {
				
				Proposition p = new Proposition();
				
				JsonObject value = (JsonObject) k.getValue();
				String propClass = Entity.normalizeType(optionalString(value, "class"));
				p.setResourceType(propClass);
				//System.out.println("TIPO: " + propClass);
				
				String resourceID = k.getKey();
				String resourceName = "";
				String resourceDesc = "";
				
				try {
					if (resources.get(k.getKey()) != null) {
						JsonObject resourceObj = (JsonObject) resources.get(k.getKey());
						resourceName = escapeString(resourceObj.get("enName").getAsString());
						if (resourceName.equals("")) {
							resourceName = escapeString(resourceObj.get("itName").getAsString());
						}
						if (resourceName.equals("")) {
							log.info("UNNAMED ENTITY (string): " + k);
						}
					}
					
				} catch (NullPointerException e1) {
					log.info("UNNAMED ENTITY (null): " + value);
				}
				
				try {
					if (resources.get(k.getKey()) != null) {
						JsonObject resourceObj = (JsonObject) resources.get(k.getKey());
						resourceDesc = escapeString(resourceObj.get("enDesc").getAsString());
						if (resourceDesc.equals("")) {
							log.debug("UNDESCRIBED ENTITY (string): " + k);
						}
					}
				} catch (NullPointerException e1) {
					log.debug("UNDESCRIBED ENTITY (null): " + value);
				}
				
				if (value.has("notes") && !value.get("notes").isJsonNull()) {
					String propNotes = escapeString(optionalString(value, "notes"));
					p.setNotes(propNotes);
				}
								
				if (Entity.isActorType(propClass) || wikiResources.get(resourceID) == null) {
					
					if (Entity.isActorType(propClass)) {
						ActorWithRole actorWithRole = new ActorWithRole(propClass);
						String role = optionalString(value, "role");
						if (role.isEmpty()) role = "participant";
						String finalID = resourceID + "/" + role.replace(" ", "_");
						actorWithRole.setID(finalID);
						actorWithRole.setRole(role);
						actorWithRole.setURI(Vocabulary.base + "resource/" + finalID);
						//actorWithRole.setURI("http://www.wikidata.org/entity/" + finalID);
						actorWithRole.setPersonURI(Vocabulary.base + "resource/" + resourceID);
						//actorWithRole.setPersonURI("http://www.wikidata.org/entity/" + resourceID);
						actorWithRole.setName(resourceName);
						
						actorWithRole.setDescription(resourceDesc);
						log.debug("\n" + finalID);
						log.debug(actorWithRole.getName());
						wikiResources.put(finalID, actorWithRole);
						log.debug(wikiResources.get(finalID).getURI());
						p.setResourceID(finalID);
					}
	
					else if (propClass.equals("place")) {
						Place place = new Place();
						place.setID(resourceID);
						place.setName(resourceName);
						place.setDescription(resourceDesc);
						place.setURI(Vocabulary.base + "resource/" + k.getKey());
						//place.setURI("http://www.wikidata.org/entity/" + k.getKey());
						wikiResources.put(resourceID, place);
						p.setResourceID(resourceID);
					}
					
					else if (propClass.equals("concept")) {
						Concept concept = new Concept();
						concept.setID(resourceID);
						concept.setName(resourceName);
						concept.setDescription(resourceDesc);
						concept.setURI(Vocabulary.base + "resource/" + k.getKey());
						//concept.setURI("http://www.wikidata.org/entity/" + k.getKey());
						wikiResources.put(resourceID, concept);
						p.setResourceID(resourceID);
					}
					
					else if (propClass.equals("object") || Entity.isTangibleHeritageType(propClass)) {
						PhysicalObject object = new PhysicalObject(propClass);
						object.setID(resourceID);
						object.setName(resourceName);
						object.setDescription(resourceDesc);
						object.setURI(Vocabulary.base + "resource/" + k.getKey()); 
						//object.setURI("http://www.wikidata.org/entity/" + k.getKey());
						wikiResources.put(resourceID, object);
						p.setResourceID(resourceID);
					}
					
					else if (propClass.equals("work")) {
						Work work = new Work();
						work.setID(resourceID);
						work.setTitle(resourceName);
						work.setName(resourceName);
						work.setDescription(resourceDesc);
						//if (resourceID.startsWith("Q"))
						//	work.setURI(Vocabulary.narr + "resource.html?" + k.getKey());
						//else
						work.setURI(Vocabulary.base + "resource/" + k.getKey());   
						//work.setURI("http://www.wikidata.org/entity/" + k.getKey());
						wikiResources.put(resourceID, work);
						p.setResourceID(resourceID);
					} 
					else {
						p.setResourceType("other");
						Other other = new Other();
						other.setID(resourceID);
						other.setName(resourceName);
						other.setDescription(resourceDesc);
						other.setURI(Vocabulary.base + "resource/" + k.getKey());
						//other.setURI("http://www.wikidata.org/entity/" + k.getKey());
						wikiResources.put(resourceID, other);
						p.setResourceID(resourceID);
						p.setResourceID(resourceID);
					}
				}
				
				else {
					p.setResourceID(resourceID);
				}
				
				Entity parsedEntity = wikiResources.get(p.getResourceID());
				if (parsedEntity != null && resources.has(resourceID) && resources.get(resourceID).isJsonObject()) {
					readEntityMetadata(resources.getAsJsonObject(resourceID), parsedEntity, resources, log);
				}
				log.debug(String.join("\n", "", " - " + resourceID, " - " + propClass));
				
				JsonArray primary = new JsonArray();
				JsonArray secondary = new JsonArray();
				
				if (value.has("primary")) {
					primary = value.get("primary").getAsJsonArray();
				}
				if (value.has("secondary")) {
					secondary = value.get("secondary").getAsJsonArray();
				}
				
				ArrayList<Reference> referenceList = new ArrayList<Reference>();
				referenceList.addAll(makeReferenceList(primary, wikiResources, "primary"));
				referenceList.addAll(makeReferenceList(secondary, wikiResources, "secondary"));
								
				p.setReferenceList(referenceList);
				propositions.add(p);	
				
				//System.out.println("aggiunto: " + p.getResourceID());
			}
			
			e.setPropositionList(propositions);
			eventList.add(e);
		}
		log.info("Narrative contains " + eventList.size() + " events");
		
		
		
		// if there is a principal country of a narrative
		
		if(narra.get("country") != null ) {
			 
			narrative.setCountry(narra.get("country").getAsJsonObject());
			JsonObject country= narrative.getCountry();
			
			String idWikiCountry= country.get("id").getAsString().substring(country.get("id").getAsString().lastIndexOf("/") + 1);
			System.out.println(idWikiCountry);
			
			Place place = new Place();
			place.setID(idWikiCountry);
			place.setName(country.get("name").getAsString());
			place.setDescription(country.get("description").getAsString());
			place.setURI(Vocabulary.base + "resource/"+idWikiCountry );
			wikiResources.put(idWikiCountry, place);
			

		}

		//NICO ADD START

		if(narra.get("place") != null ) {
			narrative.setPlace(narra.get("place").getAsString());
		
		}
		//NICO ADD END
		

		//System.out.println(wikiResources);
		
		narrative.setEntities(wikiResources);
		narrative.setEvents(eventList);
		narrative.setFragments(fragList);
		
		
		
		return narrative;
	}

	private static void readEntityMetadata(JsonObject source, Entity entity, JsonObject catalogue, Logger log) {
		// Replace lists when an entity is reused by multiple propositions; do not accumulate duplicates.
		entity.setWikidataTypeIds(readWikidataTypeIds(source.get("type"), log, entity.getURI()));
		entity.setPartsOfSite(readWikidataReferences(source.get("partsOfSite"), true, catalogue, log, "partsOfSite"));
		entity.setInscriptionTexts(readInscriptionTexts(source.get("inscriptionText"), log));
		entity.setInscriptionDedicatedTo(readWikidataReferences(source.get("inscriptionDedicatedTo"), false,
				catalogue, log, "inscriptionDedicatedTo"));
		entity.setInscriptionClients(readWikidataReferences(source.get("inscriptionClient"), true, catalogue, log, "inscriptionClient"));
		// inscriptionWorkReference is intentionally not read or triplified.
		String locatedIn = optionalString(source, "locatedIn");
		if (!locatedIn.isEmpty()) {
			if (locatedIn.matches("Q[0-9]+")) entity.setLocatedIn(locatedIn);
			else log.warn("Invalid locatedIn QID for " + entity.getURI() + ": " + locatedIn);
		}
		JsonElement period = source.get("historicalPeriod");
		if (period != null && !period.isJsonNull()) {
			if (period.isJsonObject()) {
				String qid = optionalString(period.getAsJsonObject(), "qid");
				if (qid.matches("Q[0-9]+")) {
					entity.setHistoricalPeriodQid(qid);
					entity.setHistoricalPeriodLabel(optionalString(period.getAsJsonObject(), "label"));
				} else log.warn("Invalid historicalPeriod.qid for " + entity.getURI() + ": " + qid);
			} else log.warn("historicalPeriod must be an object for " + entity.getURI());
		}
		JsonElement span = source.get("timeSpan");
		entity.setExistenceStart(null);
		entity.setExistenceEnd(null);
		if (span == null || span.isJsonNull()) return;
		if (span.isJsonPrimitive() && span.getAsJsonPrimitive().isString()) {
			// A standalone string describes only the beginning; do not guess a range from slashes.
			entity.setExistenceStart(span.getAsString());
		} else if (span.isJsonObject()) {
			entity.setExistenceStart(timeSpanEndpoint(span.getAsJsonObject(), "start"));
			entity.setExistenceEnd(timeSpanEndpoint(span.getAsJsonObject(), "end"));
		} else log.warn("timeSpan must be a string or object for " + entity.getURI());
	}

	private static ArrayList<String> readWikidataTypeIds(JsonElement value, Logger log, String entityURI) {
		ArrayList<String> result = new ArrayList<String>();
		if (value == null || value.isJsonNull()) return result;
		if (!value.isJsonArray()) {
			log.warn("Ignoring entity type IDs: expected an array for " + entityURI);
			return result;
		}
		for (JsonElement entry : value.getAsJsonArray()) {
			if (entry != null && entry.isJsonPrimitive() && entry.getAsJsonPrimitive().isString()
					&& !entry.getAsString().trim().isEmpty()) {
				result.add(entry.getAsString());
			} else {
				log.warn("Ignoring invalid entity type ID for " + entityURI);
			}
		}
		return result;
	}

	private static ArrayList<String> readInscriptionTexts(JsonElement value, Logger log) {
		ArrayList<String> result = new ArrayList<String>();
		if (value == null || value.isJsonNull()) return result;
		JsonArray entries = new JsonArray();
		if (value.isJsonArray()) entries = value.getAsJsonArray();
		else entries.add(value);
		for (JsonElement entry : entries) {
			if (entry == null || entry.isJsonNull()) continue;
			if (entry.isJsonPrimitive() && entry.getAsJsonPrimitive().isString()) {
				String text = entry.getAsString();
				// OWLAPI handles XML serialization; preserve the original inscription text verbatim.
				if (!text.trim().isEmpty()) result.add(text);
			} else log.warn("Ignoring non-string inscriptionText value");
		}
		return result;
	}

	/** Object arrays for parts/client; a QID string or QID array for dedicatedTo. */
	private static ArrayList<WikidataReference> readWikidataReferences(JsonElement value, boolean objectEntries,
			JsonObject catalogue, Logger log, String field) {
		ArrayList<WikidataReference> result = new ArrayList<WikidataReference>();
		if (value == null || value.isJsonNull()) return result;
		JsonArray entries = new JsonArray();
		if (value.isJsonArray()) entries = value.getAsJsonArray();
		else if (!objectEntries) entries.add(value);
		else {
			log.warn("Ignoring " + field + ": expected an array of objects");
			return result;
		}
		for (JsonElement entry : entries) {
			if (entry == null || entry.isJsonNull()) continue;
			String qid, label = "", url = "", englishDescription = "";
			if (objectEntries && entry.isJsonObject()) {
				JsonObject object = entry.getAsJsonObject();
				qid = optionalString(object, "qid");
				label = optionalString(object, "label");
				url = optionalString(object, "url");
				JsonElement description = object.get("enDesc");
				if (description != null && description.isJsonPrimitive() && description.getAsJsonPrimitive().isString()) {
					englishDescription = description.getAsString();
				}
			} else if (!objectEntries && entry.isJsonPrimitive() && entry.getAsJsonPrimitive().isString()) {
				qid = entry.getAsString().trim();
			} else {
				log.warn("Ignoring invalid entry in " + field);
				continue;
			}
			if (qid.isEmpty()) continue;
			if (!qid.matches("Q[0-9]+")) {
				log.warn("Ignoring invalid QID in " + field + ": " + qid);
				continue;
			}
			if (label.isEmpty() && catalogue.has(qid) && catalogue.get(qid).isJsonObject()) {
				JsonObject resource = catalogue.getAsJsonObject(qid);
				label = optionalString(resource, "enName");
				if (label.isEmpty()) label = optionalString(resource, "itName");
			}
			result.add(new WikidataReference(qid, label, url, englishDescription));
		}
		return result;
	}

	private static String timeSpanEndpoint(JsonObject span, String key) {
		JsonElement value = span.get(key);
		if (value == null || !value.isJsonPrimitive()) return null;
		String text = value.getAsString();
		return text.trim().isEmpty() ? null : text;
	}

	private static String optionalString(JsonObject object, String key) {
		JsonElement value = object.get(key);
		return value != null && value.isJsonPrimitive() ? value.getAsString().trim() : "";
	}

	private static ArrayList<NarrativeSource> readNarrativeSources(JsonElement value, Logger log) {
		ArrayList<NarrativeSource> sources = new ArrayList<NarrativeSource>();
		if (value == null || value.isJsonNull()) return sources;
		if (!value.isJsonArray()) {
			log.warn("Ignoring narrativeSources: expected an array");
			return sources;
		}
		for (JsonElement entry : value.getAsJsonArray()) {
			if (entry == null || !entry.isJsonObject()) {
				log.warn("Ignoring invalid narrativeSources entry: expected an object");
				continue;
			}
			JsonObject source = entry.getAsJsonObject();
			String path = optionalString(source, "path");
			if (path.isEmpty()) {
				log.warn("Ignoring narrativeSources entry without a path");
				continue;
			}
			sources.add(new NarrativeSource(path, optionalString(source, "citation")));
		}
		return sources;
	}

	/** Accept legacy URLs and objects with url/title/type/mediaType, including mixed arrays. */
	private static ArrayList<DigitalObject> readDigitalObjects(JsonElement value, String defaultMediaType) {
		ArrayList<DigitalObject> result = new ArrayList<DigitalObject>();
		if (value == null || value.isJsonNull()) return result;
		if (value.isJsonArray()) {
			for (JsonElement entry : value.getAsJsonArray()) result.addAll(readDigitalObjects(entry, defaultMediaType));
		} else if (value.isJsonObject()) {
			JsonObject object = value.getAsJsonObject();
			String url = optionalString(object, "url");
			String mediaType = optionalString(object, "mediaType");
			if (mediaType.isEmpty()) mediaType = defaultMediaType;
			if (!url.isEmpty()) result.add(new DigitalObject(url, optionalString(object, "title"),
					optionalString(object, "type"), mediaType));
		} else if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
			String url = value.getAsString().trim();
			if (!url.isEmpty()) result.add(new DigitalObject(url, "", "", defaultMediaType));
		}
		return result;
	}
	
	private static ArrayList<Reference> makeReferenceList(JsonArray sources, HashMap<String, Entity> wikiResources, String sourceType) {
				
		ArrayList<Reference> referenceList = new ArrayList<Reference>();
		
		for (int l=0; l < sources.size(); l++) {
			
			JsonObject m = (JsonObject) sources.get(l);
									
		    if (m.get("author") != null || m.get("title") != null) {
		    String authorID = "A" + UUID.randomUUID();
		    	String sourceID = "S" + UUID.randomUUID();
		    //String authorID = "A" + l;
		    	//String sourceID = "S" + l;
		    	String authorName = escapeString(m.get("author").getAsString());
		    	String sourceTitle = escapeString(m.get("title").getAsString());
		    	String textFragment = "";
		    	String referenceFragment = "";
		    	
		    	if (!authorName.equals("") || !sourceTitle.equals("")) {
					
					try {
						textFragment = escapeString(m.get("text").getAsString());
					} catch (NullPointerException exc) {}
					try {
						referenceFragment = escapeString(m.get("reference").getAsString());
					} catch (NullPointerException exc) {}
				
					ActorWithRole author = new ActorWithRole("person");
					Work primarySource = new Work();
				
					if (wikiResources.get(authorID) == null) {
						author.setURI(Vocabulary.base + "resource/" + authorID);
						author.setName(authorName);
						wikiResources.put(authorID, author);
					}
					else author = (ActorWithRole) wikiResources.get(authorID);
					
					if (wikiResources.get(sourceID) == null) {
						primarySource.setURI(Vocabulary.base + "resource/" + sourceID);
						primarySource.setAuthor(author);
						primarySource.setTitle(sourceTitle);
						primarySource.setSourceType(sourceType);
						wikiResources.put(sourceID, primarySource);
					}
					primarySource = (Work) wikiResources.get(sourceID);

					if (primarySource.getAuthor() == null) {
						primarySource.setAuthor(author);
						wikiResources.put(sourceID, primarySource);
					}

					Reference ref = new Reference();
					ref.setSource(primarySource);
					ref.setReferenceFragment(referenceFragment);
					ref.setTextFragment(textFragment);
					referenceList.add(ref);
		    	}
		    }	
		}
		
		return referenceList;
	}
}
