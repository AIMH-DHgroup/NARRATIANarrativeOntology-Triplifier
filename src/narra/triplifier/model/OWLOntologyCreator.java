package narra.triplifier.model;

import org.apache.log4j.Logger;
import org.eclipse.rdf4j.model.vocabulary.RDFS;
import org.semanticweb.owlapi.formats.PrefixDocumentFormat;
import org.semanticweb.owlapi.formats.RDFXMLDocumentFormat;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAnnotationAssertionAxiom;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLDataFactory;
import org.semanticweb.owlapi.model.OWLDataProperty;
import org.semanticweb.owlapi.model.OWLDataPropertyDomainAxiom;
import org.semanticweb.owlapi.model.OWLDataPropertyRangeAxiom;
import org.semanticweb.owlapi.model.OWLDeclarationAxiom;
import org.semanticweb.owlapi.model.OWLEquivalentClassesAxiom;
import org.semanticweb.owlapi.model.OWLEquivalentDataPropertiesAxiom;
import org.semanticweb.owlapi.model.OWLEquivalentObjectPropertiesAxiom;
import org.semanticweb.owlapi.model.OWLObjectProperty;
import org.semanticweb.owlapi.model.OWLObjectPropertyDomainAxiom;
import org.semanticweb.owlapi.model.OWLObjectPropertyRangeAxiom;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.model.OWLOntologyManager;
import org.semanticweb.owlapi.model.OWLSubClassOfAxiom;
import org.semanticweb.owlapi.model.OWLSubDataPropertyOfAxiom;
import org.semanticweb.owlapi.model.OWLSubObjectPropertyOfAxiom;
import org.semanticweb.owlapi.vocab.XSDVocabulary;
import org.apache.jena.vocabulary.OWL;

import narra.triplifier.resource.Vocabulary;
import narra.triplifier.util.Log4JClass;
import uk.ac.manchester.cs.owl.owlapi.OWLAnnotationPropertyImpl;
import uk.ac.manchester.cs.owl.owlapi.OWLDatatypeImpl;
import uk.ac.manchester.cs.owl.owlapi.OWLLiteralImpl;

public class OWLOntologyCreator {

	private enum PrefixNs{rdf, rdfs, owl, ecrm, crminf, efrbroo, cnt, dc, dctypes, narra, time, base, narrativeOnt}

	// Get logger instance
	private Logger log = null;
	private OWLOntology model;
	private OWLOntologyManager manager;
	private OWLDataFactory dataFactory;

	public OWLOntologyCreator(OWLOntologyManager manager, OWLOntology ontology) {
		dataFactory = manager.getOWLDataFactory();
		this.manager = manager;		
		this.model = ontology;
		log = Log4JClass.getLogger();
	}
	
	public static PrefixDocumentFormat setRdfPrefix(OWLOntology ontology){
		PrefixDocumentFormat preMan = new RDFXMLDocumentFormat();
		//		this.oNamespaceManager = new OWLOntologyXMLNamespaceManager(ontology, owlDocFormat);
		preMan.setPrefix(PrefixNs.rdfs.toString(),            Vocabulary.rdfs);
		preMan.setPrefix(PrefixNs.ecrm.toString(),            Vocabulary.ecrm);
		preMan.setPrefix(PrefixNs.crminf.toString(),          Vocabulary.crminf);
		preMan.setPrefix(PrefixNs.efrbroo.toString(),         Vocabulary.efrbroo);
		preMan.setPrefix(PrefixNs.cnt.toString(),             Vocabulary.cnt);
		preMan.setPrefix(PrefixNs.dc.toString(),              Vocabulary.dc);
		preMan.setPrefix(PrefixNs.dctypes.toString(),         Vocabulary.dctypes);
		preMan.setPrefix(PrefixNs.narra.toString(),           Vocabulary.narra);
		preMan.setPrefix(PrefixNs.narrativeOnt.toString(),           Vocabulary.narrativeOnt);
		preMan.setPrefix(PrefixNs.time.toString(),            Vocabulary.time);
		preMan.setDefaultPrefix(Vocabulary.base);
		preMan.setPrefix("hdto", Vocabulary.hdto);
		preMan.setPrefix("crmdig", Vocabulary.crmdig);
		preMan.setPrefix("crmsciHdt", Vocabulary.crmsciHdt);
		preMan.setPrefix("crminfHdt", Vocabulary.crminfHdt);
		return preMan;
	}

	public void createOntology() {
		try {
			ReferenceOntologyMigration.prepare(model);
			/*
			// Informazioni sull'ontologia
			Ontology onto = model.createOntology(Vocabulary.narr);

			model.add(onto, RDFS.label, "An Ontology for Narratives");
			model.add(onto, RDFS.comment, "");
			model.add(onto, DC.date, "2017-02-20");
			model.add(onto, OWL.versionInfo, "1.0");
			model.add(onto, DC.creator, "Carlo Meghini, Valentina Bartalesi, Daniele Metilli, Filippo Benedetti");
			model.add(onto, DC.publisher, "ISTI-CNR");
			//model.add(onto, DC.rights, "http://creativecommons.org/licenses/by-nc-sa/4.0/");

			// Importazione di ontologie di riferimento
			onto.addImport(model.createResource(Vocabulary.cnt));
			onto.addImport(model.createResource(Vocabulary.ecrm));
			onto.addImport(model.createResource(Vocabulary.efrbroo));
			onto.addImport(model.createResource(Vocabulary.time));
			//onto.addImport(model.createResource(Vocabulary.dc));
			//onto.addImport(model.createResource(Vocabulary.dctypes));
			*/

			
			// ///////////////////////////////////////////////////////////// //
			//	 															 //														
			//          Classes equivalent of the Narrative ontology                    //
			//                                                               // 
			// ///////////////////////////////////////////////////////////// //

			// Class narra:Narrative
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Narrative.toString(),
				"An account of connected events organised through temporal, causal or thematic relationships to convey a coherent story. Equivalent to the NOnt class Narrative.",
				Vocabulary.narra + Vocabulary.narraNames.Information_Object.toString()
			);
			
			
			// Class narra:Fabula
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Fabula.toString(),
				"This class represents the fabula of a narrative, i.e. the sequence of events in chronological order. Equivalent to the NOnt class Fabula.",
				Vocabulary.narra + Vocabulary.narraNames.Period.toString()
			);
			
			// Class narra:Narration
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Narration.toString(),
				"This class represents the narration of a narrative, i.e. a work"
				+ " that tells the events of the narrative through some form of media (text, video, audio, etc.). Equivalent to the NOnt class Narration.",
				Vocabulary.narra + Vocabulary.narraNames.Work.toString()
			);
			
			// Class narra:Biography
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Biography.toString(),
				"This class represents a biographical narrative. Equivalent to the NOnt class Biography.",
				Vocabulary.narra + Vocabulary.narraNames.Narrative.toString()
			);
			
			// Class narra:ActorWithRole
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.ActorWithRole.toString(),
				"To assign a role to an actor, this reification class was introduced. Through the property hadParticipant an event is related with this class. ActorWithRole is related with the class Actor through the property hasSubject and to a literal that represents the role through the property hasRole. Equivalent to the NOnt class ActorWithRole",
				Vocabulary.narra + Vocabulary.narraNames.Entity.toString()
			);
			
			// Class narra:Role
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Role.toString(),
				"This class represents a role of an instance of ActorWithRole in the event. Equivalent to the NOnt class Role.",
				Vocabulary.narra + Vocabulary.narraNames.Type.toString()
			);

			// Class narra:Proposition
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Proposition.toString(),
				"This class represents a proposition endowed with a subject, predicate, and object. Equivalent to the NOnt class Proposition.",
				Vocabulary.narra + Vocabulary.narraNames.Entity.toString()
			);


			// Equivalent classes to CIDOC CRM classes
			
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Event.toString(),
				".",
				Vocabulary.narra + Vocabulary.narraNames.Period.toString()
			);
			
			createClassWithDescription(
				Vocabulary.narra + Vocabulary.narraNames.Entity.toString(), 
				"This class represents an entity. Equivalent to the CRM class E1 CRM Entity."
			);
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Appellation.toString(), 
				"This class encompasses individual signs, whether meaningful or not, and combinations of signs organised according to a defined syntax, which serve or may serve to refer to and identify a particular instance of a class within a given context. Equivalent to the CRM class E41 Appelation.",
				Vocabulary.narra + Vocabulary.narraNames.Symbolic_Object.toString()
				);
			
			createClassWithDescriptionAndSuperclass(
					Vocabulary.narra + Vocabulary.narraNames.Identifier.toString(), 
					"This class comprises strings or codes assigned to instances of E1 CRM Entity in order to identify them uniquely and permanently within the context of one or more organisations. Equivalent to CRM class E42 Identifier.",
					Vocabulary.narra + Vocabulary.narraNames.Appellation.toString()
				);
			
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Activity.toString(),
				 "This class represents actions intentionally carried out by instances of the class Actor. Equivalent to the CRM class E7 Activity.",
				 Vocabulary.narra + Vocabulary.narraNames.Event.toString()
				
			);
			
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Creation.toString(),
				 "This class represents a creation event. Equivalent to the CRM class E65 Creation.",
				 Vocabulary.narra + Vocabulary.narraNames.Activity.toString()
			);
			
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Actor.toString(),
				 "This class represents people, either individually or in groups, who have the potential to perform intentional action. Equivalent to the CRM class E39 Actor.",
				 Vocabulary.narra + Vocabulary.narraNames.Persistent_Item.toString()
			);
			createClassWithDescription(
				Vocabulary.narra + Vocabulary.narraNames.Event.toString(),
				"This class comprises distinct, delimited and coherent processes and interactions of a material\n"
				+ "nature, in cultural, social or physical systems. Equivalent to the CRM class E5 Event. \n"
				+ "Events are observable entities according to CRMsci."
			);
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Place.toString(),
				 "This class represents a place. Equivalent to the CRM class E53 Place.",
				 Vocabulary.narra + Vocabulary.narraNames.Entity.toString()
			);
			createClassWithDescription(
				Vocabulary.narra + Vocabulary.narraNames.Physical_Thing.toString(),
				 "This class comprises all persistent physical items with a relatively stable form, human-made or natural. Equivalent to the CRM class E18 Physical Thing."
			);
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Information_Object.toString(),
				 ".",
				 Vocabulary.narra + Vocabulary.narraNames.Symbolic_Object.toString()
			);
			createClassWithDescriptionAndSuperclass(
					Vocabulary.narra + Vocabulary.narraNames.Information_Object.toString(),
					 "This class comprises identifiable immaterial items, such as poems, jokes, data sets, images, texts, multimedia objects, procedural prescriptions, computer program code, algorithm or mathematical formulae, that have an objectively recognizable structure and are documented as single units. Equivalent to the CRM class E73 Information Object",
					 Vocabulary.narra + Vocabulary.narraNames.Propositional_Object.toString()
				);
			
			createClassWithDescription(
				Vocabulary.narra + Vocabulary.narraNames.Persistent_Item.toString(),
				 "This class comprises items that have persistent characteristics of structural nature substantially related to their identity and their integrity, sometimes known as “endurants” in philosophy. Equivalent to the CRM class E77 Persistent Item."
			);
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Space_Primitive.toString(),
				"This class comprises instances of E59 Primitive Value for space that should be implemented with appropriate validation, precision and references to spatial coordinate systems to express geometries on or relative to Earth, or on any other stable constellations of matter, relevant to cultural and scientific documentation. Equivalent to the CRM class E94 Space primitive.",
				Vocabulary.narra + Vocabulary.narraNames.Appellation.toString()
			);
			createClassWithDescription(
				Vocabulary.narra + Vocabulary.narraNames.Visual_Item.toString(),
				"."
			);
			createClassWithDescription(
				Vocabulary.narra + Vocabulary.narraNames.Time_Span.toString(),
				"This class comprises abstract temporal extents, in the sense of Galilean physics, having a beginning, an end, and a duration. Equivalent to the CRM class E52 Time Span."
			);
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Person.toString(),
				"This class represents a person. Equivalent to the CRM class E21 Person.",
				Vocabulary.narra + Vocabulary.narraNames.Actor.toString()
			);
			
			//createClassWithDescription(
			//	Vocabulary.narra + Vocabulary.narraNames.Physical_Object.toString(),
			//	"This class represents a physical object. Equivalent to the CRM class E19 Physical Object."
			//);
			
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Propositional_Object.toString(),
				"This class comprises immaterial items, including but not limited to stories, plots, procedural prescriptions, algorithms, laws of physics or images that are, or represent in some sense, sets of propositions about real or imaginary things and that are documented as single units or serve as topic of discourse. Equivalent to the CRM class E89 Propositional Object.",
				Vocabulary.narra + Vocabulary.narraNames.Conceptual_Object.toString()
			);
			
			createClassWithDescriptionAndSuperclass(
					Vocabulary.narra + Vocabulary.narraNames.Symbolic_Object.toString(),
					"This class comprises identifiable symbols and any aggregation of symbols, such as characters, identifiers, traffic signs, emblems, texts, data sets, images, musical scores, multimedia objects, computer program code, or mathematical formulae that have an objectively recognizable structure and that are documented as single units. Equivalent to the CRM class E90 Symbolic Object.",
					Vocabulary.narra + Vocabulary.narraNames.Conceptual_Object.toString()
				);

			createClassWithDescription(
				Vocabulary.narra + Vocabulary.narraNames.Conceptual_Object.toString(),
				"This class represents non-material products of our minds and other human produced data that have become objects of a discourse about their identity, circumstances of creation, or historical implication. Equivalent to the CRM class E28 Conceptual Object."
			);

			
			// CRMinf classes
			createClassWithDescription(
				Vocabulary.crminf + Vocabulary.crmsciNames.S15_Observable_Entity.toString(), 
				"This class comprises instances of E2 Temporal Entity or E77 Persistent Item, i.e. items or " +
				"phenomena, such as physical things, their behavior, states and interactions or events, that can " +
				"be observed by human sensory impression, often enhanced by using tools and measurement " +
				"devices.\n" +
				"Conceptual objects manifest through their carriers such as books, digital media, or even human " +
				"memory. Attributes of conceptual objects, such as number of words, can be observed on their " +
				"carriers. If the respective properties between carriers differ, either they carry different " +
				"instances of conceptual objects or the difference can be attributed to accidental deficiencies in " +
				"one of the carriers. In that sense even immaterial objects are observable. By this model we " +
				"address the fact that frequently, the actually observed carriers of conceptual objects are not " +
				"explicitly identified in documentation, i.e., they are assumed to have existed but they are " +
				"unknown as individuals."
			);
			createClassWithDescription(
				Vocabulary.crminf + Vocabulary.crmsciNames.S4_Observation.toString(), 
				"This class comprises the activity of gaining scientific knowledge about particular states of " +
				"physical reality through empirical evidence, experiments and measurements.\n" +
				"We define observation in the sense of natural sciences, as a kind of human activity: at some" +
				"place and within some time-span, certain physical things and their behavior and interactions "+
				"are observed by human sensory impression, and often enhanced by tools and measurement devices.\n" +
				"The output of the internal processes of measurement devices that do not require additional" +
				"human interaction are in general regarded as part of the observation and not as additional" +
				"inference. Manual recordings may serve as additional evidence. Measurements and witnessing" +
				"of events are special cases of observations. Observations result in a belief about certain" +
				"propositions. In this model, the degree of confidence in the observed properties is regarded to" +
				"be “true” by default, but could be described differently by adding a property P3 has note to an" +
				"instance of S4 Observation, or by reification of the property O16 observed value.\n" +
				"Primary data from measurement devices are regarded in this model to be results of observation" +
				"and can be interpreted as propositions believed to be true within the (known) tolerances and" +
				"degree of reliability of the device.\n" +
				"Observations represent the transition between reality and propositions in the form of instances" +
				"of a formal ontology, and can be subject to data evaluation from this point on. For instance," +
				"detecting an archaeological site on satellite images is not regarded as an instance of S4" +
				"Observation, but as an instance of S6 Data Evaluation. Rather, only the production of the" +
				"images is regarded as an instance of S4 Observation"
			);
			createClassWithDescription(
				Vocabulary.crminf + Vocabulary.crminfNames.I2_Belief.toString(), 
				"This class comprises the notion that the associated I4 Proposition Set is held to have" + 
				"a particular I6 Belief Value by a particular E39 Actor. This can be understood as the period " +
				"of time that an individual or group holds a particular set of propositions to be true, " +
				"false or somewhere in between."
			);
			createClassWithDescription(
				Vocabulary.crminf + Vocabulary.crminfNames.I5_Inference_Making.toString(), 
				"This class comprises the action of making honest propositions and statements about particular states " +
				"of affairs in reality or in possible realities or categorical descriptions of reality by using " +
				"inferences from other statements based on hypotheses and any form of formal or informal logic. " +
				"It includes evaluations, calculations, and interpretations based on mathematical formulations and propositions. " +
				"It is characterized by the use of an existing I2 Belief as the premise that together with a set of I3 Inference Logic " +
				"draws a further I2 Belief as a conclusion. " +
				"Documenting instances of I5 Inference Making primarily enables tracing the dependency of knowledge " +
				"from conclusion to premise through subsequent inferences, possibly back to primary evidence, " +
				"so that the range of influence of knowledge revision at any intermediate stage of complex inference " +
				"chains on current convictions can be narrowed down by query. The explicit reference to the applied " +
				"inference logic further allows scholars or scientists to assess if they can or would follow the documented argument. " +
				"The class is not intended to promote the use of computationally decidable systems of logic " +
				"as replacements of scholarly justifications of arguments, even though it allows for documenting " +
				"the use of decidable logic, if that was deemed adequate for the problem at hand. Principles " +
				"of scholarly justifications of arguments are also regarded as kinds of inference logic."
			);
			createClassWithDescription(
				Vocabulary.crminf + Vocabulary.crminfNames.I4_Proposition_Set.toString(), 
				"This class comprises the sets of formal, binary propositions that an I2 Belief is held about. " +
				"It could be implemented as a named graph, a spreadsheet or any other structured data-set. " +
				"Regardless of the specific syntax employed, the effective propositions it contains should be " +
				"made up of unambiguous identifiers, concepts of a formal ontology and constructs of logic."
			);

			// Equivalent narra classes of CRMinf classes
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Observable_Entity.toString(), 
				"This class represents an entity that can be observed by measurement or detection devices or by human sensory impression including when enhanced by tools. Equivalent to the CRMsci S15 Observable Entity.",
				Vocabulary.narra + Vocabulary.narraNames.Entity.toString()
			);
			createClassWithDescription(
				Vocabulary.narra + Vocabulary.narraNames.Observation.toString(), 
				"This class comprises activity of gaining scientific knowledge about particular states of physical reality through empirical evidence, experiments and measurements. Equivalent to the CRMsci S4 Observation"
			);
			createClassWithDescription(
				Vocabulary.narra + Vocabulary.narraNames.Belief.toString(), 
				"This class represents a belief. Equivalent to the CRMinf class I2 Belief."
			);
			createClassWithDescription(
				Vocabulary.narra + Vocabulary.narraNames.Inference_Making.toString(), 
				"This class comprises the action of making honest propositions and statements about particular states of affairs in reality or possible realities, or categorical descriptions of reality by using inferences from other statements based on hypotheses and any form of formal or informal logic. It includes evaluations, calculations, and interpretations, based on mathematical formulations and propositions. Equivalent to the CRMinf class I5 Inference Making."
			);
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Proposition_Set.toString(), 
				"This class comprises the sets of formal, binary propositions that an I2 Belief is held about. It could be implemented as a named graph, a spreadsheet or any other structured dataset. Equivalent to the CRMinf class I4 Proposition Set.",
				Vocabulary.narra + Vocabulary.narraNames.Propositional_Object.toString()
			);

			


			// Equivalent narra classes of CRMgeo and geoSPARQL classes

			// Class narra:Phenomenal_Place, eqivalent to crmgeo:SP2_Phenomenal_Place
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Phenomenal_Place.toString(),
			 "This class comprises instances of Place whose extent and position is defined by the spatial projection of the spatiotemporal extent of a real world phenomenon that can be observed or measured. This class is equivalent to the CRMgeo class SP2_Phenomenal_Place.",
			 Vocabulary.narra + Vocabulary.narraNames.Place.toString()
			);
			createClassWithDescriptionAndSuperclass(
					Vocabulary.narra + Vocabulary.narraNames.Phenomenal_Place.toString(),
				 ".",
				 Vocabulary.narra + Vocabulary.narraNames.Feature.toString()
			);

			// Class narra:Spatial_Coordinate_Reference_System, eqivalent to crmgeo:SP4_Spatial_Coordinate_Reference_System
			createClassWithDescription(
				Vocabulary.narra + Vocabulary.narraNames.Spatial_Coordinate_Reference_System.toString(), 
				"This class compromises systems that are used to describe locations in a SP3 Reference Space. This class is equivalent to the CRMgeo class SP4_Spatial_Coordinate_Reference_System."
			);
			
			// Class narra:Reference_space
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Reference_Space.toString(),
			 "This class comprises the (typically Euclidian) Space that is at rest in relation to an instance of Physical Thing and extends infinitely beyond it. Equivalent to the CRMgeo class SP3 Reference Space.",
			 Vocabulary.narra + Vocabulary.narraNames.Entity.toString()
			);

			// Class narra:Spatial_Coordinate_Reference_System, eqivalent to crmgeo:SP5_Geometric_Place_Expression
			createClassWithDescriptionAndSuperclass(
					Vocabulary.narra + Vocabulary.narraNames.Geometric_Place_Expression.toString(), 
					".",
					Vocabulary.narra + Vocabulary.narraNames.Information_Object.toString()
				);
			createClassWithDescriptionAndSuperclass(
					Vocabulary.narra + Vocabulary.narraNames.Geometric_Place_Expression.toString(), 
					".",
					Vocabulary.narra + Vocabulary.narraNames.Space_Primitive.toString()
				);
			
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Geometric_Place_Expression.toString(), 
				"This class comprises definitions of places by quantitative expressions. Equivalent to the CRMgeo class SP5_Geometric_Place_Expression.",
				Vocabulary.narra + Vocabulary.narraNames.Geometry.toString()
			);
			
			// Class narra:Feature, equivalent to geoSPARQL feature
			createClassWithDescription(
				Vocabulary.narra + Vocabulary.narraNames.Feature.toString(), 
				"This class represents any real-world entity or phenomenon with a spatial location. Equivalent to the GeoSPARQL class Feature."
			);
			
			// Class narra:Geometry, equivalent to geoSPARQL geometry 
			createClassWithDescription(
				Vocabulary.narra + Vocabulary.narraNames.Geometry.toString(), 
				"The Geometry class is based on the specifications in ISO 19107 (ISO 2003) and in particular of the GM_Object. GM_Object is the root class of the geometric object taxonomy and supports interfaces common to all geographically referenced geometric objects. Equivalent to the GeoSPARQL class Geometry."
			);

			// Time Ontology in OWL
			createClassWithDescription(
				Vocabulary.narra + Vocabulary.narraNames.Instant, 
				"This class repesent a time instant. Equivalent to the class time:Instant"
			);


			// ///////////////////////////////////////////////////////////// //
			//	 															 //														
			//           Properties of the Narrative ontology                //
			//                                                               // 
			// ///////////////////////////////////////////////////////////// //

			
			// Property narra:propSubject
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.propSubject.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Proposition.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Event.toString(),
				"This property relates a proposition to its subject (an event). Equivalent to the NOnt property propSubject."
			);

			// Property narra:propPredicate
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.propPredicate.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Proposition.toString(),
				OWL.ObjectProperty.toString(),
				"This property relates a proposition to its predicate (a property). Equivalent to the NOnt property propPredicate."
			);

			// Property narra:propObject
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.propObject.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Proposition.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Entity.toString(),
				"This property relates a proposition to its object (an entity). Equivalent to the NOnt property propObject."
			);


			// Property narra:hasText
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.hasText.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Narrative.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Symbolic_Object.toString(),
				"This property relates a narrative to the text that expresses it. Equivalent to the NOnt property hasText."
			);
			
			// Property narra:partOfNarrative
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.partOfNarrative.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Event.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Narrative.toString(),
				"This property relates an event to the narrative that contains it. Equivalent to the NOnt property partOfNarrative."
			);
			
			// Property narra:holdsBelief
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.holdsBelief.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Actor.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Belief.toString(),
				"This property relates an actor to the belief held by him/her/they. Equivalent to the NOnt property holdsBelief."
			);
			
			// Property narra:hasEntity
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.hasEntity.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Event.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Entity.toString(),
				"This property relates an entity to his event. Equivalent to the NOnt property hasEntity."
			);
			
			// Property narra:isEntityOf
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.isEntityOf.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Entity.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Event.toString(),
				"This property relates an event to his entity. Equivalent to the NOnt property isEntityOf."
			);
			
			// Property narra:isPresentedBefore
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.isPresentedBefore.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Event.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Event.toString(),
				"This property relates an event to another event presented before. Equivalent to the NOnt property isPresentedBefore."
			);
			
			// Property narra:isPresentedAfter
			//createObjPropertyWithDomainRangeAndDescription(
				//Vocabulary.narra + Vocabulary.narraNames.isPresentedAfter.toString(),
				//Vocabulary.ecrm + Vocabulary.ecrmNames.E5_Event.toString(),
				//Vocabulary.ecrm + Vocabulary.ecrmNames.E5_Event.toString(),
				//"This property relates an event to another event presented after"
			//);

			// Property narra:instantEquals
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.instantEquals.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Instant.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Instant.toString(),
				"This property relates an instant with another instant that is equal to it. This is needed to match uncertain instants that are inferred to be the same by the reasoner. Equivalent to the NOnt property instantEquals."
			);

			// Property narra:hadParticipant
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.hadParticipant.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Event.toString(),
				Vocabulary.narra + Vocabulary.narraNames.ActorWithRole.toString(),
				"This property relates an event with an instance of the class ActorWithRole. Equivalent to the NOnt property hadParticipant."
			);

			// Property narra:hasSubject
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.hasSubject.toString(),
				Vocabulary.narra + Vocabulary.narraNames.ActorWithRole.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Actor.toString(),
				"This property relates the class ActorWithRole with the class E39 Actor. Equivalent to the NOnt property hasSubject."
			);

			// Property narra:hasRole
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.hasRole.toString(),
				Vocabulary.narra + Vocabulary.narraNames.ActorWithRole.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Role.toString(),
				"This property relates the class ActorWithRole with a role that represents. Equivalent to the NOnt property hasRole."
			);

			// Property narra:hasSource
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.hasSource.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Information_Object.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Observable_Entity.toString(),
				"This property directly relates a proposition with an observable entity. Equivalent to the NOnt property hasSource."
			);


			// Property narra:hasTextFragment
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.hasTextFragment.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Symbolic_Object.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Symbolic_Object.toString(),
				"This property relates a proposition with a text fragment. Equivalent to the NOnt property hasTextFragment."
			);

			// Property narra:hasReference
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.hasReference.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Symbolic_Object.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Symbolic_Object.toString(),
				"This property relates a proposition with a reference fragment."
				+ "For instance, the reference fragment \"Inferno II, 121\" +"
				+ "refers to a specific part of the work \"Divine Comedy\"."
			);

			// Property narra:causallyDependsOn
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.causallyDependsOn.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Event.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Event.toString(),
				"This property relates an event with another event that caused it.This property connects events that in normal discourse are predicatedto have a cause-effect relation, e.g. the eruption of the Vesuviuscaused the destruction of Pompeii. Equivalent to the NOnt property causallyDependsOn."
			
			);
			
			// Property narra:hasNarration
			createObjPropertyWithDomainRangeAndDescription(
					Vocabulary.narra + Vocabulary.narraNames.hasNarration.toString(),
					Vocabulary.narra + Vocabulary.narraNames.Narrative.toString(),
					Vocabulary.narra + Vocabulary.narraNames.Narration.toString(),
					"This property relates a narrative with a narration. Equivalent to the NOnt property hasNarration."
				);

			
			// Property narra:isAboutCountry
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.isAboutCountry.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Narrative.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Place.toString(),
				"This property relates a narrative with a country. Equivalent to the NOnt property isAboutCountry."
			);
			
			createObjectPropertySuperproperty(
				Vocabulary.narra + Vocabulary.narraNames.isAboutCountry.toString(), 
				Vocabulary.narra + Vocabulary.narraNames.is_about.toString()
			);

			// Property narra:isAboutLAU
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.isAboutLAU.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Narrative.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Entity.toString(),
				"This property relates a narrative with a Local Administrative Unite (LAU). LAU are the building blocks of the NUTS (nomenclature of territorial units for statistics) and statistical regions, comprising the municipalities and communes of the European Statistical System (ESS). Equivalent to the NOnt property isAboutLAU."
			);

			createObjectPropertySuperproperty(
				Vocabulary.narra + Vocabulary.narraNames.isAboutLAU.toString(), 
				Vocabulary.narra + Vocabulary.narraNames.is_about.toString()
			);
			
			// Property narra:hasFabula
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.hasFabula.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Narrative.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Fabula.toString(),
				"This property relates a narrative to its Fabula. Equivalent to the NOnt propoerty hasFabula."
			);
			
			///////////////////////////////////////////////
			//Property of Narratia
			////////////////////////////////////////////////
			
			// Property narra:isFoundIn
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.isFoundIn.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Tangible_Heritage_Entity.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Site.toString(),
				"This property relates a tangible heritage entity with the site where it was found."
			);



			// ////////////////////////////////////////////////////////////////
			// Declaration Equivalent narra properties of reference ontologies properties
			// ///////////////////////////////////////////////////////////////

			// Equivalence object properties of CIDOC CRM properties
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.is_identified_by.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Entity.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Appellation.toString(),
				"This property relates an entity to its identifier. Equivalent to the CRM property P1 is identified by."
			);
			
			
			createObjPropertyWithDomainRangeAndDescription(
					Vocabulary.narra + Vocabulary.narraNames.is_about.toString(),
					Vocabulary.narra + Vocabulary.narraNames.Propositional_Object .toString(),
					Vocabulary.narra + Vocabulary.narraNames.Entity.toString(),
					"This property documents that an instance of Propositional Object has as subject an instance of Entity. Equivalent to the CRM property P129 is about."
				);
			
			createObjPropertyWithDomainRangeAndDescription(
					Vocabulary.narra + Vocabulary.narraNames.consists_of.toString(),
					Vocabulary.narra + Vocabulary.narraNames.Period .toString(),
					Vocabulary.narra + Vocabulary.narraNames.Period.toString(),
					"This property associates an instance of Period with another instance of Period. Equivalent to the CRM property P9 consists of."
				);

			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.carried_out_by.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Activity.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Actor.toString(),
				"This property relates an activity to the actor who carried it out. Equivalent to the CRM property P14 carried out by."
			);

			createDataPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.has_note.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Entity.toString(),
				XSDVocabulary.STRING.toString(),
				"This property relates an entity to a note about it. Equivalent to the CRM property P3 has note."
			);

			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.has_time_span.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Temporal_Entity.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Time_Span.toString(),
				"This property relates an entity to its time span. Equivalent to the CRM property P4 has time span."
			);

			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.occurred_in_the_presence_of.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Event.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Persistent_Item.toString(), 
				"This property relates an event to an actor who was present. Equivalent to the CRM property P12 occurred in the presence of."
			);

			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.refers_to.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Propositional_Object.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Entity.toString(),
				"This property relates an entity to another entity it refers to. Equivalent to the CRM property P67 refers to."
			);

			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.has_created.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Creation.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Conceptual_Object.toString(),
				"This property relates a creation activity of an actor to a conceptual object. Equivalent to the CRM property P94 has created."
			);

			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.has_preferred_identifier.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Entity.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Identifier.toString(),
				"This property relates an entity to its preferred identifier. Equivalent to the CRM property P48 has preferred identifier."
			);

			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.is_composed_of.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Symbolic_Object.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Symbolic_Object.toString(),
				"This property relates an entity to the entities it is composed of. Equivalent to the CRM property P106 is composed of."
			);
			
			createObjPropertyWithDomainRangeAndDescription(
					Vocabulary.narra + Vocabulary.narraNames.hasCurrentOwner.toString(),
					Vocabulary.narra + Vocabulary.narraNames.Physical_Thing.toString(),
					Vocabulary.narra + Vocabulary.narraNames.Actor.toString(),
					"This property relates identifies the instance of Actor that was the owner of an instance of Physical Thing. to CRM property P52 has current owner."
			);
			
			createObjPropertyWithDomainRangeAndDescription(
					Vocabulary.narra + Vocabulary.narraNames.took_place_at.toString(),
					Vocabulary.narra + Vocabulary.narraNames.Period.toString(),
					Vocabulary.narra + Vocabulary.narraNames.Place.toString(),
					"This property describes the spatial location of an instance of Period. Equivalent to CRM P7_took_place_at."
			);
			

			// CRMinf and CRMSci equivalent properties
			// Property crmsci:O8_observed
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.observed.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Observation.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Observable_Entity.toString(),
				"This property associates an instance of Observation with an instance of Observable Entity that was observed. Equivalent to the CRMsci property O8 observed."
			);

			// Property crmsci:O16_observed_value
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.observed_value.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Observation.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Proposition_Set.toString(),
				"This property associates a value assigned to an entity observed by Observation. Equivalent to the CRMsci property O16 observed value."
			);

			// Property crminf:J1_was_premise_for
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.was_premise_for.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Belief.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Inference_Making.toString(),
				"This property associates an instance of Conviction with the instance of Inference Making that used it as a premise. Equivalent to CRMinf J1 used as premise (was premise for)"
			);

			// Property crminf:J2_concluded_that
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.concluded_that.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Inference_Making.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Belief.toString(),
				"Equivalent to CRMinf J2 concluded that."
			);

			// Property crminf:J4_that
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.that.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Belief.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Proposition_Set.toString(),
				"This property associates an instance of Proposition Set with the instance of Belief that holds an opinion about it. Equivalent to CRMinf J4_that."
			);	
			

			// CRMgeo and geoSPARQL equivalent properties
			
			// Property crmgeo:Q7_describes
			createObjPropertyWithDomainAndRange(
				Vocabulary.crmgeo + Vocabulary.crmgeoNames.Q7_describes.toString(),
				Vocabulary.crmgeo + Vocabulary.crmgeoNames.SP4_Spatial_Coordinate_Reference_System.toString(),
				Vocabulary.crmgeo + Vocabulary.crmgeoNames.SP3_Reference_Space.toString()
			);	
			
			createObjPropertyWithDomainRangeAndDescription(
					Vocabulary.narra + Vocabulary.narraNames.describes.toString(),
					Vocabulary.narra + Vocabulary.narraNames.Spatial_Coordinate_Reference_System.toString(),
					Vocabulary.narra + Vocabulary.narraNames.Reference_Space.toString(),
					"This property associates an instance of Spatial Coordinate Reference System with the instance of Reference Space for which it can be used to describe locations. Equivalent to the CRMgeo property Q7 describes."
			);
			
			createObjPropertyWithDomainRangeAndDescription(
					Vocabulary.narra + Vocabulary.narraNames.is_expressed_in_terms_of.toString(),
					Vocabulary.narra + Vocabulary.narraNames.Space_Primitive.toString(),
					Vocabulary.narra + Vocabulary.narraNames.Spatial_Coordinate_Reference_System.toString(),
					"This property defines the coordinate reference system in terms of which a Space Primitive is formulated. Equivalent to the CRMgeo Q9 is expressed in terms of."
			);
			
			// Property crmgeo:Q5_defined_in
			createObjPropertyWithDomainAndRange(
				Vocabulary.crmgeo + Vocabulary.crmgeoNames.Q5_defined_in.toString(),
				Vocabulary.ecrm + Vocabulary.ecrmNames.E53_Place.toString(),
				Vocabulary.crmgeo + Vocabulary.crmgeoNames.SP3_Reference_Space.toString()
			);	
			
			createObjPropertyWithDomainRangeAndDescription(
					Vocabulary.narra + Vocabulary.narraNames.defined_in.toString(),
					Vocabulary.narra + Vocabulary.narraNames.Place.toString(),
					Vocabulary.narra + Vocabulary.narraNames.Reference_Space.toString(),
					"This property associates an instance of Place with the instance of Reference Space it is defined in. Equivalent to the CRMgeo property Q5 defined in."
			);
			

			createObjPropertyWithDomainRangeAndDescription(
					Vocabulary.narra + Vocabulary.narraNames.hasGeometry.toString(),
					Vocabulary.narra + Vocabulary.narraNames.Feature.toString(),
					Vocabulary.narra + Vocabulary.narraNames.Geometry.toString(),
					"This property links a spatial feature to its spatial representation. Equivalent to the GeoSPARQL property hasGeometry."
			);
			
			createObjPropertyWithDomainRangeAndDescription(
					Vocabulary.narra + Vocabulary.narraNames.hasDefaultGeometry.toString(),
					Vocabulary.narra + Vocabulary.narraNames.Feature.toString(),
					Vocabulary.narra + Vocabulary.narraNames.Geometry.toString(),
					"The property links a spatial feature to its primary default geometry used for calculations. Equivalent to the GeoSPARQL property hasDefaultGeometry."
			);
			
			
			

		

			// //////////////////////////////////////////////////////////
			// DATA PROPERTIES
			// //////////////////////////////////////////////////////////

			// Property hasDescription
			createDataPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.hasDescription.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Event.toString(),
				XSDVocabulary.STRING.toString(),
				"This property link an event to a textual description (a string). Equivalent to the NOnt property hasDescription."
			);
			
			// Property geo:asWKT
			createDataPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.asWKT.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Geometry.toString(),
				"http://www.opengis.net/ont/geosparql#wktLiteral",
				"The property is defined to link a Geometry with its WKT serialization. Equivalent to GeoSPARQL property asWKT."
			);
			

			// Property geo:hasSerialization
			createDataPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.hasSerialization.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Geometry.toString(),
				"http://www.opengis.net/ont/geosparql#wktLiteral",
				"This property link a Geometry object with its text-based serialization. Equivalent to GeoSPARQL property hasSerialization."
			);
			
			createDataPropertySuperproperty(
				Vocabulary.narra + Vocabulary.narraNames.asWKT.toString(),
				Vocabulary.narra + Vocabulary.narraNames.hasSerialization.toString()
			);
			
			// Property time:before
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.before.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Instant.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Instant.toString(),
				"The subject is a temporal entity that occurs before the object. If a temporal entity T1 is before another temporal entity T2, then the end of T1 is before the beginning of T2. Thus, before can be considered to be basic to instants and derived for intervals. Equivalent to the OWL Time property before."
			);

			// Property time:after
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.after.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Instant.toString(),
				Vocabulary.narra + Vocabulary.narraNames.Instant.toString(),
				"The subject is a temporal entity that occurs after the object. If a temporal entity T1 is after another temporal entity T2, then the beginning of T1 is after the end of T2. Equivalent to the OWL Time property after."
			);
			
			// Property hasTime
			createObjPropertyWithDomainRangeAndDescription(
					Vocabulary.narra + Vocabulary.narraNames.hasTime.toString(),
					Vocabulary.narra + Vocabulary.narraNames.Event.toString(),
					Vocabulary.narra + Vocabulary.narraNames.Instant.toString(),
					"This propoerty supports the association of a temporal entity (instant or interval) to an event. Equivalent to the OWL Time property hasTime."
			);


			// Property cnt:chars
			//createDataPropertyWithDomainAndRange(
			//	Vocabulary.narra + Vocabulary.narraNames.chars.toString(),
			//	Vocabulary.narra + Vocabulary.narraNames.ContentAsText.toString(),
			//	XSDVocabulary.STRING.toString()
			//);

			
		


			// ////////////////////////////////////////////////////////////////
			// Declaration of equivalence axioms between narra classes and reference ontologies classes
			// /////////////////////////////////////////////////////////////// 
			
			// Equivalence axioms between Narrative Ontology classes and narra classes
			addEquivalentClassAxiom(Vocabulary.narrativeOnt + Vocabulary.narrativeOntologyNames.ActorWithRole.toString(), Vocabulary.narra + Vocabulary.narraNames.ActorWithRole.toString());
			addEquivalentClassAxiom(Vocabulary.narrativeOnt + Vocabulary.narrativeOntologyNames.Biography.toString(), Vocabulary.narra + Vocabulary.narraNames.Biography.toString());
			addEquivalentClassAxiom(Vocabulary.narrativeOnt + Vocabulary.narrativeOntologyNames.Fabula.toString(), Vocabulary.narra + Vocabulary.narraNames.Fabula.toString());
			addEquivalentClassAxiom(Vocabulary.narrativeOnt + Vocabulary.narrativeOntologyNames.Narration.toString(), Vocabulary.narra + Vocabulary.narraNames.Narration.toString());
			addEquivalentClassAxiom(Vocabulary.narrativeOnt + Vocabulary.narrativeOntologyNames.Narrative.toString(), Vocabulary.narra + Vocabulary.narraNames.Narrative.toString());
			addEquivalentClassAxiom(Vocabulary.narrativeOnt + Vocabulary.narrativeOntologyNames.Proposition.toString(), Vocabulary.narra + Vocabulary.narraNames.Proposition.toString());
			addEquivalentClassAxiom(Vocabulary.narrativeOnt + Vocabulary.narrativeOntologyNames.Role.toString(), Vocabulary.narra + Vocabulary.narraNames.Role.toString());
			
			addEquivalentObjectPropertyAxiom(Vocabulary.narrativeOnt + Vocabulary.narrativeOntologyNames.causallyDependsOn, Vocabulary.narra + Vocabulary.narraNames.causallyDependsOn);
			addEquivalentObjectPropertyAxiom(Vocabulary.narrativeOnt + Vocabulary.narrativeOntologyNames.hadParticipant, Vocabulary.narra + Vocabulary.narraNames.hadParticipant);
			addEquivalentObjectPropertyAxiom(Vocabulary.narrativeOnt + Vocabulary.narrativeOntologyNames.hasEntity, Vocabulary.narra + Vocabulary.narraNames.hasEntity);
			addEquivalentObjectPropertyAxiom(Vocabulary.narrativeOnt + Vocabulary.narrativeOntologyNames.hasRole, Vocabulary.narra + Vocabulary.narraNames.hasRole);
			addEquivalentObjectPropertyAxiom(Vocabulary.narrativeOnt + Vocabulary.narrativeOntologyNames.hasSource, Vocabulary.narra + Vocabulary.narraNames.hasSource);
			addEquivalentObjectPropertyAxiom(Vocabulary.narrativeOnt + Vocabulary.narrativeOntologyNames.hasSubject, Vocabulary.narra + Vocabulary.narraNames.hasSubject);
			addEquivalentObjectPropertyAxiom(Vocabulary.narrativeOnt + Vocabulary.narrativeOntologyNames.hasText, Vocabulary.narra + Vocabulary.narraNames.hasText);
			addEquivalentObjectPropertyAxiom(Vocabulary.narrativeOnt + Vocabulary.narrativeOntologyNames.hasTextFragment, Vocabulary.narra + Vocabulary.narraNames.hasTextFragment);
			addEquivalentObjectPropertyAxiom(Vocabulary.narrativeOnt + Vocabulary.narrativeOntologyNames.hasReference, Vocabulary.narra + Vocabulary.narraNames.hasReference);
			addEquivalentObjectPropertyAxiom(Vocabulary.narrativeOnt + Vocabulary.narrativeOntologyNames.isEntityOf, Vocabulary.narra + Vocabulary.narraNames.isEntityOf);
			addEquivalentObjectPropertyAxiom(Vocabulary.narrativeOnt + Vocabulary.narrativeOntologyNames.holdsBelief, Vocabulary.narra + Vocabulary.narraNames.holdsBelief);
			addEquivalentObjectPropertyAxiom(Vocabulary.narrativeOnt + Vocabulary.narrativeOntologyNames.instantEquals, Vocabulary.narra + Vocabulary.narraNames.instantEquals);
			addEquivalentObjectPropertyAxiom(Vocabulary.narrativeOnt + Vocabulary.narrativeOntologyNames.partOfNarrative, Vocabulary.narra + Vocabulary.narraNames.partOfNarrative);
			addEquivalentObjectPropertyAxiom(Vocabulary.narrativeOnt + Vocabulary.narrativeOntologyNames.propObject, Vocabulary.narra + Vocabulary.narraNames.propObject);
			addEquivalentObjectPropertyAxiom(Vocabulary.narrativeOnt + Vocabulary.narrativeOntologyNames.propPredicate, Vocabulary.narra + Vocabulary.narraNames.propPredicate);
			addEquivalentObjectPropertyAxiom(Vocabulary.narrativeOnt + Vocabulary.narrativeOntologyNames.propSubject, Vocabulary.narra + Vocabulary.narraNames.propSubject);
			addEquivalentObjectPropertyAxiom(Vocabulary.narrativeOnt + Vocabulary.narrativeOntologyNames.isAboutCountry, Vocabulary.narra + Vocabulary.narraNames.isAboutCountry);
			addEquivalentObjectPropertyAxiom(Vocabulary.narrativeOnt + Vocabulary.narrativeOntologyNames.isAboutLAU, Vocabulary.narra + Vocabulary.narraNames.isAboutLAU);
			addEquivalentObjectPropertyAxiom(Vocabulary.narrativeOnt + Vocabulary.narrativeOntologyNames.isPresentedBefore, Vocabulary.narra + Vocabulary.narraNames.isPresentedBefore);
			addEquivalentObjectPropertyAxiom(Vocabulary.narrativeOnt + Vocabulary.narrativeOntologyNames.hasNarration , Vocabulary.narra + Vocabulary.narraNames.hasNarration);
			addEquivalentObjectPropertyAxiom(Vocabulary.narrativeOnt + Vocabulary.narrativeOntologyNames.hasFabula , Vocabulary.narra + Vocabulary.narraNames.hasFabula);
			addEquivalentDataPropertyAxiom(Vocabulary.narrativeOnt + Vocabulary.narrativeOntologyNames.hasDescription, Vocabulary.narra + Vocabulary.narraNames.hasDescription);
			
			
			// Equivalence axioms between CIDOC CRM classes and narra classes
			addEquivalentClassAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.E1_CRM_Entity.toString(), Vocabulary.narra + Vocabulary.narraNames.Entity.toString());
			addEquivalentClassAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.E41_Appellation.toString(), Vocabulary.narra + Vocabulary.narraNames.Appellation.toString());
			addEquivalentClassAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.E7_Activity.toString(), Vocabulary.narra + Vocabulary.narraNames.Activity.toString());
			addEquivalentClassAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.E65_Creation.toString(), Vocabulary.narra + Vocabulary.narraNames.Creation.toString());
			addEquivalentClassAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.E39_Actor.toString(), Vocabulary.narra + Vocabulary.narraNames.Actor.toString());
			addEquivalentClassAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.E5_Event.toString(), Vocabulary.narra + Vocabulary.narraNames.Event.toString());
			addEquivalentClassAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.E53_Place.toString(), Vocabulary.narra + Vocabulary.narraNames.Place.toString());
			addEquivalentClassAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.E18_Physical_Thing.toString(), Vocabulary.narra + Vocabulary.narraNames.Physical_Thing.toString());
			addEquivalentClassAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.E73_Information_Object.toString(), Vocabulary.narra + Vocabulary.narraNames.Information_Object.toString());
			addEquivalentClassAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.E77_Persistent_Item.toString(), Vocabulary.narra + Vocabulary.narraNames.Persistent_Item.toString());
			addEquivalentClassAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.E94_Space_Primitive.toString(),Vocabulary.narra + Vocabulary.narraNames.Space_Primitive.toString());
			addEquivalentClassAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.E36_Visual_Item.toString(),Vocabulary.narra + Vocabulary.narraNames.Visual_Item.toString());
			addEquivalentClassAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.E52_Time_Span.toString(),Vocabulary.narra + Vocabulary.narraNames.Time_Span.toString());
			addEquivalentClassAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.E21_Person.toString(),Vocabulary.narra + Vocabulary.narraNames.Person.toString());
			//addEquivalentClassAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.E19_Physical_Object.toString(),Vocabulary.narra + Vocabulary.narraNames.Physical_Object.toString());
			addEquivalentClassAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.E89_Propositional_Object.toString(),Vocabulary.narra + Vocabulary.narraNames.Propositional_Object.toString());
			addEquivalentClassAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.E65_Creation.toString(),Vocabulary.narra + Vocabulary.narraNames.Creation.toString());
			addEquivalentClassAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.E28_Conceptual_Object.toString(),Vocabulary.narra + Vocabulary.narraNames.Conceptual_Object.toString());
			addEquivalentClassAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.E42_Identifier.toString(),Vocabulary.narra + Vocabulary.narraNames.Identifier.toString());
			addEquivalentClassAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.E90_Symbolic_Object.toString(),Vocabulary.narra + Vocabulary.narraNames.Symbolic_Object.toString());

			// Equivalence axioms between CRMinf and CRMsci classes and narra classes
			addEquivalentClassAxiom(Vocabulary.crmsci + Vocabulary.crmsciNames.S15_Observable_Entity.toString(), Vocabulary.narra + Vocabulary.narraNames.Observable_Entity.toString());
			addEquivalentClassAxiom(Vocabulary.crmsci + Vocabulary.crmsciNames.S4_Observation.toString(), Vocabulary.narra + Vocabulary.narraNames.Observation.toString());
			addEquivalentClassAxiom(Vocabulary.crminf + Vocabulary.crminfNames.I2_Belief.toString(), Vocabulary.narra + Vocabulary.narraNames.Belief.toString());
			addEquivalentClassAxiom(Vocabulary.crminf + Vocabulary.crminfNames.I5_Inference_Making.toString(), Vocabulary.narra + Vocabulary.narraNames.Inference_Making.toString());
			addEquivalentClassAxiom(Vocabulary.crminf + Vocabulary.crminfNames.I4_Proposition_Set.toString(), Vocabulary.narra + Vocabulary.narraNames.Proposition_Set.toString());
			

			// Equivalence axioms between CRMgeo/geoSPARQL classes and narra classes
			addEquivalentClassAxiom(Vocabulary.crmgeo + Vocabulary.crmgeoNames.SP2_Phenomenal_Place.toString(), Vocabulary.narra + Vocabulary.narraNames.Phenomenal_Place.toString());
			addEquivalentClassAxiom(Vocabulary.crmgeo + Vocabulary.crmgeoNames.SP4_Spatial_Coordinate_Reference_System.toString(), Vocabulary.narra + Vocabulary.narraNames.Spatial_Coordinate_Reference_System.toString());
			addEquivalentClassAxiom(Vocabulary.crmgeo + Vocabulary.crmgeoNames.SP5_Geometric_Place_Expression.toString(), Vocabulary.narra + Vocabulary.narraNames.Geometric_Place_Expression.toString());
			addEquivalentClassAxiom(Vocabulary.crmgeo + Vocabulary.crmgeoNames.SP3_Reference_Space.toString(), Vocabulary.narra + Vocabulary.narraNames.Reference_Space.toString());
			addEquivalentClassAxiom(Vocabulary.geo + Vocabulary.geoNames.Feature.toString(), Vocabulary.narra + Vocabulary.narraNames.Feature.toString());
			addEquivalentClassAxiom(Vocabulary.geo + Vocabulary.geoNames.Geometry.toString(), Vocabulary.narra + Vocabulary.narraNames.Geometry.toString());
			
			// Equivalence axioms between Time Ontology in OWL classes and narra classes
			addEquivalentClassAxiom(Vocabulary.time + Vocabulary.timeNames.Instant.toString(), Vocabulary.narra + Vocabulary.narraNames.Instant.toString());

			// ////////////////////////////////////////////////////////////////
			// Declaration of equivalence axioms between narra classes and reference ontologies classes
			// /////////////////////////////////////////////////////////////// 

			// CRM Object Properties
			addEquivalentObjectPropertyAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.P1_is_identified_by.toString(), Vocabulary.narra + Vocabulary.narraNames.is_identified_by.toString());
			addEquivalentObjectPropertyAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.P14_carried_out_by.toString(), Vocabulary.narra + Vocabulary.narraNames.carried_out_by.toString());
			addEquivalentDataPropertyAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.P3_has_note.toString(), Vocabulary.narra + Vocabulary.narraNames.has_note.toString());
			addEquivalentObjectPropertyAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.P4_has_time_span.toString(), Vocabulary.narra + Vocabulary.narraNames.has_time_span.toString());
			addEquivalentObjectPropertyAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.P12_occurred_in_the_presence_of.toString(), Vocabulary.narra + Vocabulary.narraNames.occurred_in_the_presence_of.toString());
			addEquivalentObjectPropertyAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.P67_refers_to.toString(), Vocabulary.narra + Vocabulary.narraNames.refers_to.toString());
			addEquivalentObjectPropertyAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.P94_has_created.toString(), Vocabulary.narra + Vocabulary.narraNames.has_created.toString());
			addEquivalentObjectPropertyAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.P48_has_preferred_identifier.toString(), Vocabulary.narra + Vocabulary.narraNames.has_preferred_identifier.toString());
			addEquivalentObjectPropertyAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.P106_is_composed_of.toString(), Vocabulary.narra + Vocabulary.narraNames.is_composed_of.toString());
			addEquivalentObjectPropertyAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.P7_took_place_at.toString(), Vocabulary.narra + Vocabulary.narraNames.took_place_at.toString());
			addEquivalentObjectPropertyAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.P9_consists_of.toString(), Vocabulary.narra + Vocabulary.narraNames.consists_of.toString());
			addEquivalentObjectPropertyAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.P129_is_about.toString(), Vocabulary.narra + Vocabulary.narraNames.is_about.toString());
			addEquivalentObjectPropertyAxiom(Vocabulary.ecrm + Vocabulary.ecrmNames.P52_has_current_owner.toString(), Vocabulary.narra + Vocabulary.narraNames.hasCurrentOwner.toString());
			
			// CRMinf and CRMsci Object Properties
			addEquivalentObjectPropertyAxiom(Vocabulary.crmsci + Vocabulary.crmsciNames.O8_observed.toString(), Vocabulary.narra + Vocabulary.narraNames.observed.toString());
			addEquivalentObjectPropertyAxiom(Vocabulary.crmsci + Vocabulary.crmsciNames.O16_observed_value.toString(), Vocabulary.narra + Vocabulary.narraNames.observed_value.toString());
			addEquivalentObjectPropertyAxiom(Vocabulary.crminf + Vocabulary.crminfNames.J1_was_premise_for.toString(), Vocabulary.narra + Vocabulary.narraNames.was_premise_for.toString());
			addEquivalentObjectPropertyAxiom(Vocabulary.crminf + Vocabulary.crminfNames.J2_concluded_that.toString(), Vocabulary.narra + Vocabulary.narraNames.concluded_that.toString());
			addEquivalentObjectPropertyAxiom(Vocabulary.crminf + Vocabulary.crminfNames.J4_that.toString(), Vocabulary.narra + Vocabulary.narraNames.that.toString());

			// CRMgeo Object Properties
			addEquivalentObjectPropertyAxiom(Vocabulary.crmgeo + Vocabulary.crmgeoNames.Q7_describes.toString(), Vocabulary.narra + Vocabulary.narraNames.describes.toString());
			addEquivalentObjectPropertyAxiom(Vocabulary.crmgeo + Vocabulary.crmgeoNames.Q5_defined_in.toString(), Vocabulary.narra + Vocabulary.narraNames.defined_in.toString());
			addEquivalentObjectPropertyAxiom(Vocabulary.crmgeo + Vocabulary.crmgeoNames.Q9_is_expressed_in_terms_of.toString(), Vocabulary.narra + Vocabulary.narraNames.is_expressed_in_terms_of.toString());

			// GeoSPARQL Object Properties		
			addEquivalentObjectPropertyAxiom(Vocabulary.geo + Vocabulary.geoNames.hasGeometry.toString(), Vocabulary.narra + Vocabulary.narraNames.hasGeometry.toString());
			addEquivalentObjectPropertyAxiom(Vocabulary.geo + Vocabulary.geoNames.hasDefaultGeometry.toString(), Vocabulary.narra + Vocabulary.narraNames.hasDefaultGeometry.toString());

			addEquivalentDataPropertyAxiom(Vocabulary.geo + Vocabulary.geoNames.asWKT.toString(), Vocabulary.narra + Vocabulary.narraNames.asWKT.toString());
			addEquivalentDataPropertyAxiom(Vocabulary.geo + Vocabulary.geoNames.hasSerialization.toString(), Vocabulary.narra + Vocabulary.narraNames.hasSerialization.toString());

			// Time Ontology in OWL Object Properties
			addEquivalentObjectPropertyAxiom(Vocabulary.time + Vocabulary.timeNames.before.toString(), Vocabulary.narra + Vocabulary.narraNames.before.toString());
			addEquivalentObjectPropertyAxiom(Vocabulary.time + Vocabulary.timeNames.after.toString(), Vocabulary.narra + Vocabulary.narraNames.after.toString());
			addEquivalentObjectPropertyAxiom(Vocabulary.time + Vocabulary.timeNames.hasTime.toString(), Vocabulary.narra + Vocabulary.narraNames.hasTime.toString());
			addEquivalentDataPropertyAxiom(Vocabulary.time + Vocabulary.timeNames.inXSDDate.toString(), Vocabulary.narra + Vocabulary.narraNames.inXSDDate.toString());

			// CNT Data Properties
			//addEquivalentDataPropertyAxiom(Vocabulary.cnt + Vocabulary.cntNames.chars.toString(), Vocabulary.narra + Vocabulary.narraNames.chars.toString());

			// ////////////////////////////////////////////////////////////////
			// HDT 1.1 and Narratia extension
			// ////////////////////////////////////////////////////////////////

			// Supporting classes: reuse the existing narrative vocabulary.
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Thing,
				"This general class comprises discrete, identifiable, instances of Persistent Item that are documented as single units, that either consist of matter or depend on being carried by matter and are characterized by relative stability. Equivalent to the CRM class E70 Thing.",
				Vocabulary.narra + Vocabulary.narraNames.Persistent_Item);
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Type,
				"This class comprises concepts denoted by terms from thesauri and controlled vocabularies used to characterize and classify instances of classes. Equivalent to the CRM class E55 Type.",
				Vocabulary.narra + Vocabulary.narraNames.Conceptual_Object);
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Group,
				"This class comprises any gatherings or organizations of human individuals or groups that act collectively or in a similar way due to any form of unifying relationship. Equivalent to the CRM class E74 Group.",
				Vocabulary.narra + Vocabulary.narraNames.Actor);
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Document,
				"This class encompasses identifiable immaterial entities that express propositions concerning reality. Equivalent to the CRM class E31 Document",
				Vocabulary.narra + Vocabulary.narraNames.Information_Object);
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Digital_Object,
				"Equivalent to the CRMdig class D1 Digital Object.",
				Vocabulary.narra + Vocabulary.narraNames.Information_Object);
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Data_Object,
				".",
				Vocabulary.narra + Vocabulary.narraNames.Digital_Object);
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Data_Object,
				"This class comprises instancesthat are the result of measurements or other observations and/or their algorithmic evaluation in the form of structured data, such as encoded formal propositions, CSV files or equivalent representations. Equivalent to the CRMdig class D9 Data Object",
				Vocabulary.narra + Vocabulary.narraNames.Document);

			// Digital regions, including parts of 3D models.
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Digital_Area,
				"Equivalent to CRMdig D35 Area: an identifiable region of interest in a digital object, including a 3D model. It can be linked from the containing model through is_composed_of.",
				Vocabulary.narra + Vocabulary.narraNames.Digital_Object);

			// HDT classes, including the immediate digital superclasses.
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Heritage_Entity,
				"The class comprises tangible and intangible CH entities of the real world declared as valuable because of their contribution to society, knowledge and/or culture. Equivalent to the HDT class HC1 Heritage Entity.",
				Vocabulary.narra + Vocabulary.narraNames.Thing);
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Heritage_Digital_Twin,
				"Equivalent to the HDT class HC2 Heritage Digital Twin.",
				Vocabulary.narra + Vocabulary.narraNames.Volatile_Digital_Object);
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Tangible_Heritage_Entity,
				"This class comprises tangible, material entities of the real world, movable objects (e.g. artistic, archaeological, or cultural) and immovable (built heritage e.g. buildings monuments, cities etc.), regarded as valuable because of their contribution to society, knowledge and/or culture. Equivalent to the HDT class HC3 Tangible Heritage Entity",
				Vocabulary.narra + Vocabulary.narraNames.Heritage_Entity);
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Tangible_Heritage_Entity,
				".",
				Vocabulary.narra + Vocabulary.narraNames.Physical_Thing);
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Intangible_Heritage_Entity,
				".",
				Vocabulary.narra + Vocabulary.narraNames.Heritage_Entity);
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Intangible_Heritage_Entity,
				"This class comprises expressions and declarations of cultural events, specific communication means, traditions and practices having particular social, historical and cultural significance, including practices and expressions, memories and oral traditions about events, things, people. Equivalent to the HDT class HC4 Intangible Heritage Entity",
				Vocabulary.narra + Vocabulary.narraNames.Propositional_Object);
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Digital_Representation,
				"This class encompasses digital representations of a crmsci Observable Entity. These representations include images, 3D models, audio recordings and videos of objects, sites, scenes or paper documents. Equivalent to the HDT class HC5 Digital Representation",
				Vocabulary.narra + Vocabulary.narraNames.Data_Object);
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Digital_Audiovisual_Object,
				"This class comprises digital visual objects, such as photos, videos, special imagery (e.g. hyper spectral, X-ray images, chemical-physical spectra, etc.), intended to become part of the Heritage Digital Twin of an Heritage Entity. Equivalent to the HDT class HC7 Digital Audiovisual Object.",
				Vocabulary.narra + Vocabulary.narraNames.Digital_Representation);
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Model_3D,
				"This class is used to describe in detail the 3D model of an Heritage Entity. Equivalent to the HDT class HC8 3D Model.",
				Vocabulary.narra + Vocabulary.narraNames.Digital_Representation);
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Volatile_Digital_Object,
				"This class comprises instances of a digital object whose content is subject to continuous change, not requiring specific notification or archiving of intermediate state, but which can be considered as one and the same with regards to its provenance, curating authority and the curation plan that determines its information, goal and subject coverage. Equivalent to the HDT class HC14 Volatile Digital Object.",
				Vocabulary.narra + Vocabulary.narraNames.Digital_Object);
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Persistent_Digital_Object,
				"This class comprises instances of digital objects that are the result of a distinct creation moment in which the entirety of the digital object’s content was established and encoded at bit level, whether the creation moment is known or not. Equivalent to the HDT class HC15 Persistent Digital Object.",
				Vocabulary.narra + Vocabulary.narraNames.Digital_Object);
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Heritage_Proposition_Set,
				".",
				Vocabulary.narra + Vocabulary.narraNames.Persistent_Digital_Object);
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Heritage_Proposition_Set,
				"The class comprises content units defined as sets of propositions that are formally encoded in a knowledge representation language. A heritage proposition set is also a CRMinf proposition set. Equivalent to the HDT class HC16 Heritage Proposition Set.",
				Vocabulary.narra + Vocabulary.narraNames.Proposition_Set);
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Provenance_Statement,
				"This class comprises statements about the provenance of instances of E70 Thing existing at the time of making the provenance statements. Equivalent to the HDT class HC18 Provenance Statement.",
				Vocabulary.narra + Vocabulary.narraNames.Heritage_Proposition_Set);
			createClassWithDescription(
			Vocabulary.narra + Vocabulary.narraNames.Provenance_Assessment,
			"This class comprises activities of making arguments and concluding on the likely provenance of instances of E70 Thing existing at the time of the assessment, or about provenance of things referred to or represented by existing information objects, and subsequent references. Equivalent to the HDT class HC19 Provenance Assessment."
			);
			
			
			// Narratia support hierarchy: physical carriers and symbolic content stay distinct.

			createClassWithDescriptionAndSuperclass(Vocabulary.narra + Vocabulary.narraNames.Physical_Human_Made_Thing,
				"Equivalent to CRM E24 Physical Human-Made Thing.", Vocabulary.narra + Vocabulary.narraNames.Physical_Thing);
			
			createClassWithDescriptionAndSuperclass(Vocabulary.narra + Vocabulary.narraNames.Physical_Feature,
				"This class comprises identifiable features that are physically attached in an integral way to particular physical objects. Equivalent to CRM E26 Physical Feature.", Vocabulary.narra + Vocabulary.narraNames.Physical_Thing);
			createClassWithDescriptionAndSuperclass(Vocabulary.narra + Vocabulary.narraNames.Site,
				".", Vocabulary.narra + Vocabulary.narraNames.Physical_Feature);
			createClassWithDescriptionAndSuperclass(Vocabulary.narra + Vocabulary.narraNames.Site,
				"This class describes constellations of matter on the surface of the Earth or other celestial body, which can be represented by photographs, paintings, and maps. Equivalent to CRM E27 Site. Sites are treated as tangible heritage in the Narratia application profile.", Vocabulary.narra + Vocabulary.narraNames.Tangible_Heritage_Entity);
			createClassWithDescriptionAndSuperclass(Vocabulary.narra + Vocabulary.narraNames.Linguistic_Object,
				"This class comprises identifiable expressions in natural language or languages. Equivalent to CRM E33 Linguistic Object.", Vocabulary.narra + Vocabulary.narraNames.Information_Object);
			createClassWithDescriptionAndSuperclass(Vocabulary.narra + Vocabulary.narraNames.Visual_Item,
				"This class comprises the intellectual or conceptual aspects of recognisable marks and images. Equivalent to the CRM class E36 Visual Item", Vocabulary.narra + Vocabulary.narraNames.Information_Object);
			createClassWithDescriptionAndSuperclass(Vocabulary.narra + Vocabulary.narraNames.Mark,
				"This class comprises symbols, signs, signatures, or short texts. Equivalent to CRM E37 Mark.", Vocabulary.narra + Vocabulary.narraNames.Visual_Item);
			createClassWithDescriptionAndSuperclass(Vocabulary.narra + Vocabulary.narraNames.Inscription,
				".", Vocabulary.narra + Vocabulary.narraNames.Linguistic_Object);
			createClassWithDescriptionAndSuperclass(Vocabulary.narra + Vocabulary.narraNames.Inscription,
				"This class comprises recognisable texts that can be attached to instances of Epigraph. Equivalent to CRM E34 Inscription.", Vocabulary.narra + Vocabulary.narraNames.Mark);
			createClassWithDescriptionAndSuperclass(Vocabulary.narra + Vocabulary.narraNames.Material,
				"This class is a specialization of Type and comprises the concepts of materials. Equivalent to CRM E57 Material.", Vocabulary.narra + Vocabulary.narraNames.Type);
			addEquivalentClassAxiom(Vocabulary.ecrm + Vocabulary.crmNames.E24_Physical_Man_Made_Thing, Vocabulary.narra + Vocabulary.narraNames.Physical_Human_Made_Thing);
			addEquivalentClassAxiom(Vocabulary.ecrm + Vocabulary.crmNames.E26_Physical_Feature, Vocabulary.narra + Vocabulary.narraNames.Physical_Feature);
			addEquivalentClassAxiom(Vocabulary.ecrm + Vocabulary.crmNames.E27_Site, Vocabulary.narra + Vocabulary.narraNames.Site);
			addEquivalentClassAxiom(Vocabulary.ecrm + Vocabulary.crmNames.E33_Linguistic_Object, Vocabulary.narra + Vocabulary.narraNames.Linguistic_Object);
			addEquivalentClassAxiom(Vocabulary.ecrm + Vocabulary.crmNames.E34_Inscription, Vocabulary.narra + Vocabulary.narraNames.Inscription);
			addEquivalentClassAxiom(Vocabulary.ecrm + Vocabulary.crmNames.E37_Mark, Vocabulary.narra + Vocabulary.narraNames.Mark);
			addEquivalentClassAxiom(Vocabulary.ecrm + Vocabulary.crmNames.E57_Material, Vocabulary.narra + Vocabulary.narraNames.Material);

			// Narratia application classes, with no equivalence to broader reference classes.
			createClassWithDescriptionAndSuperclass(Vocabulary.narra + Vocabulary.narraNames.Building,
				"A building regarded as a tangible heritage entity built by humans.", Vocabulary.narra + Vocabulary.narraNames.Tangible_Heritage_Entity);
			createClassWithDescriptionAndSuperclass(Vocabulary.narra + Vocabulary.narraNames.Building,
				"Buildings are physical human-made things.", Vocabulary.narra + Vocabulary.narraNames.Physical_Human_Made_Thing);
			createClassWithDescriptionAndSuperclass(Vocabulary.narra + Vocabulary.narraNames.Church,
				"A building constructed or adapted for Christian worship, which may also serve ceremonial and community functions.", Vocabulary.narra + Vocabulary.narraNames.Building);
			createClassWithDescriptionAndSuperclass(Vocabulary.narra + Vocabulary.narraNames.Castle,
				"Building or complex of buildings originally constructed as a fortified residence, combining residential and defensive functions.", Vocabulary.narra + Vocabulary.narraNames.Building);
			createClassWithDescriptionAndSuperclass(Vocabulary.narra + Vocabulary.narraNames.Monastery,
				"A building or complex of buildings constructed or adapted to accommodate a religious community.", Vocabulary.narra + Vocabulary.narraNames.Building);
			createClassWithDescriptionAndSuperclass(Vocabulary.narra + Vocabulary.narraNames.Epigraph,
				".", Vocabulary.narra + Vocabulary.narraNames.Tangible_Heritage_Entity);
			createClassWithDescriptionAndSuperclass(Vocabulary.narra + Vocabulary.narraNames.Epigraph,
				"A tangible heritage entity bearing an inscription, such as an engraved, carved or incised text, typically intended to commemorate, identify, dedicate or convey information. This definition refers to the physical object bearing the inscription", Vocabulary.narra + Vocabulary.narraNames.Physical_Human_Made_Thing);
			createClassWithDescriptionAndSuperclass(Vocabulary.narra + Vocabulary.narraNames.RockEngraving,
				"A physical human-made thing created by carving, incising or pecking a rock surface. As a tangible entity, it is distinct from the immaterial visual item it displays.", Vocabulary.narra + Vocabulary.narraNames.Tangible_Heritage_Entity);
			createClassWithDescriptionAndSuperclass(Vocabulary.narra + Vocabulary.narraNames.RockEngraving,
				".", Vocabulary.narra + Vocabulary.narraNames.Physical_Human_Made_Thing);

			createObjPropertyWithDomainRangeAndDescription(Vocabulary.narra + Vocabulary.narraNames.is_physically_composed_of,
				Vocabulary.narra + Vocabulary.narraNames.Physical_Thing, Vocabulary.narra + Vocabulary.narraNames.Physical_Thing,
				"This property associates an instance of E18 Physical Thing with another instance of Physical Thing that forms part of it. Equivalent to CRM P46 is composed of.");
			createObjPropertyWithDomainRangeAndDescription(Vocabulary.narra + Vocabulary.narraNames.carries,
				Vocabulary.narra + Vocabulary.narraNames.Physical_Thing, Vocabulary.narra + Vocabulary.narraNames.Symbolic_Object,
				"This property identifies an instance Symbolic Object carried by an instance of Physical Thing. Equivalent to CRM P128 carries.");
			createObjPropertyWithDomainRangeAndDescription(Vocabulary.narra + Vocabulary.narraNames.shows_visual_item,
				Vocabulary.narra + Vocabulary.narraNames.Physical_Human_Made_Thing, Vocabulary.narra + Vocabulary.narraNames.Visual_Item,
				"This property documents an instance of Visual Item shown by an instance of Physical Human-Made Thing. Equivalent to CRM P65 shows visual item.");
			createObjPropertyWithDomainRangeAndDescription(Vocabulary.narra + Vocabulary.narraNames.shows_features_of,
				Vocabulary.narra + Vocabulary.narraNames.Thing, Vocabulary.narra + Vocabulary.narraNames.Thing,
				"This property generalises the notions of “copy of” and “similar to” into a directed relationship, where the domain expresses the derivative or influenced item and the range the source or influencing item, if such a direction can be established. Equivalent to CRM P130 shows features of, superproperty of carries.");
			addEquivalentObjectPropertyAxiom(Vocabulary.ecrm + Vocabulary.crmNames.P46_is_composed_of, Vocabulary.narra + Vocabulary.narraNames.is_physically_composed_of);
			addEquivalentObjectPropertyAxiom(Vocabulary.ecrm + Vocabulary.crmNames.P128_carries, Vocabulary.narra + Vocabulary.narraNames.carries);
			addEquivalentObjectPropertyAxiom(Vocabulary.ecrm + Vocabulary.crmNames.P65_shows_visual_item, Vocabulary.narra + Vocabulary.narraNames.shows_visual_item);
			addEquivalentObjectPropertyAxiom(Vocabulary.ecrm + Vocabulary.crmNames.P130_shows_features_of, Vocabulary.narra + Vocabulary.narraNames.shows_features_of);
			createObjectPropertySuperproperty(Vocabulary.narra + Vocabulary.narraNames.shows_visual_item, Vocabulary.narra + Vocabulary.narraNames.carries);
			createObjectPropertySuperproperty(Vocabulary.narra + Vocabulary.narraNames.carries, Vocabulary.narra + Vocabulary.narraNames.shows_features_of);
			manager.addAxiom(model, dataFactory.getOWLTransitiveObjectPropertyAxiom(
				dataFactory.getOWLObjectProperty(IRI.create(Vocabulary.narra + Vocabulary.narraNames.is_physically_composed_of))));

			// Existence events: retain the general CRM domains, including conceptual persistent items.
			createClassWithDescriptionAndSuperclass(Vocabulary.narra + Vocabulary.narraNames.Temporal_Entity,
				"This class represents phenomena (such as periods, events, and states) occurring over a limited, contiguous extent in time. Equivalent to CRM E2 Temporal Entity.", Vocabulary.narra + Vocabulary.narraNames.Entity);
			createClassWithDescriptionAndSuperclass(Vocabulary.narra + Vocabulary.narraNames.Spacetime_Volume,
				"This class represents four-dimensional, possibly fuzzy point sets (volumes) in physical spacetime, regardless of their geometric form. Equivalent to CRM E92 Spacetime Volume.", Vocabulary.narra + Vocabulary.narraNames.Entity);
			addEquivalentClassAxiom(Vocabulary.narra + Vocabulary.narraNames.Temporal_Entity, Vocabulary.ecrm + Vocabulary.crmNames.E2_Temporal_Entity);
			addEquivalentClassAxiom(Vocabulary.narra + Vocabulary.narraNames.Spacetime_Volume, Vocabulary.ecrm + Vocabulary.crmNames.E92_Spacetime_Volume);
			createClassWithDescriptionAndSuperclass(Vocabulary.narra + Vocabulary.narraNames.Period,
				"This class comprises sets of coherent phenomena or cultural manifestations occurring in time and space. Equivalent to the CRM class E4 Period.", Vocabulary.narra + Vocabulary.narraNames.Temporal_Entity);
			createClassWithDescriptionAndSuperclass(Vocabulary.narra + Vocabulary.narraNames.Period,
					".", Vocabulary.narra + Vocabulary.narraNames.Spacetime_Volume);
			createClassWithDescriptionAndSuperclass(Vocabulary.narra + Vocabulary.narraNames.Period,
				"Periods are spacetime volumes.", Vocabulary.narra + Vocabulary.narraNames.Spacetime_Volume);
			addEquivalentClassAxiom(Vocabulary.narra + Vocabulary.narraNames.Period, Vocabulary.ecrm + Vocabulary.ecrmNames.E4_Period);
			createClassWithDescriptionAndSuperclass(Vocabulary.narra + Vocabulary.narraNames.Beginning_of_Existence,
				"This class represents an event bringing a persistent item into existence. Equivalent to CRM E63 Beginning of Existence.", Vocabulary.narra + Vocabulary.narraNames.Event);
			createClassWithDescriptionAndSuperclass(Vocabulary.narra + Vocabulary.narraNames.End_of_Existence,
				"This class represents an event ending the existence of a persistent item. Equivalent to CRM E64 End of Existence.", Vocabulary.narra + Vocabulary.narraNames.Event);
			addEquivalentClassAxiom(Vocabulary.narra + Vocabulary.narraNames.Beginning_of_Existence, Vocabulary.ecrm + Vocabulary.crmNames.E63_Beginning_of_Existence);
			addEquivalentClassAxiom(Vocabulary.narra + Vocabulary.narraNames.End_of_Existence, Vocabulary.ecrm + Vocabulary.crmNames.E64_End_of_Existence);
			createObjPropertyWithDomainRangeAndDescription(Vocabulary.narra + Vocabulary.narraNames.was_brought_into_existence_by,
				Vocabulary.narra + Vocabulary.narraNames.Persistent_Item, Vocabulary.narra + Vocabulary.narraNames.Beginning_of_Existence,
				"This property links a persistent item to the event that brought it into existence. Equivalent to CRM P92i was brought into existence by.");
			createObjPropertyWithDomainRangeAndDescription(Vocabulary.narra + Vocabulary.narraNames.was_taken_out_of_existence_by,
				Vocabulary.narra + Vocabulary.narraNames.Persistent_Item, Vocabulary.narra + Vocabulary.narraNames.End_of_Existence,
				"This property links a persistent item to the event that ended its existence. Equivalent to CRM P93i was taken out of existence by.");
			addEquivalentObjectPropertyAxiom(Vocabulary.narra + Vocabulary.narraNames.was_brought_into_existence_by, Vocabulary.ecrm + Vocabulary.crmNames.P92i_was_brought_into_existence_by);
			addEquivalentObjectPropertyAxiom(Vocabulary.narra + Vocabulary.narraNames.was_taken_out_of_existence_by, Vocabulary.ecrm + Vocabulary.crmNames.P93i_was_taken_out_of_existence_by);
			manager.addAxiom(model, dataFactory.getOWLInverseObjectPropertiesAxiom(
				dataFactory.getOWLObjectProperty(IRI.create(Vocabulary.narra + Vocabulary.narraNames.was_brought_into_existence_by)),
				dataFactory.getOWLObjectProperty(IRI.create(Vocabulary.ecrm + Vocabulary.crmNames.P92_brought_into_existence))));
			manager.addAxiom(model, dataFactory.getOWLInverseObjectPropertiesAxiom(
				dataFactory.getOWLObjectProperty(IRI.create(Vocabulary.narra + Vocabulary.narraNames.was_taken_out_of_existence_by)),
				dataFactory.getOWLObjectProperty(IRI.create(Vocabulary.ecrm + Vocabulary.crmNames.P93_took_out_of_existence))));
			createObjPropertyWithDomainRangeAndDescription(Vocabulary.narra + Vocabulary.narraNames.falls_within,
				Vocabulary.narra + Vocabulary.narraNames.Spacetime_Volume, Vocabulary.narra + Vocabulary.narraNames.Spacetime_Volume,
				"Equivalent to CRM P10 falls within. The equivalence also applies these classifications to uses of P10.");
			addEquivalentObjectPropertyAxiom(Vocabulary.narra + Vocabulary.narraNames.falls_within,
				Vocabulary.ecrm + Vocabulary.crmNames.P10_falls_within);
			manager.addAxiom(model, dataFactory.getOWLTransitiveObjectPropertyAxiom(
				dataFactory.getOWLObjectProperty(IRI.create(Vocabulary.narra + Vocabulary.narraNames.falls_within))));

			// HDT object properties with their original domains and ranges.
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.has_digital_twin,
				Vocabulary.narra + Vocabulary.narraNames.Heritage_Entity,
				Vocabulary.narra + Vocabulary.narraNames.Heritage_Digital_Twin,
				"This property links an instance of Heritage Entity with an instance of its related Heritage Digital Twin in a given system. Equivalent to HDT HP1 has digital twin.");
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.has_story,
				Vocabulary.narra + Vocabulary.narraNames.Heritage_Entity,
				Vocabulary.narra + Vocabulary.narraNames.Narrative,
				"This property links an instance of Heritage Entity with an instance of a Narrative that refers to it. Equivalent to HDT HP2 has story.");
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.has_intangible_heritage_entity,
				Vocabulary.narra + Vocabulary.narraNames.Tangible_Heritage_Entity,
				Vocabulary.narra + Vocabulary.narraNames.Intangible_Heritage_Entity,
				"This property associates an instance of HC3 Tangible Heritage Entity with its intangible heritage entities, i.e. the cultural, social and historical value it incorporates. Equivalent to HDT HP5 has intangible heritage entity.");
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.has_manifestation_event,
				Vocabulary.narra + Vocabulary.narraNames.Intangible_Heritage_Entity,
				Vocabulary.narra + Vocabulary.narraNames.Event,
				"This property associates an instance of Intangible Heritage Entity with the instances of the Event through which the intangible entity manifests itself in the physical world. Equivalent to HDT HP6 has manifestation event");
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.is_visual_representation_of,
				Vocabulary.narra + Vocabulary.narraNames.Digital_Audiovisual_Object,
				Vocabulary.narra + Vocabulary.narraNames.Observable_Entity,
				"This property associates an instance of Observable Entity with instances of Digital Audiovisual Object in which it is visually represented. Equivalent to HDT HP9 is visual representation of.");
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.is_3D_representation_output_of,
				Vocabulary.narra + Vocabulary.narraNames.Model_3D,
				Vocabulary.narra + Vocabulary.narraNames.Heritage_Entity,
				"This property associates an instance of Heritage Entity with instances of 3D Model in which it is digitised and represented. Equivalent to HDT HP21 is 3D representation output of.");
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.digitally_represents,
				Vocabulary.narra + Vocabulary.narraNames.Digital_Representation,
				Vocabulary.narra + Vocabulary.narraNames.Observable_Entity,
				"This property associates an instance of Observable Entity with instances of Digital Representation in which it is digitally represented. Equivalent to HDT HP22 represents, a subproperty of CRM P138 represents.");
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.contains,
				Vocabulary.narra + Vocabulary.narraNames.Heritage_Digital_Twin,
				Vocabulary.narra + Vocabulary.narraNames.Heritage_Proposition_Set,
				"This property associates an instance of Heritage Digital Twin with an instance of Heritage Proposition Set. Equivalent to HDT HP33 contains.");
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.is_about_the_provenance_of,
				Vocabulary.narra + Vocabulary.narraNames.Provenance_Statement,
				Vocabulary.narra + Vocabulary.narraNames.Thing,
				"Equivalent to HDT HP36 is about the provenance of.");
			
			createObjPropertyWithDomainRangeAndDescription(
					Vocabulary.narra + Vocabulary.narraNames.concluded_provenance ,
					Vocabulary.narra + Vocabulary.narraNames.Provenance_Assessment ,
					Vocabulary.narra + Vocabulary.narraNames.Provenance_Statement ,
					"This property associates an instance of HC18 Provenance Statement that constitutes the conclusion of the provenance. Equivalent to HDT property HP37 concluded provenance");

			// Additional CRM properties used by the diagram and the HDT property hierarchy.
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.has_type,
				Vocabulary.narra + Vocabulary.narraNames.Entity,
				Vocabulary.narra + Vocabulary.narraNames.Type,
				"This property allows sub-typing of entities –a form of specialisation – through the use of a terminological hierarchy, or thesaurus. Equivalent to CRM P2 has type.");
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.has_former_or_current_location,
				Vocabulary.narra + Vocabulary.narraNames.Physical_Thing,
				Vocabulary.narra + Vocabulary.narraNames.Place,
				"This property identifies an instance of Place as the former or current location of an instance of Physical Thing. Equivalent to CRM P53 has former or current location.");
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.has_current_or_former_residence,
				Vocabulary.narra + Vocabulary.narraNames.Actor,
				Vocabulary.narra + Vocabulary.narraNames.Place,
				"This property describes the current or former place of residence (an instance of Place) of an instance of Actor. Equivalent to CRM P74 has current or former residence.");
			createObjPropertyWithDomainRangeAndDescription(
				Vocabulary.narra + Vocabulary.narraNames.represents,
				Vocabulary.narra + Vocabulary.narraNames.Visual_Item,
				Vocabulary.narra + Vocabulary.narraNames.Entity,
				"This property establishes the relationship between an instance of Visual Item and the instance of CRM Entity that it visually represents. Equivalent to CRM P138 represents.");

			createObjectPropertySuperproperty(Vocabulary.narra + Vocabulary.narraNames.has_manifestation_event, Vocabulary.narra + Vocabulary.narraNames.is_about);
			createObjectPropertySuperproperty(Vocabulary.narra + Vocabulary.narraNames.is_visual_representation_of, Vocabulary.narra + Vocabulary.narraNames.digitally_represents);
			createObjectPropertySuperproperty(Vocabulary.narra + Vocabulary.narraNames.is_3D_representation_output_of, Vocabulary.narra + Vocabulary.narraNames.digitally_represents);
			createObjectPropertySuperproperty(Vocabulary.narra + Vocabulary.narraNames.digitally_represents, Vocabulary.narra + Vocabulary.narraNames.represents);
			createObjectPropertySuperproperty(Vocabulary.narra + Vocabulary.narraNames.represents, Vocabulary.narra + Vocabulary.narraNames.refers_to);

			// Equivalence axioms for the new HDT terms.
			addEquivalentClassAxiom(Vocabulary.hdto + Vocabulary.hdtoNames.HC1_Heritage_Entity, Vocabulary.narra + Vocabulary.narraNames.Heritage_Entity);
			addEquivalentClassAxiom(Vocabulary.hdto + Vocabulary.hdtoNames.HC2_Heritage_Digital_Twin, Vocabulary.narra + Vocabulary.narraNames.Heritage_Digital_Twin);
			addEquivalentClassAxiom(Vocabulary.hdto + Vocabulary.hdtoNames.HC3_Tangible_Heritage_Entity, Vocabulary.narra + Vocabulary.narraNames.Tangible_Heritage_Entity);
			addEquivalentClassAxiom(Vocabulary.hdto + Vocabulary.hdtoNames.HC4_Intangible_Heritage_Entity, Vocabulary.narra + Vocabulary.narraNames.Intangible_Heritage_Entity);
			addEquivalentClassAxiom(Vocabulary.hdto + Vocabulary.hdtoNames.HC5_Digital_Representation, Vocabulary.narra + Vocabulary.narraNames.Digital_Representation);
			addEquivalentClassAxiom(Vocabulary.hdto + Vocabulary.hdtoNames.HC7_Digital_Audiovisual_Object, Vocabulary.narra + Vocabulary.narraNames.Digital_Audiovisual_Object);
			addEquivalentClassAxiom(Vocabulary.hdto + Vocabulary.hdtoNames.HC8_3D_Model, Vocabulary.narra + Vocabulary.narraNames.Model_3D);
			addEquivalentClassAxiom(Vocabulary.hdto + Vocabulary.hdtoNames.HC14_Volatile_Digital_Object, Vocabulary.narra + Vocabulary.narraNames.Volatile_Digital_Object);
			addEquivalentClassAxiom(Vocabulary.hdto + Vocabulary.hdtoNames.HC15_Persistent_Digital_Object, Vocabulary.narra + Vocabulary.narraNames.Persistent_Digital_Object);
			addEquivalentClassAxiom(Vocabulary.hdto + Vocabulary.hdtoNames.HC16_Heritage_Proposition_Set, Vocabulary.narra + Vocabulary.narraNames.Heritage_Proposition_Set);
			addEquivalentClassAxiom(Vocabulary.hdto + Vocabulary.hdtoNames.HC18_Provenance_Statement, Vocabulary.narra + Vocabulary.narraNames.Provenance_Statement);
			addEquivalentClassAxiom(Vocabulary.hdto + Vocabulary.hdtoNames.HC19_Provenance_Assessment , Vocabulary.narra + Vocabulary.narraNames.Provenance_Assessment);

			addEquivalentObjectPropertyAxiom(Vocabulary.hdto + Vocabulary.hdtoNames.HP1_has_digital_twin, Vocabulary.narra + Vocabulary.narraNames.has_digital_twin);
			addEquivalentObjectPropertyAxiom(Vocabulary.hdto + Vocabulary.hdtoNames.HP2_has_story, Vocabulary.narra + Vocabulary.narraNames.has_story);
			addEquivalentObjectPropertyAxiom(Vocabulary.hdto + Vocabulary.hdtoNames.HP5_has_intangible_heritage_entity, Vocabulary.narra + Vocabulary.narraNames.has_intangible_heritage_entity);
			addEquivalentObjectPropertyAxiom(Vocabulary.hdto + Vocabulary.hdtoNames.HP6_has_manifestation_event, Vocabulary.narra + Vocabulary.narraNames.has_manifestation_event);
			addEquivalentObjectPropertyAxiom(Vocabulary.hdto + Vocabulary.hdtoNames.HP9_is_visual_representation_of, Vocabulary.narra + Vocabulary.narraNames.is_visual_representation_of);
			addEquivalentObjectPropertyAxiom(Vocabulary.hdto + Vocabulary.hdtoNames.HP21_is_3D_representation_output_of, Vocabulary.narra + Vocabulary.narraNames.is_3D_representation_output_of);
			addEquivalentObjectPropertyAxiom(Vocabulary.hdto + Vocabulary.hdtoNames.HP22_represents, Vocabulary.narra + Vocabulary.narraNames.digitally_represents);
			addEquivalentObjectPropertyAxiom(Vocabulary.hdto + Vocabulary.hdtoNames.HP33_contains, Vocabulary.narra + Vocabulary.narraNames.contains);
			addEquivalentObjectPropertyAxiom(Vocabulary.hdto + Vocabulary.hdtoNames.HP36_is_about_the_provenance_of, Vocabulary.narra + Vocabulary.narraNames.is_about_the_provenance_of);
			addEquivalentObjectPropertyAxiom(Vocabulary.hdto + Vocabulary.hdtoNames.HP37_concluded_provenance , Vocabulary.narra + Vocabulary.narraNames.concluded_provenance );

			addEquivalentClassAxiom(Vocabulary.ecrm + Vocabulary.crmNames.E70_Thing, Vocabulary.narra + Vocabulary.narraNames.Thing);
			addEquivalentClassAxiom(Vocabulary.ecrm + Vocabulary.crmNames.E55_Type, Vocabulary.narra + Vocabulary.narraNames.Type);
			addEquivalentClassAxiom(Vocabulary.ecrm + Vocabulary.crmNames.E74_Group, Vocabulary.narra + Vocabulary.narraNames.Group);
			addEquivalentClassAxiom(Vocabulary.ecrm + Vocabulary.crmNames.E31_Document, Vocabulary.narra + Vocabulary.narraNames.Document);
			addEquivalentClassAxiom(Vocabulary.crmdig + Vocabulary.crmdigNames.D1_Digital_Object, Vocabulary.narra + Vocabulary.narraNames.Digital_Object);
			addEquivalentClassAxiom(Vocabulary.crmdig + Vocabulary.crmdigNames.D9_Data_Object, Vocabulary.narra + Vocabulary.narraNames.Data_Object);
			addEquivalentClassAxiom(Vocabulary.crmdig + Vocabulary.crmdigNames.D35_Area, Vocabulary.narra + Vocabulary.narraNames.Digital_Area);
			addEquivalentObjectPropertyAxiom(Vocabulary.ecrm + Vocabulary.crmNames.P2_has_type, Vocabulary.narra + Vocabulary.narraNames.has_type);
			addEquivalentObjectPropertyAxiom(Vocabulary.ecrm + Vocabulary.crmNames.P53_has_former_or_current_location, Vocabulary.narra + Vocabulary.narraNames.has_former_or_current_location);
			addEquivalentObjectPropertyAxiom(Vocabulary.ecrm + Vocabulary.crmNames.P74_has_current_or_former_residence, Vocabulary.narra + Vocabulary.narraNames.has_current_or_former_residence);
			addEquivalentObjectPropertyAxiom(Vocabulary.ecrm + Vocabulary.crmNames.P138_represents, Vocabulary.narra + Vocabulary.narraNames.represents);

			// Keep the HDT extension mappings; base CRM terms use the Erlangen mappings above.
			addEquivalentClassAxiom(Vocabulary.crmsciHdt + Vocabulary.crmsciNames.S15_Observable_Entity, Vocabulary.narra + Vocabulary.narraNames.Observable_Entity);
			addEquivalentClassAxiom(Vocabulary.crminfHdt + Vocabulary.crminfNames.I4_Proposition_Set, Vocabulary.narra + Vocabulary.narraNames.Proposition_Set);

			// CRMsci explicitly classifies events as observable entities.
			createClassWithDescriptionAndSuperclass(
				Vocabulary.narra + Vocabulary.narraNames.Event,
				".",
				Vocabulary.narra + Vocabulary.narraNames.Observable_Entity);
			// Support terms still required by active properties and Narrative classes.
			createClassWithDescriptionAndSuperclass(Vocabulary.narra + Vocabulary.narraNames.Work,
				"This class represents a work supporting Narration. Equivalent to LRMoo class F1  Work.",
				Vocabulary.narra + Vocabulary.narraNames.Propositional_Object);
			addEquivalentClassAxiom(Vocabulary.narra + Vocabulary.narraNames.Work, Vocabulary.efrbroo + Vocabulary.efrbrooNames.F1_Work);
			//createClassWithDescription(Vocabulary.narra + Vocabulary.narraNames.ContentAsText, "Textual content. Equivalent to cnt:ContentAsText.");
			//addEquivalentClassAxiom(Vocabulary.narra + Vocabulary.narraNames.ContentAsText, Vocabulary.cnt + Vocabulary.cntNames.ContentAsText);
			//createClassWithDescription(Vocabulary.narra + Vocabulary.narraNames.TemporalEntity,
			//	"Equivalent to OWL-Time TemporalEntity.");
			//addEquivalentClassAxiom(Vocabulary.narra + Vocabulary.narraNames.TemporalEntity, Vocabulary.time + Vocabulary.timeNames.TemporalEntity);
			//createClassWithDescriptionAndSuperclass(Vocabulary.narra + Vocabulary.narraNames.Instant,
			//	"Equivalent to OWL-Time Instant.", Vocabulary.narra + Vocabulary.narraNames.TemporalEntity);	
			createDataPropertyWithDomainRangeAndDescription(Vocabulary.narra + Vocabulary.narraNames.inXSDDate,
				Vocabulary.narra + Vocabulary.narraNames.Instant, XSDVocabulary.DATE.toString(), "Position of an instant, expressed using xsd:dateTime. Equivalent to OWL Time property inXSDDate.");
			addEquivalentClassAxiom(Vocabulary.narra + Vocabulary.narraNames.Geometry, Vocabulary.geo + Vocabulary.geoNames.Geometry);
			
			// NarratiaDescriptions.applyTo(model);

			
			
			

		}
		// GESTIONE ECCEZIONI PRINCIPALE
		catch (Exception e) {
			log.error("EXCEPTION - In OwlOntologyCreator: " + e.getMessage());
			e.getStackTrace();

		}
	}//endMethod

	/**
	 * Add a new declaration for the ObjectProperty identified from p IRI with domain d and range r
	 * @param p a String for the IRI predicate
	 * @param d a String for the IRI domain class (optional)
	 * @param r a String for the IRI range class (optional)
	 * @param desc a description for the property added like annotation
	 */
	protected void createObjPropertyWithDomainAndRange(IRI p, String d, String r) {
		OWLObjectProperty objProperty = dataFactory.getOWLObjectProperty(p);
		//TODO to add the possibility to add characteristic property
		//		OWLTransitiveObjectPropertyAxiom propertyChAxiom = dataFactory.getOWLTransitiveObjectPropertyAxiom(objProperty);
		//		manager.addAxiom(model, propertyChAxiom);
		OWLDeclarationAxiom declarationAxiom = dataFactory.getOWLDeclarationAxiom(objProperty);
		manager.addAxiom(model, declarationAxiom);
		OWLObjectPropertyDomainAxiom domainAxiom = dataFactory.getOWLObjectPropertyDomainAxiom(objProperty, dataFactory.getOWLClass(d));
		manager.addAxiom(model, domainAxiom);
		OWLObjectPropertyRangeAxiom rangeAxiom = dataFactory.getOWLObjectPropertyRangeAxiom(objProperty, dataFactory.getOWLClass(r));
		manager.addAxiom(model, rangeAxiom);
	}
	/**
	 * Add a new declaration for the DataProperty identified from p IRI with domain d and range r
	 * @param p a String for the IRI predicate
	 * @param d a String for the IRI domain class (optional)
	 * @param r a String for the IRI range primitive type (optional)
	 * @param desc a description for the property added like annotation
	 */
	protected void createDataPropertyWithDomainAndRange(IRI p, String d, String r) {
		OWLDataProperty dataProperty = dataFactory.getOWLDataProperty(p);
		OWLDeclarationAxiom declarationAxiom = dataFactory.getOWLDeclarationAxiom(dataProperty);
		manager.addAxiom(model, declarationAxiom);
		OWLDataPropertyDomainAxiom domainAxiom = dataFactory.getOWLDataPropertyDomainAxiom(dataProperty, dataFactory.getOWLClass(d));
		manager.addAxiom(model, domainAxiom);
		OWLDataPropertyRangeAxiom rangeAxiom = dataFactory.getOWLDataPropertyRangeAxiom(dataProperty, new OWLDatatypeImpl(IRI.create(r)));
		manager.addAxiom(model, rangeAxiom);
	}
	/**
	 * Add a new declaration for the ObjectProperty identified from p IRI with domain d and range r
	 * @param p a String for the IRI predicate
	 * @param d a String for the IRI domain class (optional)
	 * @param r a String for the IRI range class (optional)
	 * @param desc a description for the property added like annotation
	 */
	protected void createObjPropertyWithDomainAndRange(String p, String d, String r) {
		IRI propertyIRI = IRI.create(p);
		createObjPropertyWithDomainAndRange(propertyIRI, d, r);
	}
	/**
	 * Add a new declaration for the DataProperty identified from p IRI with domain d and range r
	 * @param p a String for the IRI predicate
	 * @param d a String for the IRI domain class (optional)
	 * @param r a String for the IRI range primitive type (optional)
	 * @param desc a description for the property added like annotation
	 */
	protected void createDataPropertyWithDomainAndRange(String p, String d, String r) {
		IRI propertyIRI = IRI.create(p);
		createDataPropertyWithDomainAndRange(propertyIRI, d, r);
	}
	/**
	 * Add a new declaration for the ObjectProperty identified from p IRI with domain d and range r
	 * @param p a String for the IRI predicate
	 * @param d a String for the IRI domain class (optional)
	 * @param r a String for the IRI range class (optional)
	 * @param desc a description for the property added like annotation
	 */
	protected void createObjPropertyWithDomainRangeAndDescription(String p, String d, String r, String desc) {
		IRI propertyIRI = IRI.create(p);
		createObjPropertyWithDomainAndRange(propertyIRI, d, r);
		//Add Annotation
		OWLAnnotationAssertionAxiom owlAnnotation = dataFactory.getOWLAnnotationAssertionAxiom(
				new OWLAnnotationPropertyImpl(IRI.create(RDFS.COMMENT.toString())), propertyIRI, new OWLLiteralImpl(desc, "", new OWLDatatypeImpl(XSDVocabulary.STRING.getIRI())));
		manager.addAxiom(model, owlAnnotation);
	}
	/**
	 * Add a new declaration for the DataProperty identified from p IRI with domain d and range r
	 * @param p a String for the IRI predicate
	 * @param d a String for the IRI domain class (optional)
	 * @param r a String for the IRI range primitive type (optional)
	 * @param desc a description for the property added like annotation
	 */
	protected void createDataPropertyWithDomainRangeAndDescription(String p, String d, String r, String desc) {
		IRI propertyIRI = IRI.create(p);
		createDataPropertyWithDomainAndRange(propertyIRI, d, r);
		//Add Annotation
		OWLAnnotationAssertionAxiom owlAnnotation = dataFactory.getOWLAnnotationAssertionAxiom(
				new OWLAnnotationPropertyImpl(IRI.create(RDFS.COMMENT.toString())), propertyIRI, new OWLLiteralImpl(desc, "", new OWLDatatypeImpl(XSDVocabulary.STRING.getIRI())));
		manager.addAxiom(model, owlAnnotation);
	}
	/**
	 * Add a Declaration for class c with description desc (note desc may be null for class without description)
	 * @param c the class for which create a new declaration axiom
	 * @param desc a description for the class added like annotation
	 */
	protected void createClassWithDescription(String c, String desc) {
		//Add class
		IRI classIRI = IRI.create(c);
		OWLClass newClass = dataFactory.getOWLClass(classIRI);
		OWLDeclarationAxiom declarationAxiom = dataFactory.getOWLDeclarationAxiom(newClass);
		manager.addAxiom(model, declarationAxiom);
		if(desc!=null && !"".equals(desc)){
			//Add Annotation
			OWLAnnotationAssertionAxiom owlAnnotation = dataFactory.getOWLAnnotationAssertionAxiom(
					new OWLAnnotationPropertyImpl(IRI.create(RDFS.COMMENT.toString())), classIRI, new OWLLiteralImpl(desc, "", new OWLDatatypeImpl(XSDVocabulary.STRING.getIRI())));
			manager.addAxiom(model, owlAnnotation);
		}

	}

	/**
	 * Add a Declaration for class c with description desc (note desc may be null for class without description)
	 * @param c the class for which create a new declaration axiom
	 * @param desc a description for the class added like annotation
	 * @param s the super class of c
	 */
	protected void createClassWithDescriptionAndSuperclass(String c, String desc, String s) {
		//Add class
		IRI classIRI = IRI.create(c);
		IRI superclassIRI = IRI.create(s);
		OWLClass newClass = dataFactory.getOWLClass(classIRI);
		OWLClass superClass = dataFactory.getOWLClass(superclassIRI);		
		OWLDeclarationAxiom declarationAxiom = dataFactory.getOWLDeclarationAxiom(newClass);
		manager.addAxiom(model, declarationAxiom);
		if(desc!=null && !"".equals(desc)){
			//Add subClassAxiom
			OWLSubClassOfAxiom subClassAxiom = dataFactory.getOWLSubClassOfAxiom(newClass, superClass);
			manager.addAxiom(model, subClassAxiom);
			
			//Add Annotation
			OWLAnnotationAssertionAxiom owlAnnotation = dataFactory.getOWLAnnotationAssertionAxiom(
					new OWLAnnotationPropertyImpl(IRI.create(RDFS.COMMENT.toString())), classIRI, new OWLLiteralImpl(desc, "", new OWLDatatypeImpl(XSDVocabulary.STRING.getIRI())));
			manager.addAxiom(model, owlAnnotation);
		}
		
	}

	/**
	 * Add object property p as subproperty of objectproperty s
	 * @param p the object property
	 * @param s the super property of p
	 */
	protected void createObjectPropertySuperproperty(String p, String s) {
		//Add class
		IRI propertyIRI = IRI.create(p);
		IRI superpropertyIRI = IRI.create(s);
		OWLObjectProperty newProperty = dataFactory.getOWLObjectProperty(propertyIRI);
		OWLObjectProperty superProperty = dataFactory.getOWLObjectProperty(superpropertyIRI);		
		OWLDeclarationAxiom declarationAxiom = dataFactory.getOWLDeclarationAxiom(newProperty);
		manager.addAxiom(model, declarationAxiom);

		//Add subPropertyAxiom
		OWLSubObjectPropertyOfAxiom subPropertyAxiom = dataFactory.getOWLSubObjectPropertyOfAxiom(newProperty, superProperty);
		manager.addAxiom(model, subPropertyAxiom);
		
	}
	/**
	 * Add object property p as subproperty of objectproperty s
	 * @param p the object property
	 * @param s the super property of p
	 */
	protected void createDataPropertySuperproperty(String p, String s) {
		//Add class
		IRI propertyIRI = IRI.create(p);
		IRI superpropertyIRI = IRI.create(s);
		OWLDataProperty newProperty = dataFactory.getOWLDataProperty(propertyIRI);
		OWLDataProperty superProperty = dataFactory.getOWLDataProperty(superpropertyIRI);		
		OWLDeclarationAxiom declarationAxiom = dataFactory.getOWLDeclarationAxiom(newProperty);
		manager.addAxiom(model, declarationAxiom);

		//Add subPropertyAxiom
		OWLSubDataPropertyOfAxiom subPropertyAxiom = dataFactory.getOWLSubDataPropertyOfAxiom(newProperty, superProperty);
		manager.addAxiom(model, subPropertyAxiom);
		
	}
	protected void addEquivalentClassAxiom(String c1, String c2) throws Exception {
		// Create equivalent class axiom
		OWLClass class1 = dataFactory.getOWLClass(IRI.create(c1));
		OWLClass class2 = dataFactory.getOWLClass(IRI.create(c2));
		OWLEquivalentClassesAxiom equivalenceAxiom = dataFactory.getOWLEquivalentClassesAxiom(class1, class2);
		manager.addAxiom(model, equivalenceAxiom);
	}//end method
	protected void addEquivalentObjectPropertyAxiom(String op1, String op2) throws Exception {
		// Create equivalent class axiom
		OWLObjectProperty objectProperty1 = dataFactory.getOWLObjectProperty(IRI.create(op1));
		OWLObjectProperty objectProperty2 = dataFactory.getOWLObjectProperty(IRI.create(op2));
		OWLEquivalentObjectPropertiesAxiom equivalenceAxiom = dataFactory.getOWLEquivalentObjectPropertiesAxiom(objectProperty1, objectProperty2);
		manager.addAxiom(model, equivalenceAxiom);
	}//end method
	protected void addEquivalentDataPropertyAxiom(String dp1, String dp2) throws Exception {
		// Create equivalent class axiom
		OWLDataProperty dataProperty1 = dataFactory.getOWLDataProperty(IRI.create(dp1));
		OWLDataProperty dataProperty2 = dataFactory.getOWLDataProperty(IRI.create(dp2));
		OWLEquivalentDataPropertiesAxiom equivalenceAxiom = dataFactory.getOWLEquivalentDataPropertiesAxiom(dataProperty1, dataProperty2);
		manager.addAxiom(model, equivalenceAxiom);
	}//end method
}
