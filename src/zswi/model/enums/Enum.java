package zswi.model.enums;

import java.util.UUID;

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElements;

import javafx.beans.property.LongProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Ciselnik
 *
 */
public class Enum {

	/** nazev ciselniku */
	private StringProperty name;

	/** id ciselniku */
	private LongProperty id;

	/** seznam polozek ciselniku */
	private ObservableList<EnumItem> items;

	/** zkratka jazyka ve kterem je napsano pojmenovani */
	private StringProperty language;

	/** Unikátní ID **/
	private ObjectProperty<UUID> uuid;

	/** Vytvoreni instance ciselniku */
	public Enum() {
		this.name = new SimpleStringProperty("unnamed enum");
		this.id = new SimpleLongProperty();
		this.items = FXCollections.observableArrayList();
		this.language = new SimpleStringProperty("en");
		this.uuid = new SimpleObjectProperty<UUID>(UUID.randomUUID());

	}

	/**
	 * Konstruktor pro vytvoreni objektu ze serializovanych dat
	 * 
	 * @param serialized
	 *            objekt serializovany na retezec
	 */
	private Enum(String serialized) {
		this(serialized.split(";"));
	}

	/**
	 * Konstruktor zpracovavajici jednotlive casti serializovaneho retezce
	 * 
	 * @param serialized
	 *            serializovany objekt v csv formatu
	 * @throws IllegalArgumentException
	 *             vyjimka vyhozena v pripade chyby
	 */
	private Enum(String[] serialized) throws IllegalArgumentException {
		// Nedostatek argumentu
		if (serialized.length != 4) {
			throw new IllegalArgumentException("Not enough arguments in input string!");
		}

		// Overeni zpracovatelnosti ID ciselniku
		try {
			Long.valueOf(serialized[2]);
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("Cannot parse enum ID");
		}

		this.name = new SimpleStringProperty(serialized[1]);
		this.id = new SimpleLongProperty(Long.valueOf(serialized[2]));
		this.items = FXCollections.observableArrayList();
		this.language = new SimpleStringProperty(serialized[3]);
		this.uuid = new SimpleObjectProperty<UUID>(UUID.randomUUID());
	}

	/**
	 * Property pro jmeno ciselniku
	 * 
	 * @return property pro jmeno ciselniku
	 */
	public StringProperty nameProperty() {
		return this.name;
	}

	/**
	 * Nastavi jmeno ciselniku
	 * 
	 * @param newName
	 *            nove jmeno ciselniku
	 */
	public void setName(String newName) {
		this.name.set(newName);
	}

	/**
	 * Ziska jmeno ciselniku
	 * 
	 * @return jmeno ciselniku
	 */
	@XmlAttribute(name = "name")
	public String getName() {
		return this.name.get();
	}

	/**
	 * Property pro ID ciselniku
	 * 
	 * @return property pro ID ciselniku
	 */
	public LongProperty idProperty() {
		return this.id;
	}

	/**
	 * Ziskani ID ciselniku
	 * 
	 * @return
	 */
	@XmlAttribute(name = "id")
	public Long getID() {
		return this.id.get();
	}

	/**
	 * Nastaveni noveho ID ciselniku
	 * 
	 * @param newID
	 *            nove ID ciselniku
	 */
	public void setID(Long newID) {
		this.id.set(newID);
	}

	/**
	 * Polozky ciselniku
	 * 
	 * @return list polozek ciselniku
	 */
	@XmlElements({ @XmlElement(name = "EnumItem", type = EnumItem.class) })
	public ObservableList<EnumItem> getItems() {
		return this.items;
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
	 * Property jazyku ciselniku
	 * 
	 * @return property jazyku ciselniku
	 */
	public StringProperty languageProperty() {
		return this.language;
	}

	/**
	 * Nastavi novy jazyk ciselniku
	 * 
	 * @param newLanguage
	 *            jazyk ciselniku
	 */
	public void setLanguage(String newLanguage) {
		this.language.set(newLanguage);
	}

	/**
	 * Prevede objekt na retezec
	 */
	@Override
	public String toString() {
		return getID() + ": " + getName();
	}

	/**
	 * Převede objekt na řetězec formátu CSV převádí základ objektu, nikoliv jeho
	 * položky
	 * 
	 * @return serializovany objekt ve formatu CSV
	 */
	public String serialize() {
		return String.format("Enum;%s;%d;%s", this.name.get(), this.id.get(), this.language.get());

	}

	/**
	 * Pokusi se o prevod retezce ve formatu CSV na objekt typu Enum.
	 * 
	 * Pokud prevod selze je vracena hodnota null.
	 * 
	 * Pokud je retezec uspesne preveden je vracen objekt Enum bez polozek
	 * 
	 * @param serialized
	 *            retezec k prevedeni na objekt
	 * @return objekt Enum nebo null
	 */
	public static Enum deserialize(String serialized) {
		try {
			return new Enum(serialized);
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	/**
	 * Vrátí unikátní ID objektu. ID slouží pro porovnávání při přečíslování
	 * číselníků
	 * 
	 * @return unikátní ID
	 */
	public UUID getUUID() {
		return this.uuid.get();
	}

	@Override
	public boolean equals(Object o) {

		// Objekt není typu Enum
		if (!(o instanceof Enum)) {
			return false;
		}

		Enum oo = (Enum) o;

		// ID nevyhovuje
		if (!this.getID().equals(oo.getID())) {
			return false;
		}

		// Jazyk nevyhovuje
		if (!this.getLanguage().equalsIgnoreCase(oo.getLanguage())) {
			return false;
		}

		// Nazev nevyhovuje
		if (!this.getName().equalsIgnoreCase(oo.getName())) {
			return false;
		}

		// Polozky nevyhovuji
		if (!this.getItems().equals(oo.getItems())) {
			return false;
		}

		// Objekt splnil všechny podmínky
		return true;

	}

}
