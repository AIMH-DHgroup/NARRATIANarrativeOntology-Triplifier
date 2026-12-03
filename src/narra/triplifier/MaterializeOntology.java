package narra.triplifier;

import java.io.File;
import java.io.FileOutputStream;

import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.formats.TurtleDocumentFormat;
import org.semanticweb.owlapi.model.*;

import org.semanticweb.owlapi.reasoner.NodeSet;

import openllet.owlapi.OpenlletReasoner;
import openllet.owlapi.OpenlletReasonerFactory;

import org.semanticweb.owlapi.io.FileDocumentSource;
import org.semanticweb.owlapi.model.MissingImportHandlingStrategy;
import org.semanticweb.owlapi.model.OWLOntologyLoaderConfiguration;

public class MaterializeOntology {

    public static void main(String[] args) throws Exception {

        // ====== CONFIGURA QUI I PERCORSI ======
        String inputPath  = "C:\\Users\\emale\\Downloads\\imago-archive-inferences.ttl\\imago-geosparql.ttl";
        String outputPath = "C:\\Users\\emale\\Downloads\\imago-archive-inferences.ttl\\imago-geosparql-inferences.ttl";
        // ======================================

        OWLOntologyManager manager = OWLManager.createOWLOntologyManager();

        // Carica ontologia
        //OWLOntology ontology = manager.loadOntologyFromOntologyDocument(new File(inputPath));
        OWLOntologyLoaderConfiguration config =
        	    new OWLOntologyLoaderConfiguration()
        	        .setMissingImportHandlingStrategy(MissingImportHandlingStrategy.SILENT)
        	        .setLoadAnnotationAxioms(true);

        	OWLOntology ontology =
        	    manager.loadOntologyFromOntologyDocument(
        	        new FileDocumentSource(new File(inputPath)),
        	        config
        	    );        
        
        System.out.println("Ontologia caricata.");

        // Crea reasoner
        OpenlletReasoner reasoner =
                OpenlletReasonerFactory.getInstance().createReasoner(ontology);

        reasoner.precomputeInferences();

      //  if (!reasoner.isConsistent()) {
        //    System.out.println("Ontologia NON consistente.");
          //  return;
       // }

        System.out.println("Ontologia consistente. Inizio materializzazione...");

        OWLDataFactory df = manager.getOWLDataFactory();

        // ---- MATERIALIZZA CLASS ASSERTIONS ----
        for (OWLNamedIndividual ind : ontology.getIndividualsInSignature()) {

            NodeSet<OWLClass> inferredTypes = reasoner.getTypes(ind, false);

            for (OWLClass cls : inferredTypes.getFlattened()) {

                OWLClassAssertionAxiom ax =
                        df.getOWLClassAssertionAxiom(cls, ind);

                if (!ontology.containsAxiom(ax)) {
                    manager.addAxiom(ontology, ax);
                }
            }
        }

        // ---- MATERIALIZZA OBJECT PROPERTY ASSERTIONS (incluse inverse) ----
        for (OWLNamedIndividual ind : ontology.getIndividualsInSignature()) {

            for (OWLObjectProperty prop : ontology.getObjectPropertiesInSignature()) {

                NodeSet<OWLNamedIndividual> values =
                        reasoner.getObjectPropertyValues(ind, prop);

                for (OWLNamedIndividual value : values.getFlattened()) {

                    OWLObjectPropertyAssertionAxiom ax =
                            df.getOWLObjectPropertyAssertionAxiom(prop, ind, value);

                    if (!ontology.containsAxiom(ax)) {
                        manager.addAxiom(ontology, ax);
                    }
                }
            }
        }

        System.out.println("Materializzazione completata.");

        // Salva in Turtle
        manager.saveOntology(
                ontology,
                new TurtleDocumentFormat(),
                new FileOutputStream(new File(outputPath))
        );

        System.out.println("Ontologia salvata in: " + outputPath);

        reasoner.dispose();
    }
}