package zswi.model.item;

import java.math.BigInteger;

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElements;
import javax.xml.bind.annotation.XmlTransient;
import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import zswi.model.BigIntegerAdapter;
import zswi.model.Name;
import zswi.model.Nameable;

/**
 * Polozka
 *
 */
public class Item implements Nameable {

	/** vychozi nazev v anglictine */
	public static final String INIT_NAME = "new item";
	
	/** typ */
	private ObjectProperty<ItemType> type;

	/** nazvy */
	private ObservableList<Name> names;
	
	/** adresa */
	private ObjectProperty<BigInteger> address;
	
	/** opravneni */
	private IntegerProperty permissions;

	/** Konstruktor provadejici prvotni inicializaci */
	public Item() {
		this.type = new SimpleObjectProperty<ItemType>(ItemType.NONE);
		this.names = FXCollections.observableArrayList();
		this.address = new SimpleObjectProperty<BigInteger>(new BigInteger("0"));
		this.permissions = new SimpleIntegerProperty(0);
	}

	/** typ */
	public ObjectProperty<ItemType> typeProperty() {
		return type;
	}

	/** pojmenovani polozky */
	public StringProperty nameProperty(String language) {
		getName(language);
		for (Name n : names) {
			if (n.getLanguage().equals(language)) {
				return n.nameProperty();
			}
		}
		return null;
	}

	/** adresa */
	public ObjectProperty<BigInteger> addressProperty() {
		return address;
	}
	
	/** opravneni */
	public IntegerProperty permissionsProperty() {
		return permissions;
	}

	@XmlTransient
	public ItemType getType() {
		return type.get();
	}

	public void setType(ItemType type) {
		this.type.set(type);
	}

	@XmlElements({ @XmlElement(name = "Name", type = Name.class) })
	public ObservableList<Name> getNames() {
		return names;
	}

	/**
	 * Vrati nazev
	 * @param language jazyk
	 * @return nazev
	 */
	public String getName(String language) {
		String name = "";
		for (Name n : names) {
			if(name.isEmpty()) name = n.getName();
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

	@XmlJavaTypeAdapter(value = BigIntegerAdapter.class)
	@XmlAttribute(name = "address")
	public BigInteger getAddress() {
		return address.get();
	}

	public void setAddress(BigInteger address) {
		this.address.set(address);
	}

	/**
	 * Vrati opravneni
	 * @return opravneni
	 */
	@XmlAttribute(name = "permissions")
	public int getPermissions() {
		return this.permissions.get();
	}

	/**
	 * Nastavi opravneni
	 * @param permissions opravneni
	 */
	public void setPermissions(int permissions) {
		this.permissions.set(permissions);
	}
	
	@Override
	public String toString() {
		if (!names.isEmpty()) {
			return names.get(0).getName();
		} else {
			return "unnamed item";
		}
	}

}
