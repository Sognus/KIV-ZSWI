package zswi.model;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementWrapper;
import javax.xml.bind.annotation.XmlElements;

import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import zswi.model.item.Item;
import zswi.model.item.ItemBit;
import zswi.model.item.ItemDate;
import zswi.model.item.ItemDateTime;
import zswi.model.item.ItemDouble;
import zswi.model.item.ItemEnum;
import zswi.model.item.ItemFloat;
import zswi.model.item.ItemInteger;
import zswi.model.item.ItemString;
import zswi.model.item.ItemTime;

/**
 * Tabulka
 *
 */
public class Table implements Nameable {

	/** vychozi nazev v anglictine */
	public static final String INIT_NAME = "unnamed table";

	/** nazvy */
	private ObservableList<Name> names;

	/** polozky tabulky */
	private ObservableList<Item> items;

	/** Konstruktor provadejici prvotni inicializaci */
	public Table() {
		this.names = FXCollections.observableArrayList();
		this.items = FXCollections.observableArrayList();
	}

	/** pojmenovani tabulky */
	public StringProperty nameProperty(String language) {
		getName(language);
		for (Name n : names) {
			if (n.getLanguage().equals(language)) {
				return n.nameProperty();
			}
		}
		return null;
	}

	/** polozky tabulky */
	public ObservableList<Item> itemsPropety() {
		return items;
	}

	@XmlElements({ @XmlElement(name = "Name", type = Name.class) })
	public ObservableList<Name> getNames() {
		return names;
	}

	/**
	 * Vrati nazev
	 * 
	 * @param language
	 *            jazyk
	 * @return nazev
	 */
	public String getName(String language) {
		String name = "";
		for (Name n : names) {
			if (name.isEmpty())
				name = n.getName();
			if (n.getLanguage().equals(language)) {
				name = n.getName();
				break;
			}
		}
		return name;
	}

	/**
	 * Nastavi nazev
	 * 
	 * @param language
	 *            jazyk
	 * @param name
	 *            nazev
	 */
	public void setName(String language, String name) {
		for (Name n : names) {
			if (n.getLanguage().equals(language)) {
				n.setName(name);
				return;
			}
		}
		this.names.add(new Name(language, name));
	}

	/**
	 * Vrati polozky tabulky
	 * 
	 * @return polozky tabulky
	 */
	@XmlElements({ @XmlElement(name = "Date", type = ItemDate.class),
			@XmlElement(name = "Double", type = ItemDouble.class), @XmlElement(name = "Float", type = ItemFloat.class),
			@XmlElement(name = "Integer", type = ItemInteger.class),
			@XmlElement(name = "String", type = ItemString.class), @XmlElement(name = "Time", type = ItemTime.class),
			@XmlElement(name = "Bit", type = ItemBit.class), @XmlElement(name = "Enum", type = ItemEnum.class),
			@XmlElement(name = "DateTime", type = ItemDateTime.class) })
	@XmlElementWrapper(name = "Items") // vsechny polozky jsou obaleny v XML v elementu Items
	public ObservableList<Item> getItems() {
		return items;
	}

	/**
	 * Nastavi polozky tabulky
	 * 
	 * @param items
	 *            polozky tabulky
	 */
	public void setItems(ObservableList<Item> items) {
		this.items = items;
	}

	@Override
	public String toString() {
		if (!names.isEmpty()) {
			return names.get(0).getName();
		} else {
			return "unnamed table";
		}
	}

}
