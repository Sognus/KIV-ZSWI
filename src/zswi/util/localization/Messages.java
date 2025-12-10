package zswi.util.localization;

import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Prelozene texty
 */

public class Messages {
	
	/** jazyk - vychozi jazyk prostredi */
	private static Language language = Language.cs_CZ;
	
	/** zpravy */
	private static Messages messages = new Messages(new Locale(language.getLanguage(), language.getCountry()));
	
	/** umisten */
	private String TEXT_FILE = "lang/texts";
	
	private ResourceBundle resourceBundle;
	
	/**
	 * Konstruktor
	 * @param locale lokalizuce
	 */
	private Messages(Locale locale) {
		resourceBundle = ResourceBundle.getBundle(TEXT_FILE, locale);
	}
	
	/**
	 * Vrati textovy retezec dle klice
	 * @param key klic
	 * @return textovy retezec
	 */
	public static String getText(String key) {
		return messages.getString(key);
	}
	
	/**
	 * Nastaveni jazyka
	 * @param lang jazyk
	 */
	public static void setLanguage(Language lang) {
		if(lang != null) {
			language = lang;
			Locale.setDefault(new Locale(language.getLanguage(), language.getCountry()));
			messages = new Messages(Locale.getDefault());
		}
	}
	
	/**
	 * Vrati nastaveny jazyk
	 * @return nastaveny jazyk
	 */
	public static Language getLanguage() {
		return language;
	}
	
	private String getString(String key) {
		try{
			return resourceBundle.getString(key);
		} catch(Exception e) {
			return "!" + key + "!";
		}
	}
}
