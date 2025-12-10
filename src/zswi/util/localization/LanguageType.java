package zswi.util.localization;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Seznam jazyku
 */
public enum LanguageType {

	CZECH("Čeština", "cs"),
	ENGLISH("English", "en"),
	FRENCH("Français", "fr"),
	GERMAN("Deutsch", "de"),
	POLISH("Polski", "pl"),
	OTHER("Other", "en");

	/** nazev jazyka */
	private final String language;
	
	/** kod jazyka */
	private final String code;
	
	/**
	 * Konstruktor
	 * @param language nazev jazyka
	 * @param code kod jazyka
	 */
	private LanguageType(String language, String code) {
		this.language = language;
		this.code = code;
	}
	
	/** 
	 * Vrati nazev jazyka
	 * @return language nazev jazyka
	 */
	public String getLanguage() {
		return this.language;
	}
	
	/**
	 * Vrati kod jazyka
	 * @return code kod jazyka
	 */
	public String getCode() {
		return this.code;
	}
	
	@Override
	public String toString() {
		return this.language + " [" + this.code + "]";
	}
	
	/**
	 * Vrati jazyk dle kodu
	 * @param code kod
	 * @return jazyk
	 */
	public static LanguageType getLanguageType(String code) {
		LanguageType languageType = LanguageType.OTHER;
		for(LanguageType lang : getDefaultList()) {
			if(lang.getCode().equals(code)) {
				languageType = lang;
				break;
			}
		}
		return languageType;
	}
	
	/**
	 * Vrati seznam jazyku
	 * @return seznam jazyku
	 */
	public static ObservableList<LanguageType> getDefaultList() {
		ObservableList<LanguageType> result = FXCollections.observableArrayList(LanguageType.values());
		return result;
	}
	
}
