package narra.triplifier.resource;

import java.util.Locale;

/** A digital resource, preserving the optional metadata supplied by the JSON. */
public class DigitalObject {
	private final String url;
	private final String title;
	private final String type;
	private final String mediaType;

	public DigitalObject(String url, String title, String type, String mediaType) {
		this.url = clean(url);
		this.title = clean(title);
		this.type = clean(type);
		this.mediaType = clean(mediaType);
	}

	private static String clean(String value) {
		return value == null ? "" : value.trim();
	}

	public String getUrl() { return url; }
	public String getTitle() { return title; }
	public String getType() { return type; }
	public String getMediaType() { return mediaType; }

	public boolean isAudiovisual() {
		String format = mediaType.toLowerCase(Locale.ROOT);
		String category = type.toLowerCase(Locale.ROOT).replaceAll("[\\s_-]+", "");
		return format.equals("image") || format.equals("video") || format.equals("audio")
				|| format.startsWith("image/") || format.startsWith("video/") || format.startsWith("audio/")
				|| category.equals("interview") || category.equals("interviews")
				|| category.equals("historicalrecording") || category.equals("historicalrecordings")
				|| category.equals("modernperformance") || category.equals("modernperformances")
				|| category.equals("reconstruction") || category.equals("reconstructions");
	}
}
