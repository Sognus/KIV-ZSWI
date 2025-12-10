package zswi.model;

import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementWrapper;
import javax.xml.bind.annotation.XmlElements;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import zswi.model.enums.Enum;

/**
 * Projekt
 *
 */
@XmlRootElement(name = "Project")
public class Project {

	/** vychozi nazev v anglictine */
	public static final String INIT_NAME = "unnamed project";
	
	/** nazvy */
	private ObservableList<Name> names;

	/** Korenove okno projektu */
	private ObjectProperty<Window> root;

	/** aktualne pouzivane ciselniky (export do XML) */
	private ObservableList<Enum> enums = FXCollections.observableArrayList();

	/** opravneni */
	private IntegerProperty permissions;
	
	/** Konstruktor provadejici prvotni inicializaci */
	public Project() {
		this.names = FXCollections.observableArrayList();
		this.root = new SimpleObjectProperty<Window>(new Window());
		this.permissions = new SimpleIntegerProperty(0);
	}

	/** pojmenovani projektu */
	public StringProperty nameProperty(String language) {
		getName(language);
		for (Name n : names) {
			if (n.getLanguage().equals(language)) {
				return n.nameProperty();
			}
		}
		return null;
	}

	/** opravneni */
	public IntegerProperty permissionsProperty() {
		return permissions;
	}
	
	/** Korenove okno projektu */
	public ObjectProperty<Window> rootProperty() {
		return root;
	}

	@XmlElements({ @XmlElement(name = "Name", type = Name.class) })
	public ObservableList<Name> getNames() {
		return names;
	}

	/**
	 * Vrati seznam jazyku projektu
	 * @return seznam jazyku projektu
	 */
	@XmlTransient
	public List<String> getLanguages() {
		List<String> languages = new ArrayList<>();
		for (Name n : names) {
			languages.add(n.getLanguage());
		}
		return languages;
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
		// Pridani nebo zmena nazvu
		for (Name n : names) {
			n.setDisallowTranslation(true); 	// zakazani prekladu projektu
			n.setName(name);
			if (root.get() != null) {
				for(String lang : getLanguages()) {
					root.get().setName(lang, name);
				}
			}
		}
		// Zakazani prekladu korenoveho okna
		for(int i = 0; i < root.get().getNames().size(); i++) {
			root.get().getNames().get(i).setDisallowTranslation(true);
		}
		// Test na existenci jazyku v projektu
		boolean newLanguage = true;
		for(String lang : getLanguages()) {
			if(lang.equals(language)) newLanguage = false;
		}
		// Pridani jazyka v pripade neexistence
		if(newLanguage) {
			// nazev projektu
			this.names.add(new Name(language, name));
			// nazev korenoveho pohledu shodny s nazvem projektu
			this.root.get().setName(language, name);
		}
	}

	/**
	 * Vrati korenove okno projektu
	 * @return korenove okno projektu
	 */
	@XmlTransient // neuklada se primo do XML, JAXB tento getter ignoruje
	public Window getRoot() {
		return root.get();
	}

	/**
	 * Nastavi korenove okno projektu
	 * @param root korenove okno projektu
	 */
	public void setRoot(Window root) {
		this.root.set(root);
	}

	/**
	 * Vrati podokna korenoveho okna
	 * @return podokna korenoveho okna
	 */
	@XmlElement(name = "Window")
	public ObservableList<Window> getWindowsOfRoot() {
		return root.get().getWindows();
	}

	/**
	 * Nastavi podokna korenoveho okna
	 * 
	 * @return podokna korenoveho okna
	 */
	public void setWindowsOfRoot(ObservableList<Window> windows) {
		root.get().setWindows(windows);
	}

	/**
	 * Vrati panely korenoveho okna
	 * 
	 * @return panely korenoveho okna
	 */
	@XmlElement(name = "Panel")
	public ObservableList<Panel> getPanelsOfRoot() {
		return root.get().getPanels();
	}

	/**
	 * Nastavi panely korenoveho okna
	 * @return panely korenoveho okna
	 */
	public void setPanelsOfRoot(ObservableList<Panel> panels) {
		root.get().setPanels(panels);
	}

	/**
	 * Vrati opravneni
	 * @return opravneni
	 */
	@XmlAttribute(name = "permissions")
	public int getPermissions() {
		return this.permissions.get();
	}

	/**
	 * Nastavi opravneni
	 * @param permissions opravneni
	 */
	public void setPermissions(int permissions) {
		this.permissions.set(permissions);
	}
	
	@Override
	public String toString() {
		if (!names.isEmpty()) {
			return names.get(0).getName();
		} else {
			return "unnamed project";
		}
	}

	@XmlElement(name = "Enum")
	@XmlElementWrapper(name = "Enums") // vsechny polozky jsou obaleny v XML v elementu Enums
	public ObservableList<Enum> getEnums() {
		return this.enums;
	}

}
