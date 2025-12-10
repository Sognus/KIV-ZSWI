package zswi.model.item;

import javax.xml.bind.annotation.XmlAttribute;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/**
 * Polozka datoveho typu String
 * 
 * TODO: XML
 * 


 * 
 */
public class ItemString extends Item {

	/** delka retezce */
	private IntegerProperty length;

	/** hodnota polozky */
	private StringProperty value;

	/** Konstruktor provadejici prvotni inicializaci */
	public ItemString() {
		super();
		this.length = new SimpleIntegerProperty(0);
		this.value = new SimpleStringProperty("");
		setType(ItemType.STRING);
	}

	@XmlAttribute(name = "length")
	public Integer getLength() {
		return length.get();
	}

	public void setLength(Integer length) {
		this.length.set(length);
	}

	@XmlAttribute(name = "value")
	public String getValue() {
		return value.get();
	}

	public void setValue(String value) {
		this.value.set(value);
	}

	public StringProperty valueProperty() {
		return this.value;
	}

	public IntegerProperty lengthProperty() {
		return this.length;
	}

}
