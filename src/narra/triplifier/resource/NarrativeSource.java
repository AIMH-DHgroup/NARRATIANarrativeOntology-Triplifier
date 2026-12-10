package narra.triplifier.resource;

/** Source documenting the provenance of a narrative. */
public class NarrativeSource {
	private final String path;
	private final String citation;

	public NarrativeSource(String path, String citation) {
		this.path = path;
		this.citation = citation;
	}

	public String getPath() { return path; }
	public String getCitation() { return citation; }
}
