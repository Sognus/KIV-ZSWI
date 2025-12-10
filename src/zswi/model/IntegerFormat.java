package zswi.model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/** Vyctovy typ moznych formatu cisla, (tzn. se znamenkem, bez znamenka) */
public enum IntegerFormat {
	
	SIGNED, 
	UNSIGNED;
	
	/**
	 * Vrati seznam moznych formatu cisla
	 * @return seznam moznych formatu cisla
	 */
	public static ObservableList<IntegerFormat> getDefaultList() {
		ObservableList<IntegerFormat> result = FXCollections.observableArrayList(IntegerFormat.values());
		return result;
	}
}