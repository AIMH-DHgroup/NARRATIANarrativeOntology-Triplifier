import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonNull;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonParser;
import narra.triplifier.model.JsonToJava;
import narra.triplifier.model.OWLOntologyCreator;
import narra.triplifier.model.OWLOntologyCreatorNoSupport;
import narra.triplifier.model.OWLOntologyPopulator;
import narra.triplifier.resource.Narrative;
import narra.triplifier.resource.Vocabulary;
import narra.triplifier.resource.VocabularyNoSupport;
import narra.triplifier.resource.CrmNamespace;
import openllet.owlapi.OpenlletReasoner;
import openllet.owlapi.OpenlletReasonerFactory;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.formats.RDFXMLDocumentFormat;
import org.semanticweb.owlapi.model.*;

/** Standalone integration and reasoning checks for the two Narratia schemas. */
public class NarratiaOntologyTest {
    private static final String N = "https://dlnarratives/NNont#";
    private static final String NO = "https://dlnarratives.eu/ontology#";
    private static final String B = "https://dlnarratives.eu/";
    private static final String C = CrmNamespace.getNamespace();
    private static final String OTHER_CRM = CrmNamespace.isErlangen() ? CrmNamespace.CIDOC : CrmNamespace.ERLANGEN;
    private static final String E24 = CrmNamespace.isErlangen() ? "E24_Physical_Man-Made_Thing" : "E24_Physical_Human-Made_Thing";
    private static final String E71 = CrmNamespace.isErlangen() ? "E71_Man-Made_Thing" : "E71_Human-Made_Thing";
    private static final String H = "http://isl.ics.forth.gr/ontology/echoes/";
    private static final String D = "http://www.cidoc-crm.org/extensions/crmdig/";
    private static final OWLDataFactory DF = OWLManager.getOWLDataFactory();
    private static final Set<String> REMOVED = new HashSet<String>(Arrays.asList(
        "Musician", "Interpreter", "Artisan", "MusicalInstrument", "SheetMusic", "MusicalGenre",
        "Environment", "requiresEnvironment", "MusicalEnsemble", "Museum", "PrivateHouse", "Palace",
        "Birth", "Death", "Joining", "Leaving", "Production", "was_produced_by", "Model_3D", "Expression_Fragment"));

    public static void main(String[] args) throws Exception {
        if (args.length > 0) {
            require(CrmNamespace.getMode().equals(args[0]), "Selected namespace does not match requested test mode");
            require(C.equals(args[0].equals("erlangen") ? "http://erlangen-crm.org/current/" : "http://www.cidoc-crm.org/cidoc-crm/"), "Wrong namespace IRI");
        }
        require(C.equals(Vocabulary.ecrm) && C.equals(VocabularyNoSupport.ecrm), "Vocabularies use different CRM namespaces");
        require(Vocabulary.crmNames.E24_Physical_Man_Made_Thing.toString().equals(E24)
                && VocabularyNoSupport.crmNames.E24_Physical_Man_Made_Thing.toString().equals(E24), "E24 enum name mismatch");
        require(Vocabulary.crmNames.E71_Man_Made_Thing.toString().equals(E71)
                && VocabularyNoSupport.crmNames.E71_Man_Made_Thing.toString().equals(E71), "E71 enum name mismatch");
        checkConfigurationSelection();
        checkNamespaceMigration(false);
        checkNamespaceMigration(true);
        checkSchema(false);
        checkSchema(true);
        checkPopulation();
        checkDocumentedExample();
        checkLegacyNarrative();
        checkNarratiaMetadata();
        checkSuppliedNarratiaJson();
        checkExistenceTimeSpans();
        checkLegacyEventTypes();
        checkBibliographicFragments();
        checkPartDescriptions();
        OntologyExportTest.main(new String[0]);
        System.out.println("PASS (" + CrmNamespace.getMode() + "): Narratia schemas, carrier/content reasoning, typed notes, population and legacy narrative");
    }

    private static void checkConfigurationSelection() throws Exception {
        String[][] cases = {
            {"", null, "cidoc-crm"},
            {"crm_namespace = cidoc-crm\n", null, "cidoc-crm"},
            {"crm_namespace =  ERLANGEN  \n", null, "erlangen"},
            {"crm_namespace = cidoc-crm\n", "erlangen", "erlangen"},
            {"crm_namespace = erlangen\n", "cidoc-crm", "cidoc-crm"},
            {"crm_namespace = unknown\n", null, null},
            {"crm_namespace = erlangen\n", "invalid", null}
        };
        String previous = System.getProperty(CrmNamespace.SYSTEM_PROPERTY);
        for (String[] test : cases) {
            Path directory = Files.createTempDirectory("narratia-crm-config-");
            Path file = directory.resolve("config.properties");
            try {
                Files.write(file, test[0].getBytes(StandardCharsets.UTF_8));
                if (test[1] == null) System.clearProperty(CrmNamespace.SYSTEM_PROPERTY);
                else System.setProperty(CrmNamespace.SYSTEM_PROPERTY, test[1]);
                // A fresh classloader gives each case the same isolation as a new execution.
                java.net.URL[] locations = {directory.toUri().toURL(), CrmNamespace.class.getProtectionDomain().getCodeSource().getLocation()};
                try (java.net.URLClassLoader loader = new java.net.URLClassLoader(locations, null)) {
                    try {
                        Class<?> selection = Class.forName("narra.triplifier.resource.CrmNamespace", true, loader);
                        require(test[2] != null, "Invalid namespace setting was silently accepted");
                        require(test[2].equals(selection.getMethod("getMode").invoke(null)), "Configuration precedence/default failed");
                        System.setProperty(CrmNamespace.SYSTEM_PROPERTY, test[2].equals("erlangen") ? "cidoc-crm" : "erlangen");
                        require(test[2].equals(selection.getMethod("getMode").invoke(null)), "Namespace must be immutable within one execution");
                    } catch (ExceptionInInitializerError e) {
                        require(test[2] == null && e.getCause() instanceof IllegalArgumentException,
                                "Unexpected namespace initialization error: " + e);
                    }
                }
            } finally {
                if (previous == null) System.clearProperty(CrmNamespace.SYSTEM_PROPERTY);
                else System.setProperty(CrmNamespace.SYSTEM_PROPERTY, previous);
                Files.deleteIfExists(file); Files.deleteIfExists(directory);
            }
        }
        System.out.println("PASS: CRM config selection, default, JVM override, invalid values and execution isolation");
    }

    private static void checkNamespaceMigration(boolean noSupport) throws Exception {
        OWLOntologyManager manager = OWLManager.createOWLOntologyManager();
        OWLOntology o = manager.createOntology();
        String[] oldNames = {"E24_Physical_Man-Made_Thing", "E71_Man-Made_Thing", "E22_Man-Made_Object", "E25_Man-Made_Feature"};
        String[] newNames = {"E24_Physical_Human-Made_Thing", "E71_Human-Made_Thing", "E22_Human-Made_Object", "E25_Human-Made_Feature"};
        for (int i = 0; i < oldNames.length; i++) {
            type(o, "urn:migration:old" + i, CrmNamespace.ERLANGEN + oldNames[i]);
            type(o, "urn:migration:new" + i, CrmNamespace.CIDOC + newNames[i]);
        }
        edge(o, "urn:migration:old0", CrmNamespace.ERLANGEN + "P46_is_composed_of", "urn:migration:new0");
        edge(o, "urn:migration:new0", CrmNamespace.CIDOC + "P46_is_composed_of", "urn:migration:old0");
        type(o, "urn:retired", N + "Expression_Fragment");
        type(o, "urn:retired", Vocabulary.efrbroo + "F23_Expression_Fragment");
        type(o, "urn:retired:legacy", "http://erlangen-crm.org/efrbroo/F23_Expression_Fragment");
        if (noSupport) new OWLOntologyCreatorNoSupport(manager, o).createOntology();
        else new OWLOntologyCreator(manager, o).createOntology();
        for (int i = 0; i < oldNames.length; i++) {
            String target = C + (CrmNamespace.isErlangen() ? oldNames[i] : newNames[i]);
            require(o.containsAxiom(DF.getOWLClassAssertionAxiom(cls(target), ind("urn:migration:old" + i))), "Legacy term not mapped to selection");
            require(o.containsAxiom(DF.getOWLClassAssertionAxiom(cls(target), ind("urn:migration:new" + i))), "Official term not mapped to selection");
        }
        require(o.containsAxiom(DF.getOWLObjectPropertyAssertionAxiom(prop(C + "P46_is_composed_of"), ind("urn:migration:old0"), ind("urn:migration:new0"))), "Legacy property assertion not migrated");
        require(o.containsAxiom(DF.getOWLObjectPropertyAssertionAxiom(prop(C + "P46_is_composed_of"), ind("urn:migration:new0"), ind("urn:migration:old0"))), "Official property assertion not migrated");
        require(o.getSignature().stream().noneMatch(e -> e.getIRI().toString().startsWith(OTHER_CRM)
                || e.getIRI().toString().endsWith("Expression_Fragment")), "Namespace normalization/fragment cleanup incomplete");
        int count = o.getAxiomCount();
        if (noSupport) new OWLOntologyCreatorNoSupport(manager, o).createOntology();
        else new OWLOntologyCreator(manager, o).createOntology();
        require(o.getAxiomCount() == count, "Preparing an already normalized ontology must be idempotent");
        System.out.println("PASS: bidirectional CRM normalization and cleanup, noSupport=" + noSupport);
    }

    private static OWLOntology schema(boolean noSupport) throws Exception {
        OWLOntologyManager manager = OWLManager.createOWLOntologyManager();
        OWLOntology o = manager.loadOntologyFromOntologyDocument(Paths.get("modelDoc/imported-ontologies.owl").toFile());
        if (noSupport) new OWLOntologyCreatorNoSupport(manager, o).createOntology();
        else new OWLOntologyCreator(manager, o).createOntology();
        assertNoRemovedTerms(o);
        require(o.getSignature().stream().noneMatch(e -> e.getIRI().toString().startsWith(OTHER_CRM)),
                "Unselected CRM namespace survived migration: " + OTHER_CRM);
        require(o.getSignature().stream().noneMatch(e -> e.getIRI().toString().endsWith("Expression_Fragment")), "Retired fragment type survived migration");
        checkNarrativeAlignments(o);
        return o;
    }

    private static void assertNoRemovedTerms(OWLOntology o) {
        for (OWLEntity entity : o.getSignature())
            require(!REMOVED.contains(entity.getIRI().toString().replace(N, "")), "Removed term still generated: " + entity);
    }

    private static void checkNarrativeAlignments(OWLOntology o) {
        Set<String> classes = new HashSet<String>(Arrays.asList("ActorWithRole", "Narrative", "Narration", "Biography", "Fabula", "Proposition", "Role"));
        for (Vocabulary.narrativeOntologyNames term : Vocabulary.narrativeOntologyNames.values()) {
            String name = term.toString();
            if (classes.contains(name)) {
                require(o.containsAxiom(DF.getOWLEquivalentClassesAxiom(cls(N + name), cls(NO + name))), "Missing Narrative class equivalence: " + name);
            } else {
                require(!o.containsClassInSignature(IRI.create(N + name)) && !o.containsClassInSignature(IRI.create(NO + name)), "Property incorrectly aligned as class: " + name);
                if (name.equals("hasDescription")) require(o.containsAxiom(DF.getOWLEquivalentDataPropertiesAxiom(
                        DF.getOWLDataProperty(IRI.create(N + name)), DF.getOWLDataProperty(IRI.create(NO + name)))), "hasDescription must use data-property equivalence");
                else require(o.containsAxiom(DF.getOWLEquivalentObjectPropertiesAxiom(prop(N + name), prop(NO + name))), "Missing Narrative object-property equivalence: " + name);
            }
        }
        for (String name : new String[]{"Building", "Church", "Monastery", "Castle", "RockEngraving", "Epigraph"})
            require(o.getEquivalentClassesAxioms(cls(N + name)).isEmpty(), "Narratia-specific class should not have an equivalence: " + name);
        for (String name : new String[]{"hasTextFragment", "hasReference"}) {
            require(o.containsAxiom(DF.getOWLObjectPropertyDomainAxiom(prop(N + name), cls(N + "Symbolic_Object"))), "Fragment domain must be Symbolic_Object");
            require(o.containsAxiom(DF.getOWLObjectPropertyRangeAxiom(prop(N + name), cls(N + "Symbolic_Object"))), "Fragment range must be Symbolic_Object");
        }
    }

    private static OWLClass cls(String uri) { return DF.getOWLClass(IRI.create(uri)); }
    private static OWLNamedIndividual ind(String uri) { return DF.getOWLNamedIndividual(IRI.create(uri)); }
    private static OWLObjectProperty prop(String uri) { return DF.getOWLObjectProperty(IRI.create(uri)); }
    private static void type(OWLOntology o, String uri, String type) { o.addAxiom(DF.getOWLClassAssertionAxiom(cls(type), ind(uri))); }
    private static void edge(OWLOntology o, String s, String p, String target) { o.addAxiom(DF.getOWLObjectPropertyAssertionAxiom(prop(p), ind(s), ind(target))); }
    private static boolean hasType(OWLOntology o, String uri, String type) { return o.containsAxiom(DF.getOWLClassAssertionAxiom(cls(N + type), ind(uri))); }
    private static boolean hasEdge(OWLOntology o, String s, String p, String target) { return o.containsAxiom(DF.getOWLObjectPropertyAssertionAxiom(prop(N + p), ind(s), ind(target))); }
    private static int count(OWLOntology o, String type) { return o.getClassAssertionAxioms(cls(N + type)).size(); }
    private static void require(boolean ok, String message) { if (!ok) throw new AssertionError(message); }

    private static void checkSchema(boolean noSupport) throws Exception {
        OWLOntology o = schema(noSupport);
        String site = noSupport ? C + "E27_Site" : N + "Site";
        String inscription = noSupport ? C + "E34_Inscription" : N + "Inscription";
        String material = noSupport ? C + "E57_Material" : N + "Material";
        String physical = noSupport ? C + "E18_Physical_Thing" : N + "Physical_Thing";
        String symbolic = noSupport ? C + "E90_Symbolic_Object" : N + "Symbolic_Object";
        String humanMade = noSupport ? C + E24 : N + "Physical_Human_Made_Thing";
        String visual = noSupport ? C + "E36_Visual_Item" : N + "Visual_Item";
        String[][] mappings = {
            {"is_physically_composed_of", "P46_is_composed_of", physical, physical},
            {"carries", "P128_carries", physical, symbolic},
            {"shows_visual_item", "P65_shows_visual_item", humanMade, visual}
        };
        for (String[] m : mappings) {
            require(o.containsAxiom(DF.getOWLEquivalentObjectPropertiesAxiom(prop(N + m[0]), prop(C + m[1]))), "Equivalence " + m[0]);
            require(o.containsAxiom(DF.getOWLObjectPropertyDomainAxiom(prop(N + m[0]), cls(m[2]))), "Domain " + m[0]);
            require(o.containsAxiom(DF.getOWLObjectPropertyRangeAxiom(prop(N + m[0]), cls(m[3]))), "Range " + m[0]);
        }
        require(o.containsAxiom(DF.getOWLSubObjectPropertyOfAxiom(prop(N + "shows_visual_item"), prop(N + "carries"))), "P65 hierarchy");
        require(o.containsAxiom(DF.getOWLTransitiveObjectPropertyAxiom(prop(N + "is_physically_composed_of"))), "P46 transitivity");
        require(!o.containsAxiom(DF.getOWLEquivalentObjectPropertiesAxiom(prop(N + "is_physically_composed_of"), prop(N + "is_composed_of"))), "P46 must not equal P106");
        for (String c : new String[]{"Church", "Castle", "Monastery"})
            require(o.containsAxiom(DF.getOWLSubClassOfAxiom(cls(N + c), cls(N + "Building"))), "Building specialization " + c);
        for (String c : new String[]{"Building", "Epigraph", "RockEngraving"})
            require(o.containsAxiom(DF.getOWLSubClassOfAxiom(cls(N + c), cls(N + "Tangible_Heritage_Entity"))), "Tangible specialization " + c);
        String[][] classMappings = {{"Site", "E27_Site"}, {"Physical_Human_Made_Thing", E24},
            {"Inscription", "E34_Inscription"}, {"Material", "E57_Material"}, {"Physical_Feature", "E26_Physical_Feature"},
            {"Linguistic_Object", "E33_Linguistic_Object"}, {"Mark", "E37_Mark"}};
        for (String[] m : classMappings) {
            if (noSupport) require(!o.containsClassInSignature(IRI.create(N + m[0])), "Unexpected local support " + m[0]);
            else require(o.containsAxiom(DF.getOWLEquivalentClassesAxiom(cls(N + m[0]), cls(C + m[1]))), "Class mapping " + m[0]);
        }
        require(o.containsAxiom(DF.getOWLEquivalentClassesAxiom(cls(N + "3D_Model"), cls(H + "HC8_3D_Model"))), "HDT model lost");
        require(o.containsAxiom(DF.getOWLEquivalentClassesAxiom(cls(N + "Digital_Area"), cls(D + "D35_Area"))), "D35 lost");
        require(o.containsAxiom(DF.getOWLEquivalentDataPropertiesAxiom(DF.getOWLDataProperty(IRI.create(N + "has_note")), DF.getOWLDataProperty(IRI.create(C + "P3_has_note")))), "P3 must be a data-property equivalence");
        require(!o.containsObjectPropertyInSignature(IRI.create(C + "P3_has_note")), "P3 wrongly declared as object property");
        String persistent = noSupport ? C + "E77_Persistent_Item" : N + "Persistent_Item";
        String temporal = noSupport ? C + "E2_Temporal_Entity" : N + "Temporal_Entity";
        String spacetime = noSupport ? C + "E92_Spacetime_Volume" : N + "Spacetime_Volume";
        String[][] existenceProperties = {
            {"was_brought_into_existence_by", "P92i_was_brought_into_existence_by", "Beginning_of_Existence"},
            {"was_taken_out_of_existence_by", "P93i_was_taken_out_of_existence_by", "End_of_Existence"}
        };
        for (String[] p : existenceProperties) {
            require(o.containsAxiom(DF.getOWLEquivalentObjectPropertiesAxiom(prop(N + p[0]), prop(C + p[1]))), "Existence equivalence " + p[0]);
            require(o.containsAxiom(DF.getOWLObjectPropertyDomainAxiom(prop(N + p[0]), cls(persistent))), "General persistent-item domain " + p[0]);
            require(o.containsAxiom(DF.getOWLObjectPropertyRangeAxiom(prop(N + p[0]), cls(N + p[2]))), "Existence range " + p[0]);
        }
        require(o.containsAxiom(DF.getOWLObjectPropertyDomainAxiom(prop(N + "has_time-span"), cls(temporal))), "P4 domain must be E2");
        require(o.containsAxiom(DF.getOWLObjectPropertyDomainAxiom(prop(N + "falls_within"), cls(spacetime))), "P10 domain must be E92");
        require(o.containsAxiom(DF.getOWLObjectPropertyRangeAxiom(prop(N + "falls_within"), cls(spacetime))), "P10 range must be E92");
        require(!o.containsDataPropertyInSignature(IRI.create("http://www.w3.org/2006/time#before")), "before incorrectly treated as data property");
        require(!o.containsDataPropertyInSignature(IRI.create("http://www.w3.org/2006/time#after")), "after incorrectly treated as data property");
        require(o.containsAxiom(DF.getOWLObjectPropertyDomainAxiom(prop(N + "observed"), cls(N + "Observation"))), "Observed domain reversed");
        require(o.containsAxiom(DF.getOWLObjectPropertyRangeAxiom(prop(N + "observed"), cls(N + "Observable_Entity"))), "Observed range reversed");
        require(o.getAnnotationAssertionAxioms(IRI.create(N + "Narrative")).stream().anyMatch(a -> a.getProperty().equals(DF.getRDFSComment())
                && a.getValue().asLiteral().map(v -> v.getLiteral().contains("connected events")).orElse(false)), "Narrative description missing");
        for (String support : new String[]{"Creation", noSupport ? "Individual_Work" : "Work", "Symbolic_Object"})
            require(o.containsClassInSignature(IRI.create(N + support)), "Required support removed: " + support);

        type(o, "urn:site", site);
        type(o, "urn:temple", humanMade);
        type(o, "urn:column", humanMade);
        edge(o, "urn:site", N + "is_physically_composed_of", "urn:temple");
        edge(o, "urn:temple", N + "is_physically_composed_of", "urn:column");
        type(o, "urn:epigraph", N + "Epigraph");
        type(o, "urn:inscription", inscription);
        edge(o, "urn:epigraph", N + "carries", "urn:inscription");
        type(o, "urn:person", N + "Person");
        edge(o, "urn:inscription", N + "refers_to", "urn:person");
        OWLAxiom note = DF.getOWLDataPropertyAssertionAxiom(DF.getOWLDataProperty(IRI.create(N + "has_note")), ind("urn:inscription"), "Inscription text");
        o.addAxiom(note);
        type(o, "urn:rock", N + "RockEngraving");
        edge(o, "urn:rock", N + "shows_visual_item", "urn:visual");
        type(o, "urn:stone", material);
        edge(o, "urn:rock", N + "has_type", "urn:stone");
        type(o, "urn:model", N + "3D_Model");
        type(o, "urn:area", N + "Digital_Area");
        edge(o, "urn:model", N + "is_composed_of", "urn:area");
        edge(o, "urn:model", N + "is_3D_representation_output_of", "urn:rock");
        edge(o, "urn:rock", N + "was_brought_into_existence_by", "urn:beginning");
        edge(o, "urn:rock", N + "was_taken_out_of_existence_by", "urn:ending");
        edge(o, "urn:beginning", N + "falls_within", "urn:period");
        edge(o, "urn:period", N + "falls_within", "urn:wider-period");
        edge(o, "urn:beginning", N + "has_time-span", "urn:timespan");
        edge(o, "urn:ending", N + "has_time-span", "urn:end-timespan");
        // P92 also applies to conceptual persistent items. It must not force them to be tangible.
        type(o, "urn:narrative", N + "Narrative");
        edge(o, "urn:creation", N + "has_created", "urn:narrative");
        edge(o, "urn:event", N + "partOfNarrative", "urn:narrative");
        o.addAxiom(DF.getOWLDataPropertyAssertionAxiom(DF.getOWLDataProperty(IRI.create(N + "hasDescription")), ind("urn:event"), "A narrative event"));
        for (String c : new String[]{"Church", "Castle", "Monastery"}) type(o, "urn:" + c, N + c);
        OpenlletReasoner reasoner = OpenlletReasonerFactory.getInstance().createReasoner(o);
        try {
            require(reasoner.isConsistent(), "Inconsistent Narratia schema, noSupport=" + noSupport);
            require(reasoner.isEntailed(note), "Typed note must be retained by the reasoner");
            require(reasoner.getTypes(ind("urn:inscription"), false).containsEntity(cls(C + "E90_Symbolic_Object")), "Inscription must reach symbolic object");
            require(reasoner.getTypes(ind("urn:inscription"), false).containsEntity(cls(C + "E73_Information_Object")), "Inscription must reach information object");
            require(!reasoner.getTypes(ind("urn:inscription"), false).containsEntity(cls(C + "E18_Physical_Thing")), "Content confused with physical carrier");
            require(!reasoner.getTypes(ind("urn:epigraph"), false).containsEntity(cls(C + "E28_Conceptual_Object")), "Carrier confused with content");
            require(reasoner.getTypes(ind("urn:site"), false).containsEntity(cls(C + "E18_Physical_Thing")), "Site must be physical");
            require(reasoner.getTypes(ind("urn:site"), false).containsEntity(cls(N + "Tangible_Heritage_Entity")), "Site heritage profile missing");
            require(reasoner.getTypes(ind("urn:stone"), false).containsEntity(cls(C + "E55_Type")), "Material must be a type");
            require(reasoner.getObjectPropertyValues(ind("urn:site"), prop(N + "is_physically_composed_of")).containsEntity(ind("urn:column")), "P46 transitivity failed");
            require(!reasoner.getObjectPropertyValues(ind("urn:site"), prop(N + "is_composed_of")).containsEntity(ind("urn:temple")), "P46 leaked into P106");
            require(reasoner.getObjectPropertyValues(ind("urn:rock"), prop(N + "carries")).containsEntity(ind("urn:visual")), "P65 must imply P128");
            require(reasoner.getObjectPropertyValues(ind("urn:rock"), prop(C + "P130_shows_features_of")).containsEntity(ind("urn:visual")), "P128 must imply P130");
            require(reasoner.getObjectPropertyValues(ind("urn:beginning"), prop(N + "falls_within")).containsEntity(ind("urn:wider-period")), "P10 transitivity failed");
            require(reasoner.getTypes(ind("urn:timespan"), false).containsEntity(cls(N + "Time-Span")), "Time span inference failed");
            require(reasoner.getTypes(ind("urn:beginning"), false).containsEntity(cls(C + "E63_Beginning_of_Existence")), "P92i range");
            require(reasoner.getTypes(ind("urn:ending"), false).containsEntity(cls(C + "E64_End_of_Existence")), "P93i range");
            require(!reasoner.getTypes(ind("urn:ending"), false).containsEntity(cls(C + "E63_Beginning_of_Existence")), "End classified as beginning");
            require(reasoner.getObjectPropertyValues(ind("urn:beginning"), prop(C + "P92_brought_into_existence")).containsEntity(ind("urn:rock")), "P92 inverse direction");
            require(reasoner.getObjectPropertyValues(ind("urn:ending"), prop(C + "P93_took_out_of_existence")).containsEntity(ind("urn:rock")), "P93 inverse direction");
            require(reasoner.getObjectPropertyValues(ind("urn:narrative"), prop(N + "was_brought_into_existence_by")).containsEntity(ind("urn:creation")), "P94/P92 hierarchy lost");
            require(!reasoner.getTypes(ind("urn:narrative"), false).containsEntity(cls(N + "Tangible_Heritage_Entity")), "P92 domain narrowed to tangible heritage");
            require(reasoner.getTypes(ind("urn:narrative"), false).containsEntity(cls(NO + "Narrative")), "Narrative Ontology type not inferred");
            require(reasoner.getObjectPropertyValues(ind("urn:event"), prop(NO + "partOfNarrative")).containsEntity(ind("urn:narrative")), "Narrative property equivalence not inferred");
            require(reasoner.isEntailed(DF.getOWLDataPropertyAssertionAxiom(DF.getOWLDataProperty(IRI.create(NO + "hasDescription")), ind("urn:event"), "A narrative event")), "Narrative data-property equivalence not inferred");
            for (String c : new String[]{"Church", "Castle", "Monastery"})
                require(reasoner.getTypes(ind("urn:" + c), false).containsEntity(cls(C + E24)), "Human-made building hierarchy " + c);
        } finally { reasoner.dispose(); }
        Path output = Files.createTempFile("narratia-schema-", ".owl");
        try {
            o.getOWLOntologyManager().saveOntology(o, new RDFXMLDocumentFormat(), IRI.create(output.toUri()));
            OWLOntology reloaded = OWLManager.createOWLOntologyManager().loadOntologyFromOntologyDocument(output.toFile());
            require(reloaded.containsAxiom(note), "Inscription text lost during serialization");
            assertNoRemovedTerms(reloaded);
        } finally { Files.deleteIfExists(output); }
        System.out.println("PASS: Narratia schema/reasoning/serialization, noSupport=" + noSupport);
    }

    private static Narrative parse(JsonObject root) throws Exception {
        Path path = Files.createTempFile("narratia-input-", ".json");
        try { Files.write(path, root.toString().getBytes(StandardCharsets.UTF_8)); return JsonToJava.loadJSON(path.toString()); }
        finally { Files.deleteIfExists(path); }
    }

    private static JsonObject event(String id) {
        JsonObject e = new JsonObject();
        e.addProperty("_id", id); e.addProperty("title", id); e.addProperty("start", ""); e.addProperty("end", ""); e.addProperty("type", "no type");
        e.add("props", new JsonObject()); return e;
    }

    private static OWLOntology populate(Narrative n) throws Exception {
        OWLOntology o = schema(false); new OWLOntologyPopulator().populateOntology(o, n); return o;
    }

    private static void checkPopulation() throws Exception {
        JsonObject root = new JsonObject(), header = new JsonObject(), events = new JsonObject(), entities = new JsonObject();
        header.addProperty("id", "99001"); header.addProperty("name", "Narratia test"); header.addProperty("author", "tester");
        // Obsolete narrative-level fields must no longer produce local music terms.
        header.addProperty("MusicalGenre", "obsolete"); header.addProperty("MusicalEnvironment", "obsolete");
        root.add("narra", header); root.add("events", events); root.add("entities", entities);
        String[] categories = {"Building", "Church", "Castle", "Monastry", "Epigraph", "rock engraving", "site"};
        String[] types = {"Building", "Church", "Castle", "Monastery", "Epigraph", "RockEngraving", "Site"};
        for (int i = 0; i < categories.length; i++) {
            String id = "Q" + (900 + i);
            JsonObject e = event("ev" + i), p = new JsonObject(), entity = new JsonObject();
            p.addProperty("class", categories[i]); e.getAsJsonObject("props").add(id, p);
            e.addProperty("sketchfabid", "model" + i); e.addProperty("annotationNumber3DModel", "0"); e.addProperty("3DmodelEntityId", id);
            entity.addProperty("enName", types[i]); entity.addProperty("itName", ""); entity.addProperty("enDesc", "Demo");
            entity.addProperty("locatedIn", "Q42942");
            entity.addProperty("timeSpan", "1400/1500");
            entities.add(id, entity); events.add("ev" + i, e);
        }
        JsonObject fallback = event("fallback");
        fallback.addProperty("sketchfabid", "unknown"); fallback.addProperty("annotationNumber3DModel", "2");
        fallback.addProperty("eventMedia", "https://example.org/image,a.jpg");
        fallback.addProperty("eventVideo", "https://example.org/video");
        JsonArray objects = new JsonArray();
        objects.add("https://example.org/document");
        JsonObject interview = new JsonObject(); interview.addProperty("url", "https://example.org/interview"); interview.addProperty("type", "interview"); objects.add(interview);
        fallback.add("objurl", objects); events.add("fallback", fallback);
        OWLOntology o = populate(parse(root));
        String narrative = B + "narrative/N99001";
        for (int i = 0; i < categories.length; i++) {
            String id = "Q" + (900 + i), uri = B + "resource/" + id;
            require(hasType(o, uri, types[i]) && hasType(o, uri, "Tangible_Heritage_Entity"), "Missing Narratia population " + types[i]);
            require(hasEdge(o, uri, "has_former_or_current_location", "https://wikidata.org/entity/Q42942"), "Location lost");
            require(hasEdge(o, uri, "was_brought_into_existence_by", B + "Beginning_of_Existence/" + id), "Beginning lost");
            require(hasEdge(o, B + "Beginning_of_Existence/" + id, "has_time-span", B + "Time-span/" + id + "/1400/1500"), "String beginning value changed");
            require(hasEdge(o, uri + "/model_3d/model" + i, "is_3D_representation_output_of", uri), "Wrong model target");
            require(hasType(o, uri + "/model_3d/model" + i + "/digital_area/0", "Digital_Area"), "Missing area");
        }
        require(!hasType(o, B + "resource/Q906", "Physical_Object"), "Site must not be forced to E19 Physical Object");
        require(count(o, "Beginning_of_Existence") == 7 && count(o, "End_of_Existence") == 0 && count(o, "3D_Model") == 8 && count(o, "Digital_Area") == 8, "Population counts");
        require(hasEdge(o, narrative + "/model_3d/unknown", "is_3D_representation_output_of", narrative + "/event/fallback/tangible_heritage_entity/null"), "Null target fallback");
        require(hasType(o, "https://example.org/image,a.jpg", "Digital_Audiovisual_Object"), "Media URL split");
        require(hasType(o, "https://example.org/video", "Digital_Audiovisual_Object"), "Video lost");
        require(hasType(o, "https://example.org/interview", "Digital_Audiovisual_Object"), "Interview type lost");
        require(hasType(o, "https://example.org/document", "Persistent_Digital_Object"), "Document mapping lost");
        require(hasEdge(o, narrative + "/heritage_digital_twin", "contains", "https://tool.dlnarratives.eu/tester_N99001"), "Named graph lost");
        assertNoRemovedTerms(o);

        // Removed categories are no longer actors/tangibles; they use the legacy unknown-category fallback.
        for (String removed : new String[]{"musician", "interpreter", "artisan", "museum", "private house", "palace", "musical instrument", "music sheet", "MusicalEnsemble"}) {
            String category = narra.triplifier.resource.Entity.normalizeType(removed);
            require(!narra.triplifier.resource.Entity.isActorType(category) && !narra.triplifier.resource.Entity.isTangibleHeritageType(category), "Old category still active: " + removed);
        }
        OpenlletReasoner reasoner = OpenlletReasonerFactory.getInstance().createReasoner(o);
        try { require(reasoner.isConsistent(), "Narratia JSON population inconsistent"); }
        finally { reasoner.dispose(); }
        System.out.println("PASS: Narratia JSON categories, existence/location/3D/media and removal of music fields");
    }

    private static void checkDocumentedExample() throws Exception {
        Narrative narrative = JsonToJava.loadJSON("json/narratia-example.json");
        OWLOntology o = populate(narrative);
        require(narrative.getEvents().size() == 2 && count(o, "Proposition") == 7, "Documented example counts");
        for (String type : new String[]{"Site", "Church", "Castle", "Monastery", "Epigraph", "RockEngraving", "Person"})
            require(count(o, type) == 1, "Example missing " + type);
        require(count(o, "3D_Model") == 2 && count(o, "Digital_Area") == 2, "Example models/areas");
        require(count(o, "Beginning_of_Existence") == 2 && count(o, "Time-Span") == 2, "Example existence metadata");
        require(count(o, "Inscription") == 0 && count(o, "Material") == 0, "Unsupported JSON relations must not be invented");
        require(hasEdge(o, B + "resource/church-demo", "has_former_or_current_location", "https://wikidata.org/entity/Q42942"), "Example location");
        assertNoRemovedTerms(o);
        OpenlletReasoner reasoner = OpenlletReasonerFactory.getInstance().createReasoner(o);
        try { require(reasoner.isConsistent(), "Documented Narratia example inconsistent"); }
        finally { reasoner.dispose(); }
        System.out.println("PASS: documented Narratia JSON example");
    }

    private static JsonObject reference(String qid, String label) {
        JsonObject reference = new JsonObject();
        reference.addProperty("qid", qid); reference.addProperty("label", label);
        reference.addProperty("url", "https://www.wikidata.org/wiki/" + qid);
        return reference;
    }

    private static void note(OWLOntology o, String uri, String text) {
        require(o.containsAxiom(DF.getOWLDataPropertyAssertionAxiom(
                DF.getOWLDataProperty(IRI.create(N + "has_note")), ind(uri), text)), "Inscription text altered: " + text);
    }

    private static void checkNarratiaMetadata() throws Exception {
        JsonObject root = new JsonObject(), header = new JsonObject(), events = new JsonObject(), entities = new JsonObject();
        header.addProperty("id", "99003"); header.addProperty("name", "Inscriptions"); header.addProperty("author", "tester");
        root.add("narra", header); root.add("events", events); root.add("entities", entities);
        JsonObject first = event("first"), second = event("second"); events.add("first", first); events.add("second", second);
        for (int i = 100; i <= 109; i++) {
            String qid = "Q" + i;
            JsonObject entity = new JsonObject(); entity.addProperty("enName", qid); entity.addProperty("itName", ""); entity.addProperty("enDesc", "Example");
            entities.add(qid, entity);
            JsonObject p = new JsonObject(); p.addProperty("class", i == 100 ? "archaeological site" : i == 109 ? "object" : "epigraph");
            first.getAsJsonObject("props").add(qid, p);
            if (i <= 101) second.getAsJsonObject("props").add(qid, p);
        }
        // Catalogue-only person label, not an event proposition.
        JsonObject recipient = new JsonObject(); recipient.addProperty("enName", "Recipient from catalogue"); entities.add("Q200", recipient);
        JsonArray parts = new JsonArray();
        parts.add(reference("Q300", "Temple")); parts.add(reference("Q301", "Natural lake")); parts.add(reference("Q300", "Temple"));
        parts.add(JsonNull.INSTANCE); parts.add(new JsonObject()); parts.add(reference("invalid", "Invalid"));
        entities.getAsJsonObject("Q100").add("partsOfSite", parts);
        String text1 = "  AVGVSTVS & \"Roma\" <test>\n", text2 = "ΔΗΜΟΣ — iscrizione";
        JsonArray texts = new JsonArray(); texts.add(text1); texts.add(text2); texts.add(text1); texts.add(42); texts.add(JsonNull.INSTANCE); texts.add("  ");
        entities.getAsJsonObject("Q101").add("inscriptionText", texts);
        JsonArray dedicatees = new JsonArray(); dedicatees.add("Q200"); dedicatees.add(" Q201 "); dedicatees.add("Q200"); dedicatees.add(JsonNull.INSTANCE); dedicatees.add("bad-qid");
        entities.getAsJsonObject("Q101").add("inscriptionDedicatedTo", dedicatees);
        JsonArray clients = new JsonArray(); clients.add(reference("Q201", "Client and recipient")); clients.add(reference("Q202", "Client")); clients.add(JsonNull.INSTANCE);
        entities.getAsJsonObject("Q101").add("inscriptionClient", clients);
        entities.getAsJsonObject("Q102").addProperty("inscriptionText", "Single text");
        entities.getAsJsonObject("Q103").addProperty("inscriptionDedicatedTo", "Q203");
        JsonArray onlyClients = new JsonArray(); onlyClients.add(reference("Q204", "Client only"));
        entities.getAsJsonObject("Q104").add("inscriptionClient", onlyClients);
        JsonArray works = new JsonArray(); works.add(reference("Q9999", "Ignored work"));
        entities.getAsJsonObject("Q105").add("inscriptionWorkReference", works);
        entities.getAsJsonObject("Q106").add("inscriptionText", JsonNull.INSTANCE);
        entities.getAsJsonObject("Q106").add("inscriptionDedicatedTo", new JsonArray());
        entities.getAsJsonObject("Q106").add("inscriptionClient", new JsonArray());
        entities.getAsJsonObject("Q107").addProperty("inscriptionText", "   ");
        entities.getAsJsonObject("Q107").addProperty("inscriptionDedicatedTo", "invalid");
        entities.getAsJsonObject("Q107").add("inscriptionClient", new JsonObject());
        // Fields on other categories must not fabricate an epigraph or site.
        entities.getAsJsonObject("Q109").addProperty("inscriptionText", "Wrong category");
        entities.getAsJsonObject("Q109").add("partsOfSite", parts);
        Narrative narrative = parse(root);
        require("site".equals(narrative.getEntities().get("Q100").getType()), "archaeological site alias missing");
        require(narrative.getEntities().get("Q100").getPartsOfSite().size() == 3, "Repeated event accumulated site parts");
        OWLOntology o = populate(narrative);
        require(count(o, "Site") == 1 && count(o, "Inscription") == 4, "Optional metadata produced extra site/inscription nodes");
        for (String qid : new String[]{"Q300", "Q301"}) {
            require(hasEdge(o, B + "resource/Q100", "is_physically_composed_of", B + "resource/" + qid), "Missing site component");
            require(hasType(o, B + "resource/" + qid, "Physical_Thing"), "Part must be physical");
            require(hasType(o, B + "resource/" + qid, "Tangible_Heritage_Entity"), "Part must explicitly be tangible heritage");
            require(!hasType(o, B + "resource/" + qid, "Physical_Human_Made_Thing"), "Natural component forced to E24");
        }
        require(o.getObjectPropertyAssertionAxioms(ind(B + "resource/Q100")).stream()
                .filter(a -> a.getProperty().equals(prop(N + "is_physically_composed_of"))).count() == 2, "Duplicated site edges");
        String inscription = B + "resource/Q101/inscription";
        require(hasEdge(o, B + "resource/Q101", "carries", inscription), "Physical carrier link missing");
        note(o, inscription, text1); note(o, inscription, text2);
        require(o.getDataPropertyAssertionAxioms(ind(inscription)).stream()
                .filter(a -> a.getProperty().equals(DF.getOWLDataProperty(IRI.create(N + "has_note"))))
                .count() == 2, "Empty, malformed or duplicate inscription texts");
        for (String qid : new String[]{"Q200", "Q201", "Q202"}) {
            require(hasEdge(o, inscription, "refers_to", B + "resource/" + qid), "Missing inscription person");
            require(hasType(o, B + "resource/" + qid, "Person"), "Client/recipient must be Person");
        }
        require(o.getObjectPropertyAssertionAxioms(ind(inscription)).stream()
                .filter(a -> a.getProperty().equals(prop(N + "refers_to"))).count() == 3, "Client/dedicatee identity not reused");
        require(hasEdge(o, B + "resource/Q103/inscription", "refers_to", B + "resource/Q203"), "String dedicatee");
        require(hasEdge(o, B + "resource/Q104/inscription", "refers_to", B + "resource/Q204"), "Client-only inscription");
        require(!o.containsIndividualInSignature(IRI.create(B + "resource/Q9999")), "Ignored work was triplified");
        for (int i = 105; i <= 109; i++) require(!o.containsIndividualInSignature(IRI.create(B + "resource/Q" + i + "/inscription")), "Empty/unsupported data created inscription Q" + i);
        require(o.containsAxiom(DF.getOWLDataPropertyAssertionAxiom(DF.getOWLDataProperty(IRI.create("http://www.w3.org/2000/01/rdf-schema#label")),
                ind(B + "resource/Q200"), "Recipient from catalogue")), "Catalogue label lost");
        require(o.containsAxiom(DF.getOWLAnnotationAssertionAxiom(DF.getOWLAnnotationProperty(IRI.create("http://www.w3.org/2000/01/rdf-schema#seeAlso")),
                IRI.create(B + "resource/Q202"), IRI.create("https://www.wikidata.org/wiki/Q202"))), "Reference URL not preserved");
        OpenlletReasoner reasoner = OpenlletReasonerFactory.getInstance().createReasoner(o);
        try { require(reasoner.isConsistent(), "Inscription metadata fixture inconsistent"); }
        finally { reasoner.dispose(); }
        Path output = Files.createTempFile("narratia-text-", ".owl");
        try {
            o.getOWLOntologyManager().saveOntology(o, new RDFXMLDocumentFormat(), IRI.create(output.toUri()));
            OWLOntology reloaded = OWLManager.createOWLOntologyManager().loadOntologyFromOntologyDocument(output.toFile());
            note(reloaded, inscription, text1); note(reloaded, inscription, text2);
        } finally { Files.deleteIfExists(output); }
        System.out.println("PASS: site parts, string/array inscription metadata, Person references, optional fields and raw text round-trip");
    }

    private static void checkSuppliedNarratiaJson() throws Exception {
        Narrative narrative = JsonToJava.loadJSON("json/Narratia.json");
        OWLOntology o = populate(narrative);
        require(narrative.getEvents().size() == 9 && count(o, "Proposition") == 36, "Supplied JSON events/propositions lost");
        require(count(o, "Site") == 1 && count(o, "Epigraph") == 2 && count(o, "Inscription") == 1, "Supplied site/epigraph/inscription counts");
        require(count(o, "Monastery") == 2 && count(o, "Castle") == 1 && count(o, "RockEngraving") == 1, "New entity categories lost");
        String site = B + "resource/Q131911880";
        JsonObject root;
        try (java.io.Reader reader = Files.newBufferedReader(Paths.get("json/Narratia.json"), StandardCharsets.UTF_8)) {
            root = new JsonParser().parse(reader).getAsJsonObject();
        }
        JsonArray parts = root.getAsJsonObject("entities").getAsJsonObject("Q131911880").getAsJsonArray("partsOfSite");
        require(parts.size() == 34, "Supplied parts fixture changed");
        for (com.google.gson.JsonElement element : parts) {
            JsonObject part = element.getAsJsonObject();
            String uri = B + "resource/" + part.get("qid").getAsString();
            require(hasEdge(o, site, "is_physically_composed_of", uri), "Missing supplied part " + uri);
            require(hasType(o, uri, "Physical_Thing"), "Missing component classification");
            require(hasType(o, uri, "Tangible_Heritage_Entity"), "Missing tangible heritage classification on supplied part");
            require(o.containsAxiom(DF.getOWLDataPropertyAssertionAxiom(DF.getOWLDataProperty(IRI.create("http://www.w3.org/2000/01/rdf-schema#label")),
                    ind(uri), part.get("label").getAsString())), "Part label lost");
        }
        String inscription = B + "resource/Q48584/inscription";
        require(hasEdge(o, B + "resource/Q48584", "carries", inscription), "Rosetta inscription missing");
        require(hasEdge(o, inscription, "refers_to", B + "resource/Q39957"), "Rosetta client missing");
        require(hasType(o, B + "resource/Q39957", "Person"), "Client must be Person");
        require(!o.containsIndividualInSignature(IRI.create(B + "resource/Q95986885/inscription")), "Work reference alone created inscription");
        require(!o.containsIndividualInSignature(IRI.create(B + "resource/Q734095")), "Work reference must remain ignored");
        require(hasEdge(o, B + "resource/Q6021510", "has_former_or_current_location", "https://wikidata.org/entity/Q959012"), "Monastery location regression");
        require(hasEdge(o, B + "resource/Q48584", "was_brought_into_existence_by", B + "Beginning_of_Existence/Q48584"), "Epigraph beginning regression");
        for (String qid : new String[]{"Q10531864", "Q29415539", "Q95986885", "Q42532385"}) {
            require(!o.containsIndividualInSignature(IRI.create(B + "Beginning_of_Existence/" + qid)), "All-null span created a beginning for " + qid);
            require(!o.containsIndividualInSignature(IRI.create(B + "End_of_Existence/" + qid)), "All-null span created an end for " + qid);
        }
        require(o.getIndividualsInSignature().stream().noneMatch(i -> i.getIRI().toString().startsWith(B + "Time-span/")
                && i.getIRI().toString().endsWith("/null/null")), "All-null span individual leaked into actual Narratia output");
        OpenlletReasoner reasoner = OpenlletReasonerFactory.getInstance().createReasoner(o);
        try { require(reasoner.isConsistent(), "Supplied Narratia JSON inconsistent"); }
        finally { reasoner.dispose(); }
        System.out.println("PASS: Narratia.json, 9 events, 36 propositions, 34 site parts, 1 inscription and Person client; work reference ignored");
    }

    private static void checkExistenceTimeSpans() throws Exception {
        JsonObject allNull = new JsonObject(); allNull.add("start", JsonNull.INSTANCE); allNull.add("end", JsonNull.INSTANCE);
        allNull.add("startSource", JsonNull.INSTANCE); allNull.add("endSource", JsonNull.INSTANCE);
        JsonObject sourceOnly = new JsonObject(); sourceOnly.addProperty("startSource", "P571");
        JsonObject blankEndpoints = new JsonObject(); blankEndpoints.addProperty("start", "  "); blankEndpoints.addProperty("end", "");
        JsonElement[] missingIntervals = {null, JsonNull.INSTANCE, new JsonObject(), allNull, sourceOnly, blankEndpoints,
                new JsonPrimitive(""), new JsonPrimitive("  ")};
        JsonObject root = new JsonObject(), header = new JsonObject(), events = new JsonObject(), entities = new JsonObject();
        header.addProperty("id", "99004"); header.addProperty("name", "Empty intervals"); header.addProperty("author", "tester");
        root.add("narra", header); root.add("events", events); root.add("entities", entities);
        JsonObject event = event("intervals"); events.add("intervals", event);
        for (int i = 0; i < missingIntervals.length * 2 + 7; i++) {
            String id = "Q" + (500 + i);
            JsonObject entity = new JsonObject(); entity.addProperty("enName", id); entity.addProperty("itName", ""); entity.addProperty("enDesc", "Test");
            JsonObject proposition = new JsonObject(); proposition.addProperty("class", "object");
            event.getAsJsonObject("props").add(id, proposition); entities.add(id, entity);
            if (i < missingIntervals.length * 2) {
                JsonElement span = missingIntervals[i % missingIntervals.length];
                if (span != null) entity.add("timeSpan", span);
                if (i >= missingIntervals.length) {
                    JsonObject period = new JsonObject(); period.addProperty("qid", "Q134178"); period.addProperty("label", "Period");
                    entity.add("historicalPeriod", period);
                }
            } else {
                int variant = i - missingIntervals.length * 2;
                if (variant == 2) entity.addProperty("timeSpan", "  1400-1500  ");
                else if (variant == 6) entity.addProperty("timeSpan", "1600/1700");
                else {
                    JsonObject span = new JsonObject();
                    if (variant == 0 || variant == 3) span.addProperty("start", "1400");
                    else if (variant == 4) span.addProperty("start", "1500");
                    else span.add("start", JsonNull.INSTANCE);
                    if (variant == 0) span.add("end", JsonNull.INSTANCE);
                    else span.addProperty("end", variant == 1 ? "1400" : variant == 5 ? "1600" : "1500");
                    entity.add("timeSpan", span);
                }
                if (variant == 3 || variant == 5) {
                    JsonObject period = new JsonObject(); period.addProperty("qid", "Q134178"); period.addProperty("label", "Period");
                    entity.add("historicalPeriod", period);
                }
            }
        }
        Narrative parsed = parse(root);
        for (int i = 0; i < missingIntervals.length * 2; i++) {
            require(parsed.getEntities().get("Q" + (500 + i)).getExistenceStart() == null
                    && parsed.getEntities().get("Q" + (500 + i)).getExistenceEnd() == null,
                    "An absent interval must remain null in Java");
        }
        OWLOntology o = populate(parsed);
        require(count(o, "Beginning_of_Existence") == missingIntervals.length + 6 && count(o, "End_of_Existence") == 4, "Existence event counts");
        require(count(o, "Time-Span") == 8, "Dates must be separate, with shared spans for identical dates");
        require(count(o, "Period") == 1, "Valid periods must be preserved and shared");
        for (int i = 0; i < missingIntervals.length; i++) {
            require(!o.containsIndividualInSignature(IRI.create(B + "Beginning_of_Existence/Q" + (500 + i))), "Unexpected empty beginning");
            require(!o.containsIndividualInSignature(IRI.create(B + "End_of_Existence/Q" + (500 + i))), "Unexpected empty end");
            String beginning = B + "Beginning_of_Existence/Q" + (500 + missingIntervals.length + i);
            require(hasEdge(o, beginning, "falls_within", "https://www.wikidata.org/wiki/Q134178"), "Period-only beginning lost");
            require(o.getObjectPropertyAssertionAxioms(ind(beginning)).stream().noneMatch(a -> a.getProperty().equals(prop(N + "has_time-span"))),
                    "Period-only beginning has an empty interval");
        }
        int firstPartial = 500 + missingIntervals.length * 2;
        require(hasEdge(o, B + "Beginning_of_Existence/Q" + firstPartial, "has_time-span", B + "Time-span/Q" + firstPartial + "/1400"), "Start-only date lost");
        require(!o.containsIndividualInSignature(IRI.create(B + "End_of_Existence/Q" + firstPartial)), "Invented end event");
        require(hasEdge(o, B + "End_of_Existence/Q" + (firstPartial + 1), "has_time-span", B + "Time-span/Q" + (firstPartial + 1) + "/1400"), "End-only date lost");
        require(!o.containsIndividualInSignature(IRI.create(B + "Beginning_of_Existence/Q" + (firstPartial + 1))), "Invented beginning event");
        require("  1400-1500  ".equals(parsed.getEntities().get("Q" + (firstPartial + 2)).getExistenceStart()), "Nonblank string changed");
        for (int variant : new int[]{3, 4, 5}) {
            String qid = "Q" + (firstPartial + variant);
            String end = variant == 5 ? "1600" : "1500";
            require(hasEdge(o, B + "End_of_Existence/" + qid, "has_time-span", B + "Time-span/" + qid + "/" + end), "End date mapping");
            require(o.getObjectPropertyAssertionAxioms(ind(B + "End_of_Existence/" + qid)).stream()
                    .noneMatch(a -> a.getProperty().equals(prop(N + "falls_within"))), "Historical period attached to end");
        }
        require(hasEdge(o, B + "Beginning_of_Existence/Q" + (firstPartial + 3), "has_time-span", B + "Time-span/Q" + (firstPartial + 3) + "/1400"), "Beginning includes end date");
        require(hasEdge(o, B + "Beginning_of_Existence/Q" + (firstPartial + 4), "has_time-span", B + "Time-span/Q" + (firstPartial + 4) + "/1500"), "Same-day span identity");
        require(hasEdge(o, B + "Beginning_of_Existence/Q" + (firstPartial + 5), "falls_within", "https://www.wikidata.org/wiki/Q134178"), "Period with end-only date must retain beginning");
        require(parsed.getEntities().get("Q" + (firstPartial + 6)).getExistenceEnd() == null, "String incorrectly split into start/end");
        require(o.getIndividualsInSignature().stream().noneMatch(i -> i.getIRI().toString().startsWith(B + "Production/")), "Old production IRI generated");
        assertNoRemovedTerms(o);
        OpenlletReasoner reasoner = OpenlletReasonerFactory.getInstance().createReasoner(o);
        try { require(reasoner.isConsistent(), "Empty-span regression fixture inconsistent"); }
        finally { reasoner.dispose(); }
        System.out.println("PASS: distinct existence dates/events, period only on beginning, empty dates suppressed");
    }

    private static void checkLegacyEventTypes() throws Exception {
        JsonObject root = new JsonObject(), header = new JsonObject(), events = new JsonObject();
        header.addProperty("id", "99005"); header.addProperty("name", "Legacy event types"); header.addProperty("author", "tester");
        root.add("narra", header); root.add("events", events); root.add("entities", new JsonObject());
        String[][] types = {{"birth", "E67_Birth"}, {"death", "E69_Death"}, {"joining", "E85_Joining"}, {"leaving", "E86_Leaving"}};
        for (String[] mapping : types) { JsonObject e = event(mapping[0]); e.addProperty("type", mapping[0]); events.add(mapping[0], e); }
        OWLOntology o = populate(parse(root));
        for (String[] mapping : types) require(o.containsAxiom(DF.getOWLClassAssertionAxiom(cls(C + mapping[1]),
                ind(B + "narrative/N99005/event/" + mapping[0]))), "Legacy event not mapped to external CRM: " + mapping[0]);
        assertNoRemovedTerms(o);
        System.out.println("PASS: retired local event aliases use external CRM types");
    }

    private static void checkBibliographicFragments() throws Exception {
        JsonObject root = new JsonObject(), header = new JsonObject(), events = new JsonObject(), catalogue = new JsonObject();
        header.addProperty("id", "99006"); header.addProperty("name", "References"); header.addProperty("author", "tester");
        root.add("narra", header); root.add("events", events); root.add("entities", catalogue);
        JsonObject e = event("references"), p = new JsonObject(), entity = new JsonObject();
        p.addProperty("class", "object"); entity.addProperty("enName", "Object"); entity.addProperty("itName", ""); entity.addProperty("enDesc", "Example");
        catalogue.add("Q600", entity); e.getAsJsonObject("props").add("Q600", p); events.add("references", e);
        for (String kind : new String[]{"primary", "secondary"}) {
            JsonObject source = new JsonObject(); source.addProperty("author", "Author"); source.addProperty("title", kind + " work");
            source.addProperty("text", kind + " passage"); source.addProperty("reference", "page 1");
            JsonArray sources = new JsonArray(); sources.add(source); p.add(kind, sources);
        }
        OWLOntology o = populate(parse(root));
        Set<OWLNamedIndividual> fragments = new HashSet<OWLNamedIndividual>();
        for (OWLNamedIndividual individual : o.getIndividualsInSignature()) {
            String iri = individual.getIRI().toString();
            if (iri.contains("/text-fragment/") || iri.contains("/reference-fragment/")) {
                fragments.add(individual);
                require(hasType(o, iri, "Symbolic_Object"), "Fragment not classified as Symbolic_Object");
            }
        }
        require(fragments.size() == 4, "Bibliographic fragments lost");
        require(o.getSignature().stream().noneMatch(x -> x.getIRI().toString().endsWith("Expression_Fragment")), "Retired fragment class reintroduced by populator");
        require(o.getAxioms(AxiomType.OBJECT_PROPERTY_ASSERTION).stream().anyMatch(a -> a.getProperty().equals(prop(N + "hasTextFragment"))), "Primary text fragment link missing");
        require(o.getAxioms(AxiomType.OBJECT_PROPERTY_ASSERTION).stream().filter(a -> a.getProperty().equals(prop(N + "hasReference"))).count() == 2, "Reference fragment links lost");
        OpenlletReasoner reasoner = OpenlletReasonerFactory.getInstance().createReasoner(o);
        try { require(reasoner.isConsistent(), "Symbolic reference population inconsistent"); }
        finally { reasoner.dispose(); }
        Path path = Files.createTempFile("narratia-namespaces-", ".owl");
        try {
            o.getOWLOntologyManager().saveOntology(o, new RDFXMLDocumentFormat(), IRI.create(path.toUri()));
            OWLOntology reloaded = OWLManager.createOWLOntologyManager().loadOntologyFromOntologyDocument(path.toFile());
            require(reloaded.getSignature().stream().noneMatch(x -> x.getIRI().toString().endsWith("Expression_Fragment")
                    || x.getIRI().toString().startsWith(OTHER_CRM)), "Retired vocabulary survived RDF/XML round-trip");
        } finally { Files.deleteIfExists(path); }
        System.out.println("PASS: Symbolic_Object bibliography, Narrative property mappings and selected CRM namespace");
    }

    private static void checkPartDescriptions() throws Exception {
        JsonObject root = new JsonObject(), header = new JsonObject(), events = new JsonObject(), catalogue = new JsonObject();
        header.addProperty("id", "99007"); header.addProperty("name", "Site descriptions"); header.addProperty("author", "tester");
        root.add("narra", header); root.add("events", events); root.add("entities", catalogue);
        JsonObject e = event("site"), p = new JsonObject(), site = new JsonObject();
        p.addProperty("class", "archaeological site"); e.getAsJsonObject("props").add("Q700", p); events.add("site", e);
        site.addProperty("enName", "Site"); site.addProperty("itName", ""); site.addProperty("enDesc", "Example"); catalogue.add("Q700", site);
        JsonArray parts = new JsonArray();
        String description = "English description with 'quotes' & <markup>";
        for (int i = 701; i <= 704; i++) {
            JsonObject part = reference("Q" + i, "Label " + i);
            part.addProperty("enName", "Not the label"); part.addProperty("itDesc", "Italian description not to use");
            if (i == 701) part.addProperty("enDesc", description);
            if (i == 703) part.add("enDesc", JsonNull.INSTANCE);
            if (i == 704) part.addProperty("enDesc", "  ");
            parts.add(part);
        }
        site.add("partsOfSite", parts);
        OWLOntology o = populate(parse(root));
        for (int i = 701; i <= 704; i++) {
            IRI iri = IRI.create(B + "resource/Q" + i);
            require(o.getAnnotationAssertionAxioms(iri).stream().noneMatch(a -> a.getProperty().getIRI().toString().equals("http://www.w3.org/2000/01/rdf-schema#seeAlso")), "Site part has seeAlso");
            require(o.containsAxiom(DF.getOWLDataPropertyAssertionAxiom(DF.getOWLDataProperty(IRI.create("http://www.w3.org/2000/01/rdf-schema#label")), ind(iri.toString()), "Label " + i)), "label replaced with enName");
            if (i == 701) require(o.containsAxiom(DF.getOWLAnnotationAssertionAxiom(DF.getRDFSComment(), iri, DF.getOWLLiteral(description))), "English description altered/missing");
            else require(o.getAnnotationAssertionAxioms(iri).stream().noneMatch(a -> a.getProperty().equals(DF.getRDFSComment())), "Comment invented from absent English description");
        }
        Narrative actual = JsonToJava.loadJSON("json/narratia3.json");
        OWLOntology actualOntology = populate(actual);
        IRI described = IRI.create(B + "resource/Q29001113");
        require(actualOntology.containsAxiom(DF.getOWLAnnotationAssertionAxiom(DF.getRDFSComment(), described,
                DF.getOWLLiteral("Roman amphitheatre in L'Escala, Spain"))), "narratia3 enDesc missing");
        require(actualOntology.getAnnotationAssertionAxioms(described).stream().noneMatch(a -> a.getProperty().getIRI().toString().equals("http://www.w3.org/2000/01/rdf-schema#seeAlso")), "narratia3 part still has seeAlso");
        require(actualOntology.getAnnotationAssertionAxioms(IRI.create(B + "resource/Q20105807")).stream().noneMatch(a -> a.getProperty().equals(DF.getRDFSComment())), "Empty enDesc created comment");
        OpenlletReasoner reasoner = OpenlletReasonerFactory.getInstance().createReasoner(actualOntology);
        try { require(reasoner.isConsistent(), "narratia3.json inconsistent after namespace migration"); }
        finally { reasoner.dispose(); }
        System.out.println("PASS: site part enDesc/label, no seeAlso or itDesc fallback, narratia3.json");
    }

    private static void checkLegacyNarrative() throws Exception {
        Narrative narrative = JsonToJava.loadJSON("json/1montecastelli.json");
        OWLOntology o = populate(narrative);
        require(narrative.getEvents().size() == 11 && count(o, "Proposition") == 27, "Legacy narrative lost events/propositions");
        require(count(o, "3D_Model") == 1 && count(o, "Digital_Area") == 8, "Legacy models/areas changed");
        require(count(o, "Digital_Audiovisual_Object") == 11 && count(o, "Persistent_Digital_Object") == 1, "Legacy media changed");
        require(hasType(o, "https://tool.dlnarratives.eu/adminNarra.1_N3281", "Heritage_Proposition_Set"), "Legacy HC16 identity lost");
        assertNoRemovedTerms(o);
        System.out.println("PASS: legacy Montecastelli input");
    }
}
