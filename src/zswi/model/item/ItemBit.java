package zswi.model.item;

import javax.xml.bind.annotation.XmlAttribute;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

/**
 * Polozka datoveho typu Bit
 * 
 *
 *
 */
public class ItemBit extends Item {

	/** hodnota */
	private BooleanProperty value;

	/** Konstruktor provadejici prvotni inicializaci */
	public ItemBit() {
		super();
		this.value = new SimpleBooleanProperty();
		setType(ItemType.BIT);
	}

	@XmlAttribute(name = "value")
	public Boolean getValue() {
		return value.get();
	}

	public void setValue(Boolean value) {
		this.value.set(value);
	}

	public BooleanProperty valueProperty() {
		return this.value;
	}
}
