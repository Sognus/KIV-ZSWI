package zswi.util.localization;

/**
 * Jazyky
 */

public enum Language {
	cs_CZ("cs","CZ"),
	en_UK("en","UK");
	
	/** jazyk */
	private String language;
	
	/** zeme */
	private String country;
	
	/**
	 * Vrati instanci jazyka
	 * @param language jazyk
	 * @param country zeme
	 */
	private Language(String language, String country) {
		this.language = language;
		this.country = country;
	}
	
	/** Hodnoty vyctoveho typu */
	private static Language[] languages = values();
	
	/**
	 * Vrati nasledujici polozku
	 * @return nasledujici polozka pole
	 */
	public Language getNext() {
		return languages[(this.ordinal()+1) % languages.length];
	}
	
	/**
	 * Vrati kod jazyka
	 * @return kod jazyka
	 */
	public String getLanguage() {
		return this.language;
	}
	
	/**
	 * Vrati kod zeme
	 * @return kod zeme
	 */
	public String getCountry() {
		return this.country;
	}
	
    /**
     * Vrati dostupne hodnoty
     * @return pole dostupnych hodnot
     */
	public static Language[] getLanguages() {
		return languages;
	}
}
