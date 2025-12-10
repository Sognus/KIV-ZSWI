package zswi.model;

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlTransient;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Name {
	/** zkratka jazyka ve kterem je napsano pojmenovani */
	private StringProperty language;

	/** pojmenovani tabulky */
	private StringProperty name;
	
	/** nepovoleny preklad */
	private boolean disallowTranslation = false;
	
	public Name() {
		this.language = new SimpleStringProperty("en");
		this.name = new SimpleStringProperty("unnamed");
	}
	
	public Name(String language, String name) {
		this.language = new SimpleStringProperty(language);
		this.name = new SimpleStringProperty(name);
	}
	
	/** zkratka jazyka ve kterem je napsano pojmenovani */
	public StringProperty languageProperty() {
		return language;
	}

	/** pojmenovani */
	public StringProperty nameProperty() {
		return name;
	}
	
	/**
	 * Vrati jazyk nazvu
	 * @return jazyk nazvu
	 */
	@XmlAttribute(name = "language")
	public String getLanguage() {
		return language.get();
	}

	/**
	 * Nastavi jazyk nazvu
	 * @return jazyk nazvu
	 */
	public void setLanguage(String language) {
		this.language.set(language);
	}

	/**
	 * Vrati nazev
	 * @return nazev
	 */
	@XmlAttribute(name = "value")
	public String getName() {
		return name.get();
	}

	/**
	 * Nastavi nazev
	 * @param name nazev
	 */
	public void setName(String name) {
		this.name.set(name);
	}

	/**
	 * Vrati, zdali je zakazany preklad nazvu
	 * @return true, kdyz je zakazany preklad
	 */
	@XmlTransient
	public boolean isDisallowTranslation() {
		return disallowTranslation;
	}

	/**
	 * Nastavit, ze se tento nazev nepreklada
	 * @param disallowTranslation true = neprekladat, false = prekladat
	 */
	public void setDisallowTranslation(boolean disallowTranslation) {
		this.disallowTranslation = disallowTranslation;
	}

}
