package zswi.model.item;

import javax.xml.bind.annotation.XmlAttribute;

import javafx.beans.property.FloatProperty;
import javafx.beans.property.SimpleFloatProperty;

/**
 * Polozka datoveho typu Float
 * 
 * TODO: XML
 * 


 * 
 */
public class ItemFloat extends Item {

	/** float hodnota cisla s desetinou carkou */
	private FloatProperty value;

	public ItemFloat() {
		super();
		this.value = new SimpleFloatProperty(0.0f);
		setType(ItemType.FLOAT);
	}

	@XmlAttribute(name = "value")
	public Float getValue() {
		return value.get();
	}

	public void setValue(Float value) {
		this.value.set(value);
	}

	public FloatProperty valueProperty() {
		return this.value;
	}

}
