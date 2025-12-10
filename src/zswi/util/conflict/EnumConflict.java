package zswi.util.conflict;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map.Entry;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import zswi.AppData;
import zswi.model.enums.Enum;
import zswi.model.enums.EnumItem;

public class EnumConflict {

	/**
	 * Projde všechny číselníky a na základě nich vytvoří mapu konfliktů. Mapa
	 * konfliktů je typu HashMap, pokud pro jeden klíč Map dostaneme více hodnot,
	 * jedná se o konflikt.
	 * 
	 * @param data
	 *            číselníky načtené v aplikaci
	 * @return data v konflikt formátu
	 */
	private static HashMap<Long, ArrayList<Enum>> getConflictMap(ObservableList<Enum> data) {
		HashMap<Long, ArrayList<Enum>> conflicts = new HashMap<Long, ArrayList<Enum>>();

		for (Enum enm : data) {
			Long id = enm.getID();

			if (conflicts.containsKey(id)) {
				conflicts.get(id).add(enm);
			} else {
				ArrayList<Enum> enms = new ArrayList<Enum>();
				conflicts.put(id, enms);
			}
		}

		return conflicts;
	}

	/**
	 * Na základě aktuálně načtených číselníků ověří, zda dané číselníky nemají
	 * konflikt číslování.
	 * 
	 * true - konflikt někde
	 * 
	 * false - bez konfliktu
	 * 
	 * @param data
	 *            aktuálně načtené číselníky v aplikaci
	 * @return byly nalezeny konflikty?
	 */
	public static boolean hasConflicts(ObservableList<Enum> data) {
		HashMap<Long, ArrayList<Enum>> conflicts = getConflictMap(data);

		return hasConflict(conflicts);
	}

	/**
	 * Na základě aktuálně načtených číselníků ověří, zda dané číselníky nemají
	 * konflikt číslování.
	 * 
	 * true - konflikt někde
	 * 
	 * false - bez konfliktu
	 * 
	 * @param data
	 *            aktuálně načtené číselníky v aplikaci
	 * @return byly nalezeny konflikty?
	 */
	private static boolean hasConflict(HashMap<Long, ArrayList<Enum>> conflicts) {

		for (Entry<Long, ArrayList<Enum>> entry : conflicts.entrySet()) {
			if (entry.getValue().size() > 1) {
				return true;
			}
		}

		return false;
	}

	/**
	 * Na základě aktuálně načtených číselníků se pokusí o automatické přečíslování
	 * číselníků.
	 * 
	 * Přečíslování probíhá tak, že se nejprve zjistí nejvyšší hodnota ID, následně
	 * se projdou všechny konfliktní číselníky a postupně se jejich ID změní na
	 * nejbližší volné číslo
	 * 
	 * @param data
	 * @return false pokud pri operaci nastala chyba
	 */
	public static boolean solveConflicts() {
		// Záloha v případě chyby
		ObservableList<Enum> newData = FXCollections.observableArrayList();

		ObservableList<Enum> data = AppData.enums;
		HashMap<Long, ArrayList<Enum>> conflicts = getConflictMap(data);

		if (!hasConflict(conflicts)) {
			// Neexistují konflikty k vyřešení, operace úspěšná
			return true;
		}

		Long nextID = getFreeID(conflicts);

		if (nextID == null || nextID == Long.MIN_VALUE) {
			// ID nemohlo být vypočítáno
			return false;
		}

		for (Entry<Long, ArrayList<Enum>> entry : conflicts.entrySet()) {
			// ID 1 až SIZE jsou položky nutné k přečíslování
			int conflictSize = entry.getValue().size();

			// Ověří, zda k ID existují položky
			if (conflictSize < 2) {
				// Není co přečíslovat

				// Přidám nepřečíslovaný číselník do hotových položek
				newData.add(entry.getValue().get(0));
				continue;
			}
			;

			// Přečíslujeme část pouze v případě, že je co přečíslovat (2 a více prvků)
			if (conflictSize >= 2) {
				for (int i = 0; i < conflictSize; i++) {
					entry.getValue().get(i).setID(nextID);

					// Nelze vytvořit další ID, zastavuji
					if (!canIncrement(nextID)) {
						return false;
					}

					// Přidám číselník do hotových položek
					newData.add(entry.getValue().get(i));

					// Inkrementuji ID
					nextID = nextID + 1;

				}
			}

		}

		applyChanges(AppData.enums, newData);
		applyChanges(AppData.getProject().getEnums(), newData);

		// Vsechny ciselniky seradi
		sortEnum();

		return true;
	}

	/**
	 * Po změně identifikátorů aplikuje změny v cílových datech
	 * 
	 * @param data
	 *            data, kde budou změněny identifikátory
	 * @param newData
	 *            změny, které se mají provést
	 */
	private static void applyChanges(ObservableList<Enum> data, ObservableList<Enum> newData) {
		for (Enum enm : data) {
			for (Enum change : newData) {
				if (enm.getUUID().equals(change.getUUID())) {
					enm.setID(change.getID());
				}
			}
		}
	}

	/**
	 * Zjistí nejvyšší ID číselníku a vrátí číslo o jedno větší.
	 * 
	 * Vrátí null v případě přetečení
	 * 
	 * @param conflicts
	 *            data v konfliktním formátu
	 * @return nalezené ID
	 */
	private static Long getFreeID(HashMap<Long, ArrayList<Enum>> conflicts) {
		Long id = Long.MIN_VALUE;

		// Nalezneme nejvyšší ID
		for (Long scan : conflicts.keySet()) {
			if (scan > id) {
				id = scan;
			}
		}

		// Přetečeme
		if (!canIncrement(id)) {
			return null;
		}

		// Inkrementuje pro volné ID
		id = id + 1;

		// Vraceni ID
		return id;
	}

	/**
	 * Zjistí nejvyšší ID položky číselníku a vrátí číslo o jedna větší
	 * 
	 * Vrátí null v případě nevalidního vstupu
	 * 
	 * Vrátí null v případě přetečení
	 * 
	 * @param enm
	 *            číselník ve kterém se vyhledává
	 * @return
	 */
	public static Long getFreeItemID(Enum enm) {
		// Test na neexistující číselník
		if (enm == null) {
			return null;
		}

		Long id = Long.MIN_VALUE;

		// Nalezneme nejvyssi ID z Itemu
		for (EnumItem item : enm.getItems()) {
			if (item.getID() > id) {
				id = item.getID();
			}
		}

		if (!canIncrement(id)) {
			return null;
		}

		id = id + 1;

		return id;
	}

	public static Long getFreeID() {
		ObservableList<Enum> data = AppData.enums;
		HashMap<Long, ArrayList<Enum>> conflicts = getConflictMap(data);

		return getFreeID(conflicts);

	}

	public static Enum getEnumByID(Long id) {
		Enum enn = null;
		for (Enum enm : AppData.enums) {
			if (enm.getID() == id) {
				enn = enm;
				return enn;
			}
		}

		// Enum nebyl nalezen
		Enum zero = createEnumZero();
		AppData.enums.add(zero);
		return zero;

	}

	public static Enum createEnumZero() {
		Enum enm = new Enum();
		enm.setID(new Long(0));
		enm.setName("oprávnění");

		EnumItem perm0 = new EnumItem();
		perm0.setID(0);
		perm0.setName("Testování");
		perm0.setValue(0);

		EnumItem perm1 = new EnumItem();
		perm1.setID(1);
		perm1.setName("Výroba");
		perm1.setValue(1);

		EnumItem perm2 = new EnumItem();
		perm2.setID(2);
		perm2.setName("Kalibrace");
		perm2.setValue(2);

		EnumItem perm3 = new EnumItem();
		perm3.setID(3);
		perm3.setName("Servis");
		perm3.setValue(3);

		EnumItem perm4 = new EnumItem();
		perm4.setID(4);
		perm4.setName("Uživatel");
		perm4.setValue(4);

		enm.getItems().addAll(perm0, perm1, perm2, perm3, perm4);
		return enm;

	}

	/**
	 * Zjistí, zda je možné inkrementovat číslo typou Long
	 * 
	 * @param value
	 *            číslo k inkrementaci
	 * @return lze nebo nelze?
	 */
	private static boolean canIncrement(Long value) {
		if (value == Long.MAX_VALUE) {
			return false;
		}

		return true;
	}

	/**
	 * Seradi vsechny ciselnikove kolekce dle ID
	 * 
	 * @return uspesnost operace
	 */
	public static boolean sortEnum() {
		Comparator<Enum> comparator = new Comparator<Enum>() {
			@Override
			public int compare(Enum a, Enum b) {
				return a.getID() < b.getID() ? -1 : a.getID() == b.getID() ? 0 : 1;
			}
		};

		if (AppData.enums != null) {
			FXCollections.sort(AppData.enums, comparator);
		}

		if (AppData.getProject() != null && AppData.getProject().getEnums() != null) {
			FXCollections.sort(AppData.getProject().getEnums(), comparator);
		}

		return true;
	}

}
