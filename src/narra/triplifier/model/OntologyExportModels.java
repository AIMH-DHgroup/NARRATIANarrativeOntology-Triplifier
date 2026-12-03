package narra.triplifier.model;

import java.util.Properties;
import narra.triplifier.resource.Vocabulary;
import org.semanticweb.owlapi.formats.RDFXMLDocumentFormat;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.model.OWLOntologyCreationException;

/** Keeps generated axioms separate from reference axioms when compact export is requested. */
public final class OntologyExportModels {
	private final boolean exportReferences;
	private final OWLOntology validationOntology;
	private final OWLOntology generatedOntology;

	public OntologyExportModels(OWLOntology referenceOntology, boolean exportReferences) throws OWLOntologyCreationException {
		if (referenceOntology == null) throw new IllegalArgumentException("Reference ontology is required for validation");
		this.exportReferences = exportReferences;
		this.validationOntology = referenceOntology;
		if (exportReferences) {
			// Preserve the original pipeline: generate and validate in the loaded ontology.
			this.generatedOntology = referenceOntology;
		} else {
			// The empty export model must not inherit imports, annotations or axioms from the base.
			ReferenceOntologyMigration.prepare(referenceOntology);
			this.generatedOntology = referenceOntology.getOWLOntologyManager().createOntology();
		}
	}

	public static boolean exportReferences(Properties properties) {
		String value = properties.getProperty("export_reference_ontologies", "true").trim();
		if ("true".equalsIgnoreCase(value)) return true;
		if ("false".equalsIgnoreCase(value)) return false;
		throw new IllegalArgumentException("Invalid export_reference_ontologies '" + value + "': use true or false");
	}

	public OWLOntology getValidationOntology() { return validationOntology; }
	public OWLOntology getGeneratedOntology() { return generatedOntology; }

	/** Call after schema generation and after population, before checking the reasoner. */
	public void includeGeneratedAxiomsForValidation() {
		if (!exportReferences) {
			validationOntology.getOWLOntologyManager().addAxioms(validationOntology, generatedOntology.getAxioms());
		}
	}

	/** In compact mode, even inferred reference axioms must never leak into the saved model. */
	public OWLOntology selectExportOntology(OWLOntology completeOrInferredOntology) {
		return exportReferences ? completeOrInferredOntology : generatedOntology;
	}

	public RDFXMLDocumentFormat documentFormat(OWLOntology output, Properties properties) {
		if (exportReferences) {
			// Keep the existing complete-export formatting behavior, including its legacy flag.
			return "true".equalsIgnoreCase(properties.getProperty("expandOntology"))
					? (RDFXMLDocumentFormat) OWLOntologyCreator.setRdfPrefix(output) : new RDFXMLDocumentFormat();
		}
		RDFXMLDocumentFormat format = (RDFXMLDocumentFormat) OWLOntologyCreator.setRdfPrefix(output);
		// Namespace declarations are retained independently of whether reference axioms are exported.
		format.setPrefix("rdf:", "http://www.w3.org/1999/02/22-rdf-syntax-ns#");
		format.setPrefix("owl:", "http://www.w3.org/2002/07/owl#");
		format.setPrefix("xsd:", "http://www.w3.org/2001/XMLSchema#");
		format.setPrefix("geo:", Vocabulary.geo);
		format.setPrefix("crmgeo:", Vocabulary.crmgeo);
		format.setPrefix("crmsci:", Vocabulary.crmsci);
		format.setPrefix("wikidata:", Vocabulary.wikidata);
		format.setPrefix("dcterms:", Vocabulary.dcterms);
		format.setPrefix("foaf:", Vocabulary.foaf);
		return format;
	}
}
