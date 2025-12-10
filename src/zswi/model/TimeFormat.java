package zswi.model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Vyctovy typ moznych implementovanych formatu casu
 *
 */
public enum TimeFormat {
	NUMERIC("HHmmss"), 
	CYCLE_12H("hh:mm:ss a"), 
	CYCLE_24H("HH:mm:ss");
	
	private String format;

	TimeFormat(String format) {
		this.format = format;
	}

	public String getFormat() {
		return this.format;
	}

	/**
	 * Vrati seznam moznych formatu casu
	 * @return seznam moznych formatu casu
	 */
	public static ObservableList<TimeFormat> getDefaultList() {
		ObservableList<TimeFormat> result = FXCollections.observableArrayList(TimeFormat.values());
		return result;
	}
	
}
