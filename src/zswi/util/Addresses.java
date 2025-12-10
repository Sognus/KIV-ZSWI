package zswi.util;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import zswi.model.Panel;
import zswi.model.Project;
import zswi.model.Table;
import zswi.model.Window;
import zswi.model.item.Item;

/**
 * Adresy
 */
public class Addresses {

	/** Maximalni hodnota adresy */
	public static final BigInteger MAX = BigInteger.valueOf(65535);
	
	/** Umisteni polozek v pameti */
	private HashMap<BigInteger, Item> memory = new HashMap<BigInteger, Item>();
	
	/** Konflikty */
	private List<Item> conflicts = new ArrayList<Item>();
	
	/**
	 * Vymazani pameti
	 */
	public void clear() {
		memory.clear();
		conflicts.clear();
	}
	
	/**
	 * Analyza projektu
	 * @param project projekt
	 */
	public void analyzeProject(Project project) {
		clear();
		analyzeWindows(project.getRoot());
		// Vypisovani konfliktu a umisteni polozek v pameti
		// printConflicts();
		// printMemory();
	}
	
	/**
	 * Analyza oken
	 * @param window okno
	 */
	private void analyzeWindows(Window window) {
		for(Panel p : window.getPanels()) {
			analyzePanels(p);
		}
		for(Window w : window.getWindows()) {
			analyzeWindows(w);
		}
	}
	
	/**
	 * Analyza panelu
	 * @param panel panel
	 */
	private void analyzePanels(Panel panel) {
		for(Table t : panel.getTables()) {
			for(Item i: t.getItems()) {
				BigInteger address = i.getAddress();
				Item memItem = memory.get(address);
				if(memItem != null) {
					if(i.equals(memItem)) {
						continue;
						// item je jiz evidovan
					} else {
						if(!conflicts.contains(i)) {
							// pridani do seznamu konfliktu
							conflicts.add(i);
						}
					}
				} else {
					// zabrani pameti
					memory.put(address, i);
				}
			}
		}
	}
	
	/**
	 * Vrati, zdali je adresa volna
	 * @param address adresa
	 * @return kdyz je adresa volna, vrati TRUE
	 */
	public boolean isFree(BigInteger address) {
		Item memItem = memory.get(address);
		if(memItem != null) return false;
		return true;
	}
	
	/**
	 * Vrati polozku na adrese
	 * @param address adresa
	 * @return kdyz je adresa volna, vrati NULL
	 */
	public Item getItem(BigInteger address) {
		Item memItem = memory.get(address);
		return memItem;
	}
	
	/**
	 * Vypise obsah pameti na konzoli
	 */
	private void printMemory() {
		System.out.println("--- Memory ---");
		for(long adr = 0; adr <= MAX.longValue(); adr++) {
			Item memItem = memory.get(BigInteger.valueOf(adr));
			if(memItem != null) {
				String name = "";
				if(!memItem.getNames().isEmpty()) {
					name = memItem.getNames().get(0).getName();
				}
				System.out.println(memItem.getAddress() + " " + name);
			}
		}
	}
	
	/**
	 * Vypise konflikty na konzoli
	 */
	private void printConflicts() {
		System.out.println("--- Conflicts ---");
		for(Item i : conflicts) {
			String name = "";
			if(!i.getNames().isEmpty()) {
				name = i.getNames().get(0).getName();
			}
			System.out.println(i.getAddress() + " " + name);
		}
	}
	
}
