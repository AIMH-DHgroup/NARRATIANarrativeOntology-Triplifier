package narra.triplifier.resource;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Properties;

/** One immutable CRM namespace selection per execution, shared by vocabularies and migration. */
public final class CrmNamespace {
	public static final String CIDOC = "http://www.cidoc-crm.org/cidoc-crm/";
	public static final String ERLANGEN = "http://erlangen-crm.org/current/";
	public static final String SYSTEM_PROPERTY = "narra.crm.namespace";
	private static final String[][] RENAMED_TERMS = {
		{"E24_Physical_Man-Made_Thing", "E24_Physical_Human-Made_Thing"},
		{"E71_Man-Made_Thing", "E71_Human-Made_Thing"},
		{"E22_Man-Made_Object", "E22_Human-Made_Object"},
		{"E25_Man-Made_Feature", "E25_Human-Made_Feature"}
	};
	private static final String SELECTED = readSelection();

	private CrmNamespace() { }

	private static String readSelection() {
		String value = System.getProperty(SYSTEM_PROPERTY);
		if (value == null || value.trim().isEmpty()) {
			Properties config = new Properties();
			try (InputStream input = CrmNamespace.class.getResourceAsStream("/config.properties")) {
				if (input != null) config.load(input);
			} catch (IOException e) {
				throw new IllegalStateException("Cannot read CRM namespace from config.properties", e);
			}
			value = config.getProperty("crm_namespace", "cidoc-crm");
		}
		String mode = value.trim().toLowerCase(Locale.ROOT);
		if (mode.isEmpty() || mode.equals("cidoc-crm")) return CIDOC;
		if (mode.equals("erlangen")) return ERLANGEN;
		throw new IllegalArgumentException("Invalid crm_namespace '" + value
				+ "': use cidoc-crm or erlangen (or -D" + SYSTEM_PROPERTY + "=...)");
	}

	public static String getNamespace() { return SELECTED; }
	public static boolean isErlangen() { return ERLANGEN.equals(SELECTED); }
	public static String getMode() { return isErlangen() ? "erlangen" : "cidoc-crm"; }

	/** Accepts either spelling and returns the local name for the selected vocabulary. */
	public static String localName(String name) {
		for (String[] pair : RENAMED_TERMS) {
			if (name.equals(pair[0]) || name.equals(pair[1])) return pair[isErlangen() ? 0 : 1];
		}
		return name;
	}

	/** Rebase CRM terms from either supported namespace; leave other vocabularies untouched. */
	public static String normalizeIri(String iri) {
		if (iri.startsWith(ERLANGEN)) return SELECTED + localName(iri.substring(ERLANGEN.length()));
		if (iri.startsWith(CIDOC)) return SELECTED + localName(iri.substring(CIDOC.length()));
		return iri;
	}
}
