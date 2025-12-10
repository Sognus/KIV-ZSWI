package zswi.model;

import javax.xml.bind.annotation.XmlElement;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Panel
 */
public class Panel {

	/** tabulky panelu */
	private ObservableList<Table> tables;
	
	/** Konstruktor provadejici prvotni inicializaci */
	public Panel() {
		this.tables = FXCollections.observableArrayList();
	}

	/**
	 * Vrati seznam tabulek panelu
	 * @return seznam tabulek panelu
	 */
	@XmlElement(name="Table", type=Table.class)
	public ObservableList<Table> getTables() {
		return tables;
	}

	/**
	 * Nastavi seznam tabulek panelu
	 * @param tables seznam tabulek panelu
	 */
	public void setTables(ObservableList<Table> tables) {
		this.tables = tables;
	}
	
}
