package zswi.model.enums;

import javax.xml.bind.annotation.XmlAttribute;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.LongProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/**
 * Polozka ciselniku
 *
 */
public class EnumItem {

	/** id polozky ciselniku */
	private LongProperty id;

	/** nazev polozky ciselniku */
	private StringProperty name;

	/** hodnota polozky ciselniku (0 - 65 535) */
	private IntegerProperty value;

	/** zkratka jazyka ve kterem je napsano pojmenovani */
	private StringProperty language;

	/**
	 * Vytvori instanci polozky ciselniku
	 */
	public EnumItem() {
		this.id = new SimpleLongProperty();
		this.name = new SimpleStringProperty("unnamed enum item");
		this.value = new SimpleIntegerProperty();
		this.language = new SimpleStringProperty("en");
	}

	/**
	 * Konstruktor pracujici se serializovanym objektem
	 * 
	 * @param serialized
	 *            serializovany objekt
	 */
	private EnumItem(String serialized) {
		this(serialized.split(";"));
	}

	/**
	 * Konstruktor pracujici s castmi retezce serializovaneho objektu
	 * 
	 * @param serialized
	 *            serializovany objekt
	 */
	private EnumItem(String[] serialized) {
		// Nedostatek argumentu
		if (serialized.length != 5) {
			throw new IllegalArgumentException("Not enough arguments in input string!");
		}

		// Overeni zpracovatelnosti ID ciselniku
		try {
			Long.valueOf(serialized[1]);
			Integer.valueOf(serialized[3]);
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("Cannot parse numeric values");
		}

		this.id = new SimpleLongProperty(Long.valueOf(serialized[1]));
		this.name = new SimpleStringProperty(serialized[2]);
		this.value = new SimpleIntegerProperty(Integer.valueOf(serialized[3]));
		this.language = new SimpleStringProperty(serialized[4]);
	}

	/**
	 * Property ID polozky ciselniku
	 * 
	 * @return property ID polozky ciselniku
	 */
	public LongProperty idProperty() {
		return this.id;
	}

	/**
	 * Property hodnoty polozky ciselniku
	 * 
	 * @return property hodnoty polozky ciselniku
	 */
	public IntegerProperty valueProperty() {
		return this.value;
	}

	/**
	 * Property teto polozky ciselniku?
	 * 
	 * @return property teto polozky ciselniku?
	 */
	@SuppressWarnings("rawtypes")
	public ObjectProperty enumItemProperty() {
		return new SimpleObjectProperty<EnumItem>(this);
	}

	/**
	 * Nastaveni noveho ID polozky ciselniku
	 * 
	 * @param id
	 *            nove ID polozky ciselniku
	 */
	public void setID(Number id) {
		this.id.set(id.longValue());
	}

	/**
	 * Ziskani aktualniho ID polozky ciselniku
	 * 
	 * @return
	 */
	@XmlAttribute(name = "id")
	public Long getID() {
		return this.id.get();
	}

	/**
	 * Ziskani aktualniho jmena polozky ciselniku
	 * 
	 * @return
	 */
	@XmlAttribute(name = "name")
	public String getName() {
		return this.name.get();
	}

	/**
	 * Nastaveni noveho jmena polozky ciselniku
	 * 
	 * @param newName
	 *            nove jmeno polozky ciselniku
	 */
	public void setName(String newName) {
		this.name.set(newName);
	}

	/**
	 * Property jmena polozky ciselniku
	 * 
	 * @return property jmena polozky ciselniku
	 */
	public StringProperty nameProperty() {
		return this.name;
	}

	/**
	 * Ziskani aktualni hodnoty polozky ciselniku
	 * 
	 * @return hodnota polozky ciselniku
	 */
	@XmlAttribute(name = "value")
	public Integer getValue() {
		return this.value.get();
	}

	/**
	 * Setter pro hodnotu ciselniku
	 * 
	 * @param newValue
	 *            vstupni hodnota
	 * @return pokud je hodnota mimo povoleny interval, vrati false, jinak true
	 */
	public boolean setValue(Integer newValue) {
		if (newValue < 0 || newValue > 65535)
			return false;

		this.value.set(newValue);
		return true;
	}

	/**
	 * Vrati jazyk nazvu projektu
	 * 
	 * @return jazyk nazvu projektu
	 */
	@XmlAttribute(name = "language")
	public String getLanguage() {
		return this.language.get();
	}

	/**
	 * Ziskani property jazyka polozky ciselniku
	 * 
	 * @return
	 */
	public StringProperty languageProperty() {
		return this.language;
	}

	/**
	 * Nastaveni noveho jazyka polozky ciselniku
	 * 
	 * @param newLanguage
	 *            nova hodnota jazyka polozky ciselniku
	 */
	public void setLanguage(String newLanguage) {
		this.language.set(newLanguage);
	}

	/**
	 * Převede objekt na řetězec formátu CSV
	 * 
	 * @return serializovany objekt ve formatu CSV
	 */
	public String serialize() {
		return String.format("EnumItem;%d;%s;%d;%s", this.id.get(), this.name.get(), this.value.get(),
				this.language.get());
	}

	/**
	 * Pokusi se o prevod retezce ve formatu CSV na objekt typu EnumItem.
	 * 
	 * Pokud prevod selze je vracena hodnota null.
	 * 
	 * Pokud je retezec uspesne preveden je vracen objekt EnumItem
	 * 
	 * @param serialized
	 *            retezec k prevedeni na objekt
	 * @return objekt EnumItem nebo null
	 */
	public static EnumItem deserialize(String serialized) {
		try {
			return new EnumItem(serialized);
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	@Override
	public boolean equals(Object o) {
		if (!(o instanceof EnumItem)) {
			return false;
		}

		EnumItem oo = (EnumItem) o;

		if (!oo.getName().equalsIgnoreCase(this.getName())) {
			return false;
		}

		if (oo.getValue() != this.getValue()) {
			return false;
		}

		return true;

	}

	@Override
	public String toString() {
		return name.get();
	}
	
}
