package narra.triplifier.resource;

import org.apache.jena.sparql.function.library.e;
import org.apache.jena.sparql.util.Symbol;

/**
 * a class to represent the used vocabulary
 */
public class Vocabulary {
	
	// Prefixes
	public static final String foaf = "http://xmlns.com/foaf/0.1/";
	//public static final String efrbroo = "http://erlangen-crm.org/efrbroo/";  
		public static final String efrbroo = "http://iflastandards.info/ns/lrm/lrmoo/";
	public static final String cnt = "http://www.w3.org/2011/content#";
	public static final String legacyCrm = CrmNamespace.ERLANGEN; // Source IRI recognized by the migration.
	public static final String ecrm = CrmNamespace.getNamespace(); // Selected once from crm_namespace.
	//public static final String crminf = "https://dlnarratives.eu/crminf/";
	public static final String crminf = "http://www.cidoc-crm.org/extensions/crminf/";
	// public static final String crmgeo = "https://dlnarratives.eu/crmgeo/"; //OLD
	public static final String crmgeo = "http://www.ics.forth.gr/isl/CRMgeo/";
	//public static final String crmsci = "http://www.ics.forth.gr/isl/CRMsci/";
	public static final String crmsci = "http://www.cidoc-crm.org/extensions/crmsci/";
	public static final String dc = "http://purl.org/dc/elements/1.1/";
	public static final String dctypes = "http://purl.org/dc/dcmitype/";
	public static final String rdfs = "http://www.w3.org/2000/01/rdf-schema#";
	public static final String dcterms = "http://purl.org/dc/terms/";
	public static final String narra = "https://w3id.org/narratia/ontology/narrative#"; // IRI Narratia Ontology
	public static final String narrativeOnt = "https://dlnarratives.eu/ontology#"; // IRI Narrative Ontology
	public static final String wikidata = "http://wikidata.org/entity/";
	public static final String time = "http://www.w3.org/2006/time#";
	public static final String base = "https://dlnarratives.eu/";
	public static final String geo = "http://www.opengis.net/ont/geosparql#";
	public static final String hdto = "http://isl.ics.forth.gr/ontology/echoes/";
	public static final String crmdig = "http://www.cidoc-crm.org/extensions/crmdig/";
	public static final String crmsciHdt = "http://www.cidoc-crm.org/extensions/crmsci/";
	public static final String crminfHdt = "http://www.cidoc-crm.org/extensions/crminf/";
	
	

	
	// CRM names
	public static enum ecrmNames {
		E1_CRM_Entity, E4_Period,E5_Event, E7_Activity, E18_Physical_Thing, E19_Physical_Object, E21_Person, E28_Conceptual_Object, E29_Design_or_Procedure,
		E39_Actor, E41_Appellation, E42_Identifier, E47_Spatial_Coordinates, E53_Place, E65_Creation, E67_Birth, E69_Death, E73_Information_Object, 
		E77_Persistent_Item, E85_Joining, E86_Leaving, E89_Propositional_Object, E90_Symbolic_Object, P3_has_note, P7_took_place_at,
		P8_took_place_on_or_within, P9_consists_of, P12_occurred_in_the_presence_of, P14_carried_out_by,
		P79_beginning_is_qualified_by, P80_end_is_qualified_by, P94_has_created, P106_is_composed_of, P129_is_about,
		P67_refers_to, P1_is_identified_by,
		E52_Time_Span { public String toString() { return "E52_Time-Span"; }}, // Java does not accept dash (-) in enum name
		P4_has_time_span { public String toString() { return "P4_has_time-span"; }} // Java does not accept dash (-) in enum name
		, E94_Space_Primitive, P168_place_is_defined_by, P48_has_preferred_identifier, P161_has_spatial_projection, E36_Visual_Item, P52_has_current_owner

	}
	
	// Narratia names 
	public static enum narraNames {
		Event, hasBibliographicReference,
		hasReference, numBook, numChapter, timeSpanStartedBy, timeSpanFinishedBy,
		hasEvent,
		isPresentedAfter, is_about, isFoundIn,
		// Equivalent terms to CIDOC CRM 
		Entity, Appellation, Activity, Creation, Actor, Place, Physical_Thing, Information_Object, Persistent_Item, Space_Primitive, Visual_Item, Time_Span { public String toString() { return "Time-Span"; }},
		Person, Physical_Object, Propositional_Object, Period, Conceptual_Object, Design_or_Procedure, Identifier, Symbolic_Object,
		is_identified_by, has_time_span { public String toString() { return "has_time-span"; }}, carried_out_by, took_place_at, occurred_in_the_presence_of, refers_to, has_created, is_composed_of, consists_of, has_preferred_identifier, has_note,
		// Equivalent classes to CRMinf and CRMsci terms
		Observable_Entity, Observation, Belief, Inference_Making, Proposition_Set, observed, observed_value, was_premise_for, concluded_that, that,
		// Equivalent classes to EFRBRoo/LRMoo terms
		Individual_Work, Work,
		// Equivalent class to CRMgeo terms
		Phenomenal_Place, Spatial_Coordinate_Reference_System, Reference_Space, Geometric_Place_Expression, is_expressed_in_terms_of, describes, defined_in,
		// Equivalent properties to GeoSPARQL terms
		SpatialObject, Feature, Geometry,
		hasGeometry, hasDefaultGeometry, hasSerialization, asWKT, asGML, sfContains, sfWithin, hasBoundingBox, hasCentroid,
		// Equivalent classes to Time Ontology terms
		Instant, TemporalEntity, before, after, inXSDDate, hasTime,
		// Equivalent properties to CNT terms
		ContentAsText, chars,
		// Equivalent classes and properties to HDT terms
		Heritage_Entity, Heritage_Digital_Twin, Tangible_Heritage_Entity, Intangible_Heritage_Entity,
		Digital_Representation, Digital_Audiovisual_Object,
		Model_3D { public String toString() { return "3D_Model"; }}, Volatile_Digital_Object,
		Persistent_Digital_Object, Heritage_Proposition_Set, Provenance_Statement,
		has_digital_twin, has_story, has_intangible_heritage_entity, has_manifestation_event,
		is_visual_representation_of, is_3D_representation_output_of, digitally_represents,
		contains, is_about_the_provenance_of, Provenance_Assessment, concluded_provenance,
		// Supporting CRM and CRMdig terms
		Thing, Type, Group, Document, Digital_Object, Data_Object, Digital_Area,
		has_type, has_former_or_current_location, has_current_or_former_residence, represents,
		// Narratia specific classes and CRM-aligned relations
		Building, Church, Castle, Monastery, Epigraph, RockEngraving,
		Site, Physical_Human_Made_Thing, Physical_Feature, Human_Made_Thing,
		Inscription, Linguistic_Object, Mark, Material,
		is_physically_composed_of, carries, shows_visual_item, shows_features_of,
		Beginning_of_Existence, End_of_Existence, Temporal_Entity, Spacetime_Volume,
		was_brought_into_existence_by, was_taken_out_of_existence_by, falls_within, hasCurrentOwner,
		// Equivalent classes and properties to the Narrative Ontology
		ActorWithRole, Narrative, Narration, Biography, Fabula, Proposition, Role,
		causallyDependsOn, hadParticipant, hasRole, hasEntity, hasSource, hasSubject, hasText, hasTextFragment,
		holdsBelief, isEntityOf, instantEquals, partOfNarrative, propSubject, propObject, propPredicate,
		isAboutCountry, isAboutLAU, isPresentedBefore, hasNarration,
		hasDescription, hasFabula
	}
	
	// Narrative Ontology names 
	public static enum narrativeOntologyNames {
		ActorWithRole, Narrative, Narration, Biography, Fabula, Proposition, Role,
		causallyDependsOn, hadParticipant, hasRole, hasEntity, hasSource, hasSubject, hasText, hasTextFragment, hasReference,
		holdsBelief, isEntityOf, instantEquals, partOfNarrative, propSubject, propObject, propPredicate,
		isAboutCountry, isAboutLAU, isPresentedBefore, hasNarration,
		hasDescription, hasFabula
	}

	// HDT 1.1 names
	public static enum hdtoNames {
		HC1_Heritage_Entity, HC2_Heritage_Digital_Twin, HC3_Tangible_Heritage_Entity,
		HC4_Intangible_Heritage_Entity, HC5_Digital_Representation, HC7_Digital_Audiovisual_Object,
		HC8_3D_Model, HC14_Volatile_Digital_Object, HC15_Persistent_Digital_Object,
		HC16_Heritage_Proposition_Set, HC18_Provenance_Statement,
		HP1_has_digital_twin, HP2_has_story, HP5_has_intangible_heritage_entity,
		HP6_has_manifestation_event, HP9_is_visual_representation_of,
		HP21_is_3D_representation_output_of, HP22_represents, HP33_contains,
		HP36_is_about_the_provenance_of, HC19_Provenance_Assessment, HP37_concluded_provenance
	}

	// Additional CRM names. Local names follow the namespace selected for this execution.
	public static enum crmNames {
		E31_Document, E55_Type, E70_Thing, E74_Group, P2_has_type,
		P53_has_former_or_current_location, P74_has_current_or_former_residence, P138_represents,
		E2_Temporal_Entity, E92_Spacetime_Volume, E63_Beginning_of_Existence, E64_End_of_Existence,
		P92_brought_into_existence, P92i_was_brought_into_existence_by,
		P93_took_out_of_existence, P93i_was_taken_out_of_existence_by, P10_falls_within,
		E24_Physical_Man_Made_Thing { public String toString() { return CrmNamespace.localName("E24_Physical_Human-Made_Thing"); }},
		E71_Man_Made_Thing { public String toString() { return CrmNamespace.localName("E71_Human-Made_Thing"); }},
		E26_Physical_Feature, E27_Site, E33_Linguistic_Object, E34_Inscription, E37_Mark, E57_Material,
		P46_is_composed_of, P128_carries, P65_shows_visual_item, P130_shows_features_of, P52_has_current_owner
	}

	public static enum crmdigNames {D1_Digital_Object, D9_Data_Object, D35_Area}
	
	// CRMinf names
	public static enum crminfNames {
		I2_Belief, I4_Proposition_Set, I5_Inference_Making, J1_was_premise_for, J2_concluded_that, J4_that
	}
	
	// CRMsci names 
	public static enum crmsciNames {
		O8_observed, O16_observed_value, S4_Observation, S15_Observable_Entity
	}

	// CRMgeo names 
	public static enum crmgeoNames {
		SP2_Phenomenal_Place, SP3_Reference_Space, SP4_Spatial_Coordinate_Reference_System, SP5_Geometric_Place_Expression, SP6_Declarative_Place, Q10_defines_place, Q9_is_expressed_in_terms_of, Q11_approximates, Q11i_is_approximated_by, Q7_describes, Q5_defined_in

	}

	// Geosparql names 
	public static enum geoNames {
		SpatialObject, Feature, Geometry, hasGeometry, hasDefaultGeometry, hasSerialization, asWKT, asGML, sfContains, sfWithin, hasBoundingBox, hasCentroid
		// NICO ADD sfContains, sfWithin

	}

	// Time names
	public static enum timeNames {Instant, TemporalEntity, before, after, inXSDDate, hasTime}
	
	// CNT names
	public static enum cntNames {ContentAsText, chars}
		
	// eFRBRoo names
	public static enum efrbrooNames {F14_Individual_Work, F1_Work}
	
	

}
