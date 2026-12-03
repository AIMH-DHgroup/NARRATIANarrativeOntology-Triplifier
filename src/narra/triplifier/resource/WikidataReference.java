package narra.triplifier.resource;

/** Reference embedded in an entity's metadata, not necessarily in the entity catalogue. */
public class WikidataReference {
	private final String qid;
	private final String label;
	private final String url;
	private final String englishDescription;

	public WikidataReference(String qid, String label, String url) {
		this(qid, label, url, "");
	}

	public WikidataReference(String qid, String label, String url, String englishDescription) {
		this.qid = qid;
		this.label = label;
		this.url = url;
		this.englishDescription = englishDescription == null ? "" : englishDescription;
	}

	public String getQid() { return qid; }
	public String getLabel() { return label; }
	public String getUrl() { return url; }
	public String getEnglishDescription() { return englishDescription; }
}
