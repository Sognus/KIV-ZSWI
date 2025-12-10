package zswi.model.item;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import zswi.model.LocalTimeAdapter;
import zswi.model.TimeFormat;

/**
 * 
 * Polozka datoveho typu TIME
 * 
 * TODO: XML
 * 


 *
 */
public class ItemTime extends Item {

	/** hodnota data */
	private ObjectProperty<LocalTime> time;

	/** format data, ktery bude pouzit */
	private ObjectProperty<TimeFormat> timeFormat;

	/** Konstruktor provadejici prvotni inicializaci */
	public ItemTime() {
		this.time = new SimpleObjectProperty<LocalTime>(LocalTime.now());
		this.timeFormat = new SimpleObjectProperty<TimeFormat>(TimeFormat.CYCLE_24H);
		setType(ItemType.TIME);
	}

	@XmlJavaTypeAdapter(value = LocalTimeAdapter.class)
	@XmlAttribute(name = "value")
	public LocalTime getTime() {
		return this.time.get();
	}

	public void setTime(LocalTime time) {
		this.time.set(time);
	}

	public String getStringFormat() {
		return this.timeFormat.get().getFormat();
	}

	@XmlAttribute(name = "format")
	public TimeFormat getTimeFormat() {
		return this.timeFormat.get();
	}

	/** Na zaklade zvoleneho formatu vraci retezec s casem */
	public String getTimeString() {
		String timeFormat = this.getStringFormat();
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(timeFormat);
		LocalTime time = this.getTime();
		return time.format(formatter);
	}

	public void setTimeFormat(TimeFormat format) {
		this.timeFormat.set(format);
	}

	public ObjectProperty<LocalTime> timeProperty() {
		return this.time;
	}

	public ObjectProperty<TimeFormat> timeFormatProperty() {
		return timeFormat;

	}

}
