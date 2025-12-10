package zswi.model;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElements;

import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Pohled
 *
 */
public class Window implements Nameable {

	/** vychozi nazev v anglictine */
	public static final String INIT_NAME = "unnamed section";
	
	/** nazvy */
	private ObservableList<Name> names;

	/** panely pohledu */
	private ObservableList<Panel> panels;

	/** podokna pohledu */
	private ObservableList<Window> windows;

	/** Konstruktor provadejici prvotni inicializaci */
	public Window() {
		this.names = FXCollections.observableArrayList();
		this.panels = FXCollections.observableArrayList();
		this.windows = FXCollections.observableArrayList();
	}

	/** pojmenovani pohledu */
	public StringProperty nameProperty(String language) {
		getName(language);
		for (Name n : names) {
			if (n.getLanguage().equals(language)) {
				return n.nameProperty();
			}
		}
		return null;
	}

	/** panely pohledu */
	public ObservableList<Panel> panelsProperty() {
		return panels;
	}

	/** podokna pohledu */
	public ObservableList<Window> windowsProperty() {
		return windows;
	}

	@XmlElements({ @XmlElement(name = "Name", type = Name.class) })
	public ObservableList<Name> getNames() {
		return names;
	}

	/**
	 * Vrati nazev
	 * @param language jazyk
	 * @return nazev
	 */
	public String getName(String language) {
		String name = "";
		for (Name n : names) {
			if(name.isEmpty()) name = n.getName();
			if (n.getLanguage().equals(language)) {
				name = n.getName();
				break;
			}
		}
		return name;
	}

	/**
	 * Nastavi nazev
	 * @param language jazyk
	 * @param name nazev
	 */
	public void setName(String language, String name) {
		for (Name n : names) {
			if (n.getLanguage().equals(language)) {
				n.setName(name);
				return;
			}
		}
		this.names.add(new Name(language, name));
	}

	@XmlElement(name = "Panel", type = Panel.class)
	public ObservableList<Panel> getPanels() {
		return panels;
	}

	public void setPanels(ObservableList<Panel> panels) {
		this.panels = panels;
	}

	@XmlElement(name = "Window", type = Window.class)
	public ObservableList<Window> getWindows() {
		return windows;
	}

	public void setWindows(ObservableList<Window> windows) {
		this.windows = windows;
	}

	@Override
	public String toString() {
		if (!names.isEmpty()) {
			return names.get(0).getName();
		} else {
			return "unnamed window";
		}
	}

}
