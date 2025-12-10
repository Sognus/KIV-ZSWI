package zswi.util;

import zswi.model.Name;
import zswi.model.Nameable;
import zswi.model.Panel;
import zswi.model.Project;
import zswi.model.Table;
import zswi.model.Window;
import zswi.model.item.Item;

/**
 * Preklad projektu
 */
public class ProjectTranslator {
	
	/** Predchozi jazyk projektu */
	public String previousLanguage = "en";
	
	/**
	 * Vrati predchozi jazyk
	 * @param item polozka
	 * @return predchozi jazyk
	 */
	public Name getPreviousName(Nameable item) {
		Name name = null;
		if(!item.getNames().isEmpty()) {
			for(int i = 0; i < item.getNames().size(); i++) {
				if(item.getNames().get(i).getLanguage().equals(previousLanguage)) {
					name = item.getNames().get(i);
					break;
				}
			}
		}
		return name;
	}
	
	/**
	 * Prelozi nazev
	 * @param language jazyk
	 * @return prelozeny nazev
	 */
	public String translateName(Nameable item, String language) {
		String translatedName = "";
		if(!item.getNames().isEmpty()) {
			Name previous = getPreviousName(item);
			if(item.getNames().get(0).isDisallowTranslation()) {	// kdyz je zakazany preklad nazvu
				translatedName = item.getNames().get(0).getName();
			} else {	// kdyz je povoleny preklad nazvu
				if(previous != null) {
					translatedName = GTranslator.translate(previous.getLanguage(), language, previous.getName());
				} else {
					translatedName = GTranslator.translate(item.getNames().get(0).getLanguage(), language, item.getNames().get(0).getName());
			
				}
			}
			item.setName(language, translatedName);
		}
		return translatedName;
	}
	
	/**
	 * Preklad projektu
	 * @param project projekt
	 */
	public void translateProject(Project project, String language) {
		if(project != null && !language.isEmpty()) {
			translateWindows(project.getRoot(), language);
		}
	}
	
	/**
	 * Preklad oken
	 * @param window okno
	 */
	private void translateWindows(Window window, String language) {
		translateName(window, language);
		for(Panel p : window.getPanels()) {
			translatePanels(p, language);
		}
		for(Window w : window.getWindows()) {
			translateWindows(w, language);
		}
	}
	
	/**
	 * Preklad panelu
	 * @param panel panel
	 */
	private void translatePanels(Panel panel, String language) {
		for(Table t : panel.getTables()) {
			translateName(t, language);
			for(Item i: t.getItems()) {
				translateName(i, language);
			}
		}
	}
	
}
