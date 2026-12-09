package narra.triplifier.resource;

/**
 * set data to represent the User e.g name, URI
 */
public class Entity {
	/** Canonical JSON categories, shared by parser and populator. */
	public static String normalizeType(String value) {
		String type = value == null ? "other" : value.trim().toLowerCase(java.util.Locale.ROOT);
		String key = type.replaceAll("[\\s_-]+", "");
		if (key.equals("rockengraving")) return "rockengraving";
		if (key.equals("archaeologicalsite")) return "site";
		if (key.equals("monastery") || key.equals("monastry")) return "monastery";
		if (key.equals("building") || key.equals("buildings")) return "building";
		if (key.equals("organisation")) return "organization";
		return type;
	}

	public static boolean isActorType(String type) {
		return "person".equals(type) || "organization".equals(type);
	}

	public static boolean isBuildingType(String type) {
		return "building".equals(type) || "church".equals(type)
				|| "castle".equals(type) || "monastery".equals(type);
	}

	public static boolean isTangibleHeritageType(String type) {
		return isBuildingType(type) || "site".equals(type) || "epigraph".equals(type) || "rockengraving".equals(type);
	}
	
	 private String URI;
	 private String id;
	 private String name;
	 private String desc;
	 protected String type;
	 private String historicalPeriodQid;
	 private String historicalPeriodLabel;
	 private String existenceStart;
	 private String existenceEnd;
	 private String locatedIn;
	 private java.util.List<String> wikidataTypeIds = new java.util.ArrayList<String>();
	 private java.util.List<WikidataReference> partsOfSite = new java.util.ArrayList<WikidataReference>();
	 private java.util.List<String> inscriptionTexts = new java.util.ArrayList<String>();
	 private java.util.List<WikidataReference> inscriptionDedicatedTo = new java.util.ArrayList<WikidataReference>();
	 private java.util.List<WikidataReference> inscriptionClients = new java.util.ArrayList<WikidataReference>();

	 public java.util.List<String> getWikidataTypeIds() { return wikidataTypeIds; }
	 public void setWikidataTypeIds(java.util.List<String> values) { wikidataTypeIds = values; }
	 public java.util.List<WikidataReference> getPartsOfSite() { return partsOfSite; }
	 public void setPartsOfSite(java.util.List<WikidataReference> values) { partsOfSite = values; }
	 public java.util.List<String> getInscriptionTexts() { return inscriptionTexts; }
	 public void setInscriptionTexts(java.util.List<String> values) { inscriptionTexts = values; }
	 public java.util.List<WikidataReference> getInscriptionDedicatedTo() { return inscriptionDedicatedTo; }
	 public void setInscriptionDedicatedTo(java.util.List<WikidataReference> values) { inscriptionDedicatedTo = values; }
	 public java.util.List<WikidataReference> getInscriptionClients() { return inscriptionClients; }
	 public void setInscriptionClients(java.util.List<WikidataReference> values) { inscriptionClients = values; }

	 public String getLocatedIn() { return locatedIn; }
	 public void setLocatedIn(String qid) { locatedIn = qid; }

	 public String getHistoricalPeriodQid() { return historicalPeriodQid; }
	 public void setHistoricalPeriodQid(String qid) { historicalPeriodQid = qid; }
	 public String getHistoricalPeriodLabel() { return historicalPeriodLabel; }
	 public void setHistoricalPeriodLabel(String label) { historicalPeriodLabel = label; }
	 public String getExistenceStart() { return existenceStart; }
	 public String getExistenceEnd() { return existenceEnd; }
	 public void setExistenceStart(String value) { existenceStart = nonblank(value); }
	 public void setExistenceEnd(String value) { existenceEnd = nonblank(value); }
	 private static String nonblank(String value) { return value == null || value.trim().isEmpty() ? null : value; }
			
		public void setURI(String URI){
			this.URI = URI;
		}
		
		public String getURI(){
			return URI;
		}
		
		public String getType() {
			return type;
		}
		
		public void setID(String id){
			this.id = id;
		}
		
		public String getID(){
			return id;
		}

		public void setName(String name) {
			this.name = name;
		}
		
		public String getName() {
			return name;
		}
		
		public void setDescription(String desc) {
			this.desc = desc;
		}
		
		public String getDescription() {
			return desc;
		}
}
