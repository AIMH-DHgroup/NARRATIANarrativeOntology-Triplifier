package narra.triplifier.model;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import narra.triplifier.resource.Vocabulary;
import narra.triplifier.resource.CrmNamespace;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLEntity;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.util.OWLEntityRenamer;

/** Normalizes either CRM vocabulary to the configured one, and always removes retired fragment types. */
final class ReferenceOntologyMigration {
	private ReferenceOntologyMigration() { }

	static void prepare(OWLOntology model) {
		Set<OWLOntology> closure = model.getImportsClosure();
		Map<OWLEntity, IRI> replacements = new HashMap<OWLEntity, IRI>();
		for (OWLOntology ontology : closure) {
			for (OWLEntity entity : ontology.getSignature()) {
				String iri = entity.getIRI().toString();
				String selectedIri = CrmNamespace.normalizeIri(iri);
				if (!iri.equals(selectedIri)) replacements.put(entity, IRI.create(selectedIri));
			}
		}
		if (!replacements.isEmpty()) {
			OWLEntityRenamer renamer = new OWLEntityRenamer(model.getOWLOntologyManager(), closure);
			model.getOWLOntologyManager().applyChanges(renamer.changeIRI(replacements));
		}
		// Remove the retired fragment type even if it was already declared by the loaded profile.
		Set<IRI> removed = new HashSet<IRI>();
		removed.add(IRI.create(Vocabulary.narra + "Expression_Fragment"));
		removed.add(IRI.create(Vocabulary.narrativeOnt + "Expression_Fragment"));
		removed.add(IRI.create(Vocabulary.efrbroo + "F23_Expression_Fragment"));
		removed.add(IRI.create("http://erlangen-crm.org/efrbroo/F23_Expression_Fragment"));
		for (OWLOntology ontology : closure) {
			Set<OWLAxiom> axioms = new HashSet<OWLAxiom>();
			for (OWLAxiom axiom : ontology.getAxioms()) {
				if (axiom.getSignature().stream().anyMatch(e -> removed.contains(e.getIRI()))) axioms.add(axiom);
			}
			for (IRI iri : removed) axioms.addAll(ontology.getAnnotationAssertionAxioms(iri));
			ontology.getOWLOntologyManager().removeAxioms(ontology, axioms);
		}
	}
}
