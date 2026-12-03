import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;
import javax.xml.parsers.DocumentBuilderFactory;
import narra.triplifier.model.JsonToJava;
import narra.triplifier.model.OWLOntologyCreator;
import narra.triplifier.model.OWLOntologyCreatorNoSupport;
import narra.triplifier.model.OWLOntologyPopulator;
import narra.triplifier.model.OntologyExportModels;
import narra.triplifier.reasoner.ImportAxioms;
import narra.triplifier.resource.Vocabulary;
import narra.triplifier.util.Log4JClass;
import openllet.owlapi.OpenlletReasoner;
import openllet.owlapi.PelletReasoner;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.formats.RDFXMLDocumentFormat;
import org.semanticweb.owlapi.model.*;
import org.semanticweb.owlapi.reasoner.BufferingMode;

/** Verifies export provenance, complete validation and RDF/XML prefixes without invoking Fuseki. */
public class OntologyExportTest {
    private static final OWLDataFactory DF = OWLManager.getOWLDataFactory();
    private static final String N = Vocabulary.narra;
    private static final String C = Vocabulary.ecrm;

    public static void main(String[] args) throws Exception {
        Properties config = new Properties();
        require(OntologyExportModels.exportReferences(config), "Default must preserve full export");
        config.setProperty("export_reference_ontologies", " false ");
        require(!OntologyExportModels.exportReferences(config), "False/whitespace parsing");
        config.setProperty("export_reference_ontologies", "TRUE");
        require(OntologyExportModels.exportReferences(config), "True parsing");
        config.setProperty("export_reference_ontologies", "typo");
        try { OntologyExportModels.exportReferences(config); throw new AssertionError("Invalid export mode accepted"); }
        catch (IllegalArgumentException expected) { }
        checkExport(false, false);
        checkExport(true, false);
        checkExport(false, true);
        System.out.println("PASS: full/compact export, imported/SWRL validation, inference isolation and RDF/XML namespaces");
    }

    private static void checkExport(boolean exportReferences, boolean noSupport) throws Exception {
        Properties config = new Properties();
        config.setProperty("export_reference_ontologies", Boolean.toString(exportReferences));
        OWLOntologyManager manager = OWLManager.createOWLOntologyManager();
        OWLOntology reference = manager.loadOntologyFromOntologyDocument(Paths.get("modelDoc/imported-ontologies.owl").toFile());
        OWLClass referenceOnly = cls("urn:reference:unrelated");
        OWLAxiom marker = DF.getOWLDeclarationAxiom(referenceOnly);
        reference.addAxiom(marker);
        // Already present in the reference, but also deliberately emitted by the Java creator.
        OWLAxiom shared = DF.getOWLDeclarationAxiom(cls(N + "Narrative"));
        reference.addAxiom(shared);
        OWLOntology imported = manager.createOntology(IRI.create("urn:reference:imported"));
        OWLClass importedOnly = cls("urn:reference:imported-only");
        imported.addAxiom(DF.getOWLDeclarationAxiom(importedOnly));
        imported.addAxiom(DF.getOWLDisjointClassesAxiom(cls(N + "Building"), cls("urn:reference:forbidden-building")));
        manager.applyChange(new AddImport(reference, DF.getOWLImportsDeclaration(IRI.create("urn:reference:imported"))));
        manager.applyChange(new AddOntologyAnnotation(reference, DF.getOWLAnnotation(DF.getRDFSComment(), DF.getOWLLiteral("Reference-only metadata"))));

        // Reference-side SWRL rule, not part of the generated export schema.
        OWLClass inferredOnly = cls("urn:reference:inferred-only");
        SWRLVariable x = DF.getSWRLVariable(IRI.create("urn:rule:x"));
        SWRLRule rule = DF.getSWRLRule(Collections.singleton(DF.getSWRLClassAtom(cls(N + "Castle"), x)),
                Collections.singleton(DF.getSWRLClassAtom(inferredOnly, x)));
        reference.addAxiom(rule);

        OntologyExportModels models = new OntologyExportModels(reference, OntologyExportModels.exportReferences(config));
        OWLOntology generated = models.getGeneratedOntology();
        require(models.getValidationOntology() == reference, "Validation must keep the reference model");
        require((generated == reference) == exportReferences, "Wrong generation model for export mode");
        if (!exportReferences) require(generated.getAxiomCount() == 0 && generated.getImportsDeclarations().isEmpty()
                && generated.getAnnotations().isEmpty(), "Compact model must start empty");

        OpenlletReasoner validation = new PelletReasoner(reference, BufferingMode.NON_BUFFERING);
        try {
            if (noSupport) new OWLOntologyCreatorNoSupport(manager, generated).createOntology();
            else new OWLOntologyCreator(manager, generated).createOntology();
            models.includeGeneratedAxiomsForValidation();
            if (!noSupport) new OWLOntologyPopulator().populateOntology(generated, JsonToJava.loadJSON("json/narratia-example.json"));
            else {
                type(generated, "urn:export:castle", N + "Castle");
                type(generated, "urn:export:narrative", N + "Narrative");
            }
            Set<OWLAxiom> generatedAxioms = new HashSet<OWLAxiom>(generated.getAxioms());
            models.includeGeneratedAxiomsForValidation();
            require(validation.isConsistent(), "Complete validation failed on valid data");
            String castle = noSupport ? "urn:export:castle" : Vocabulary.base + "resource/castle-demo";
            require(validation.getTypes(ind(castle), false).containsEntity(inferredOnly), "Reference SWRL rule unavailable to validation");
            require(reference.getImportsClosure().contains(imported), "Validation imports lost");

            boolean[] inferenceOptions = new boolean[12]; inferenceOptions[0] = true;
            OWLOntology materialized = new ImportAxioms(Log4JClass.getLogger(), manager).ontologyFromOpenllet(validation, inferenceOptions);
            require(materialized.containsAxiom(DF.getOWLClassAssertionAxiom(inferredOnly, ind(castle))), "Expected materialized inference missing");
            require(models.selectExportOntology(materialized) == (exportReferences ? materialized : generated), "Reasoning must not replace compact export");

            OWLOntology output = models.selectExportOntology(reference);
            require(output.containsAxiom(shared), "A Java axiom shared with the reference was incorrectly subtracted");
            require(output.containsAxiom(marker) == exportReferences, "Reference-only axiom leakage/missing full export");
            require(output.containsAxiom(rule) == exportReferences, "Reference SWRL export policy");
            if (!exportReferences) {
                require(output.getAxioms().equals(generatedAxioms), "Compact output changed during reference reasoning");
                require(output.getImportsDeclarations().isEmpty() && output.getAnnotations().isEmpty(), "Reference imports/metadata leaked");
                require(!output.containsClassInSignature(importedOnly.getIRI()), "Imported unrelated class leaked");
                require(!output.containsAxiom(DF.getOWLClassAssertionAxiom(inferredOnly, ind(castle))), "Reference inference leaked into compact export");
                require(output.containsAxiom(DF.getOWLEquivalentClassesAxiom(cls(N + "Physical_Thing"), cls(C + "E18_Physical_Thing"))), "External equivalence was removed");
            }
            RDFXMLDocumentFormat format = models.documentFormat(output, config);
            if (!exportReferences) {
                require(Vocabulary.narra.equals(format.getPrefix("narra:")), "Narratia prefix missing");
                require(Vocabulary.narrativeOnt.equals(format.getPrefix("narrativeOnt:")), "Narrative prefix missing");
                require(C.equals(format.getPrefix("ecrm:")), "Selected CRM prefix missing");
                require(Vocabulary.hdto.equals(format.getPrefix("hdto:")), "HDT prefix missing");
                Path file = Files.createTempFile("narratia-compact-", ".owl");
                try {
                    manager.saveOntology(output, format, IRI.create(file.toUri()));
                    DocumentBuilderFactory xml = DocumentBuilderFactory.newInstance(); xml.setNamespaceAware(true);
                    org.w3c.dom.Element document = xml.newDocumentBuilder().parse(file.toFile()).getDocumentElement();
                    for (String prefix : new String[]{"narra", "narrativeOnt", "ecrm", "hdto", "geo", "crmdig"})
                        require(!document.getAttribute("xmlns:" + prefix).isEmpty(), "Serialized XML namespace missing: " + prefix);
                    OWLOntology reloaded = OWLManager.createOWLOntologyManager().loadOntologyFromOntologyDocument(file.toFile());
                    require(reloaded.getImportsDeclarations().isEmpty(), "Compact RDF/XML imports references");
                    require(!reloaded.containsClassInSignature(referenceOnly.getIRI()) && !reloaded.containsClassInSignature(importedOnly.getIRI()), "Unrelated reference vocabulary after round-trip");
                    require(reloaded.containsAxiom(shared), "Generated declaration lost in RDF/XML");
                    Set<OWLAxiom> missing = new HashSet<OWLAxiom>(output.getLogicalAxioms());
                    missing.removeAll(reloaded.getLogicalAxioms());
                    // Existing population code writes some RDFS metadata as data-property assertions.
                    // RDF/XML reload recognizes these reserved predicates as annotations: verify the
                    // exact subject/predicate/literal survived, rather than changing the application model.
                    for (OWLAxiom axiom : new HashSet<OWLAxiom>(missing)) {
                        if (!(axiom instanceof OWLDataPropertyAssertionAxiom)) continue;
                        OWLDataPropertyAssertionAxiom data = (OWLDataPropertyAssertionAxiom) axiom;
                        IRI predicate = data.getProperty().asOWLDataProperty().getIRI();
                        if ((predicate.equals(DF.getRDFSComment().getIRI()) || predicate.equals(DF.getRDFSLabel().getIRI()))
                                && !data.getSubject().isAnonymous()
                                && reloaded.containsAxiom(DF.getOWLAnnotationAssertionAxiom(DF.getOWLAnnotationProperty(predicate),
                                        data.getSubject().asOWLNamedIndividual().getIRI(), data.getObject()))) missing.remove(axiom);
                    }
                    Set<OWLAxiom> added = new HashSet<OWLAxiom>(reloaded.getLogicalAxioms());
                    added.removeAll(output.getLogicalAxioms());
                    require(missing.isEmpty() && added.isEmpty(), "Generated logical axioms changed in compact RDF/XML. Missing: " + missing + "; added: " + added);
                } finally { Files.deleteIfExists(file); }

                // A local-only reasoner cannot see the reference constraints; complete validation must reject the conflict.
                type(generated, "urn:export:contradiction", N + "Physical_Thing");
                type(generated, "urn:export:contradiction", N + "Conceptual_Object");
                type(generated, "urn:export:import-conflict", N + "Building");
                type(generated, "urn:export:import-conflict", "urn:reference:forbidden-building");
                OpenlletReasoner localOnly = new PelletReasoner(generated, BufferingMode.NON_BUFFERING);
                try { require(localOnly.isConsistent(), "Regression fixture should require reference axioms to detect the conflict"); }
                finally { localOnly.dispose(); }
                models.includeGeneratedAxiomsForValidation();
                require(!validation.isConsistent(), "Compact mode bypassed full consistency validation");
            } else {
                require(output == reference && output.getImportsDeclarations().size() == 1, "Full mode changed the original export model");
                config.setProperty("expandOntology", "true");
                require(Vocabulary.narra.equals(models.documentFormat(output, config).getPrefix("narra:")), "Legacy prefix flag changed");
            }
        } finally { validation.dispose(); }
        System.out.println("PASS: export_reference_ontologies=" + exportReferences + ", noSupport=" + noSupport);
    }

    private static OWLClass cls(String iri) { return DF.getOWLClass(IRI.create(iri)); }
    private static OWLNamedIndividual ind(String iri) { return DF.getOWLNamedIndividual(IRI.create(iri)); }
    private static void type(OWLOntology ontology, String individual, String type) {
        ontology.addAxiom(DF.getOWLClassAssertionAxiom(cls(type), ind(individual)));
    }
    private static void require(boolean ok, String message) { if (!ok) throw new AssertionError(message); }
}
