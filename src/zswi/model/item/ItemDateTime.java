package zswi.model.item;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlTransient;
import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import zswi.model.LocalDateTimeAdapter;

/**
 * Polozka datoveho typu DateTime
 * 
 * (unix time)
 * 

 *
 */
public class ItemDateTime extends Item {

	/** hodnota data a casu */
	private ObjectProperty<LocalDateTime> dateTime;

	/**
	 * Konstruktor provadejici pocatecni inicializaci
	 * 
	 */
	public ItemDateTime() {
		super();
		this.dateTime = new SimpleObjectProperty<LocalDateTime>(LocalDateTime.now());
		setType(ItemType.DATETIME);
	}

	/**
	 * Konstruktor, kde je mozne nastavit pocatecni DateTime
	 * 
	 * @param dateTime
	 */
	public ItemDateTime(LocalDateTime dateTime) {
		super();
		this.dateTime = new SimpleObjectProperty<LocalDateTime>(dateTime);
	}

	/**
	 * DateTime property
	 * 
	 * @return DateTime property
	 */
	public ObjectProperty<LocalDateTime> dateTimeProperty() {
		return this.dateTime;
	}

	@XmlJavaTypeAdapter(value = LocalDateTimeAdapter.class)
	@XmlAttribute(name = "value")
	public LocalDateTime getDateTime() {
		return this.dateTime.get();
	}

	public void setDateTime(LocalDateTime dateTime) {
		this.dateTime.set(dateTime);
	}

	/**
	 * Vrátí unix timestamp
	 * 
	 * @return
	 */
	@XmlTransient
	public long getUnixTime() {
		LocalDateTime dateTime = this.dateTime.get();
		ZoneId zoneId = ZoneId.systemDefault(); // or: ZoneId.of("Europe/Oslo");
		long epoch = dateTime.atZone(zoneId).toEpochSecond();
		return epoch;
	}

	/**
	 * Nastaví unix timestamp
	 * 
	 * @param epoch
	 */
	public void setUnixTime(long epoch) {
		this.dateTime.set(LocalDateTime.ofEpochSecond(epoch, 0, (ZoneOffset) ZoneOffset.systemDefault()));
	}

}
