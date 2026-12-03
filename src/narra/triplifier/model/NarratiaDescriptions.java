package narra.triplifier.model;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.HashSet;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import narra.triplifier.resource.Vocabulary;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAnnotationAssertionAxiom;
import org.semanticweb.owlapi.model.OWLDataFactory;
import org.semanticweb.owlapi.model.OWLOntology;

/** Shared snapshot of active HTML descriptions. This changes annotations, never logical axioms. */
final class NarratiaDescriptions {
	private NarratiaDescriptions() { }

	static void applyTo(OWLOntology ontology) throws Exception {
		InputStream input = NarratiaDescriptions.class.getResourceAsStream("/narratia-descriptions.json");
		if (input == null) throw new IllegalStateException("Missing classpath resource narratia-descriptions.json");
		JsonObject descriptions;
		try (InputStreamReader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
			descriptions = new JsonParser().parse(reader).getAsJsonObject();
		}
		OWLDataFactory factory = ontology.getOWLOntologyManager().getOWLDataFactory();
		for (Map.Entry<String, JsonElement> entry : descriptions.entrySet()) {
			IRI iri = IRI.create(Vocabulary.narra + entry.getKey());
			// Do not resurrect omitted classes or add support aliases to the NoSupport variant.
			if (!ontology.containsEntityInSignature(iri)) continue;
			for (OWLAnnotationAssertionAxiom axiom : new HashSet<OWLAnnotationAssertionAxiom>(ontology.getAnnotationAssertionAxioms(iri))) {
				if (axiom.getProperty().equals(factory.getRDFSComment())) ontology.removeAxiom(axiom);
			}
			String description = entry.getValue().getAsString();
			IRI narrativeIRI = IRI.create(Vocabulary.narrativeOnt + entry.getKey());
			boolean aligned = ontology.containsAxiom(factory.getOWLEquivalentClassesAxiom(factory.getOWLClass(iri), factory.getOWLClass(narrativeIRI)))
					|| ontology.containsAxiom(factory.getOWLEquivalentObjectPropertiesAxiom(factory.getOWLObjectProperty(iri), factory.getOWLObjectProperty(narrativeIRI)))
					|| ontology.containsAxiom(factory.getOWLEquivalentDataPropertiesAxiom(factory.getOWLDataProperty(iri), factory.getOWLDataProperty(narrativeIRI)));
			if (aligned) description += " Equivalent to the Narrative Ontology term " + narrativeIRI + ".";
			ontology.addAxiom(factory.getOWLAnnotationAssertionAxiom(factory.getRDFSComment(), iri,
					factory.getOWLLiteral(description, "en")));
		}
	}
}
