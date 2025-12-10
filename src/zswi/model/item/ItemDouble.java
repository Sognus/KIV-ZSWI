package zswi.model.item;

import javax.xml.bind.annotation.XmlAttribute;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;

/**
 * Polozka datoveho typu Double
 * 
 * 


 * 
 */
public class ItemDouble extends Item {

	/** double hodnota cisla s desetinou carkou */
	private DoubleProperty value;

	/** Konstruktor provadejici prvotni inicializaci */
	public ItemDouble() {
		super();
		this.value = new SimpleDoubleProperty(0.0);
		setType(ItemType.DOUBLE);
	}

	@XmlAttribute(name = "value")
	public Double getValue() {
		return value.get();
	}

	public void setValue(Double value) {
		this.value.set(value);
	}

	public DoubleProperty valueProperty() {
		return this.value;
	}

}
