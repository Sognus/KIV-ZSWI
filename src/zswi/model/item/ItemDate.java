package zswi.model.item;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import zswi.model.DateFormat;
import zswi.model.LocalDateAdapter;

/**
 * Polozka datoveho typu Date
 * 
 * 


 *
 */
public class ItemDate extends Item {

	/** hodnota data */
	private ObjectProperty<LocalDate> date;

	/** format data, ktery bude pouzit */
	private ObjectProperty<DateFormat> dateFormat;

	/** Konstruktor provadejici prvotni inicializaci */
	public ItemDate() {
		super();
		this.date = new SimpleObjectProperty<LocalDate>(LocalDate.now());
		this.dateFormat = new SimpleObjectProperty<DateFormat>(DateFormat.DOTTED);
		setType(ItemType.DATE);
	}

	@XmlJavaTypeAdapter(value = LocalDateAdapter.class)
	@XmlAttribute(name = "value")
	public LocalDate getDate() {
		return this.date.get();
	}

	public void setDate(LocalDate date) {
		this.date.set(date);
	}

	public String getStringFormat() {
		return this.dateFormat.get().getFormat();
	}

	@XmlAttribute(name = "format")
	public DateFormat getDateFormat() {
		return this.dateFormat.get();
	}

	/** Na zaklade zvoleneho formatu vraci retezec s datem */
	public String getDateString() {
		String dateFormat = this.getStringFormat();
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(dateFormat);
		LocalDate date = this.getDate();
		return date.format(formatter);
	}

	public void setDateFormat(DateFormat format) {
		this.dateFormat.set(format);
	}

	public ObjectProperty<LocalDate> dateProperty() {
		return this.date;
	}

	public ObjectProperty<DateFormat> dateFormatProperty() {
		return dateFormat;

	}

}
