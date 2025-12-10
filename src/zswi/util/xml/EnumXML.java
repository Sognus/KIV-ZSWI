package zswi.util.xml;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import zswi.AppData;
import zswi.model.Panel;
import zswi.model.Project;
import zswi.model.Table;
import zswi.model.Window;
import zswi.model.enums.Enum;
import zswi.model.item.Item;
import zswi.model.item.ItemEnum;

/**
 * Třída, jež řeší správu číselníku v XML a opravuje nedostačující součásti JABX
 *
 *
 */
public class EnumXML {

	/**
	 * Projde všechny položky projektu, najde všechny číselníky. Pokud číselníky
	 * ještě nejsou načtené, načte je a označí je k exportu do XML. Pokud číselníky
	 * již načtené jsou, budou pouze označeny jako XML
	 * 
	 * @param project
	 *            nově načtený projekt
	 */
	public static void locateEnums(Project project) {
		// Ulozime si co uz mame nactene - pokud mame
		storeLoadedEnums();

		// Nemůžeme provádět nic protože reasons - well uložiště neexistuje
		if (AppData.enums == null) {
			return;
		}

		// Nemůžeme pracovat s ničím
		if (project == null) {
			return;
		}

		// Nalezneme všechny položky typu Item a jejich potomky
		ObservableList<Object> items = FXCollections.observableArrayList();
		findItems(project.getRoot(), items);

		// Pro všechny nalezené potomky ...
		for (Object item : items) {
			// .. filtrujeme pouze potomky typu ItemEnum

			if (item instanceof ItemEnum) {
				// Získáme použitý číselník
				ItemEnum itemEnum = (ItemEnum) item;
				Enum used = itemEnum.getEnum();

				// Zkontrolujeme, zda je číselník uložen AppData.enums
				if (AppData.enums.contains(used)) {
					// Je-li smažeme
					AppData.enums.remove(used);
				}

				// Vložíme číselník do kolekce pro export do XML
				AppData.enums.add(used);
				project.getEnums().add(used);

			}
		}

	}

	/**
	 * Rekurzivní metoda, která od aktuálního okna prohledá všechna podokna a panely
	 * na výskyt položky Item a jejích potomků. Nalezené položky uloží do storage
	 * 
	 * @param window
	 *            prohledávané okno
	 * @param storage
	 *            uložiště nalezených položek
	 */
	private static void findItems(Window window, ObservableList<Object> storage) {
		if (window == null) {
			return;
		}

		// Prohledání všech panelů aktuálního okna
		for (Panel pan : window.getPanels()) {
			findItems(pan, storage);
		}

		// Prohledání všech podoken pod tímto oknem
		for (Window win : window.getWindows()) {
			findItems(win, storage);
		}

		return;

	}

	/**
	 * Metoda, která vyhledá všechny tabulky v panelu a pro všechny nalezené metody
	 * spustí vyhledávání položek typu Itema jejích potomků
	 * 
	 * @param panel
	 *            prohledávaný panel
	 * @param storage
	 *            uložiště nalezených položek
	 */
	private static void findItems(Panel panel, ObservableList<Object> storage) {
		if (panel == null) {
			return;
		}

		for (Table tab : panel.getTables()) {
			findItems(tab, storage);
		}

	}

	/**
	 * Metoda, která vyhledá v tabulce všechny položky typu Item a jejích potomků a
	 * uloží je do storage
	 * 
	 * @param tab
	 *            prohledávaná tabulka
	 * @param storage
	 *            uložište
	 */
	private static void findItems(Table tab, ObservableList<Object> storage) {
		if (tab == null) {
			return;
		}

		for (Object item : tab.getItems()) {
			if (item instanceof Item) {
				storage.add(item);
			}
		}

	}

	/**
	 * Pokud položka ještě neexistuje v {@code AppData.enums} a existuje v
	 * {@code AppData.getProject().getEnums()}, je položka z druhého zmíněného
	 * přemístěna do prvního zmíněného
	 */
	private static void storeLoadedEnums() {

		// Nemám kam ukládat - přeskakuji
		if (AppData.enums == null) {
			return;
		}

		// Ještě nebyl načtený projekt - přeskakuji
		if (AppData.getProject() == null) {
			return;
		}

		// Neexistuje uložiště - přeskakuji
		if (AppData.getProject().getEnums() == null) {
			return;
		}

		// Nemám co ukládat - přeskakuji
		if (AppData.getProject().getEnums().size() < 1) {
			return;
		}

		for (Enum enm : AppData.getProject().getEnums()) {

			if (!AppData.enums.contains(enm)) {

				AppData.enums.add(enm);
			}
		}

	}

}
