package zswi.model.item;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Seznam datovych struktur


 */
public enum ItemType {

	BIT,
	DATE,
	DATETIME,
	DOUBLE,
	ENUM,
	FLOAT,
	INTEGER,
	STRING,
	TIME,
	NONE;
	
	/**
	 * Vrati seznam datovych struktur
	 * @return seznam datovych struktur
	 */
	public static ObservableList<ItemType> getDefaultList() {
		ObservableList<ItemType> result = FXCollections.observableArrayList(ItemType.values());
		return result;
	}
	
}
