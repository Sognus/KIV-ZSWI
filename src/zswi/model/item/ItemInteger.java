package zswi.model.item;

import javax.xml.bind.annotation.XmlAttribute;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import zswi.model.IntegerFormat;

/**
 * Polozka datoveho typu Integer
 * 
 * 


 */
public class ItemInteger extends Item {

	/** format cisla */
	private ObjectProperty<IntegerFormat> format;

	/** delka cisla */
	private IntegerProperty length;

	/** hodnota */
	private IntegerProperty value;

	/** Konstruktor provadejici prvotni inicializaci */
	public ItemInteger() {
		super();
		this.format = new SimpleObjectProperty<IntegerFormat>(IntegerFormat.SIGNED);
		this.length = new SimpleIntegerProperty(8);
		this.value = new SimpleIntegerProperty(0);
		setType(ItemType.INTEGER);
	}

	/** format cisla */
	public ObjectProperty<IntegerFormat> formatProperty() {
		return format;
	}

	/** delka cisla */
	public IntegerProperty lengthProperty() {
		return length;
	}

	/** hodnota */
	public IntegerProperty valueProperty() {
		return value;
	}

	@XmlAttribute(name = "format")
	public IntegerFormat getFormat() {
		return format.get();
	}

	public void setFormat(IntegerFormat format) {
		this.format.set(format);
	}

	@XmlAttribute(name = "length")
	public Integer getLength() {
		return length.get();
	}

	public void setLength(Integer length) {
		this.length.set(length);
	}

	@XmlAttribute(name = "value")
	public Integer getValue() {
		return value.get();
	}

	public void setValue(Integer value) {
		this.value.set(value);
	}

}
