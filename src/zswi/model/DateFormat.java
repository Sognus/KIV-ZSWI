package zswi.model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Vyctovy typ moznych implementovanych formatu data
 *
 */
public enum DateFormat {
	NUMERIC("ddMMyyyy"), 
	DASHED("dd-MM-yyyy"), 
	DOTTED("dd.MM.yyyy"), 
	ENGLISH_DASHED("MM-dd-yyyy");

	private String format;

	DateFormat(String format) {
		this.format = format;
	}

	public String getFormat() {
		return this.format;
	}

	/**
	 * Vrati seznam moznych formatu data
	 * @return seznam moznych formatu data
	 */
	public static ObservableList<DateFormat> getDefaultList() {
		ObservableList<DateFormat> result = FXCollections.observableArrayList(DateFormat.values());
		return result;
	}
	
}
