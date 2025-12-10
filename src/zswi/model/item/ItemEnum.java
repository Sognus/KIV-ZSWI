package zswi.model.item;

import javax.xml.bind.annotation.XmlElement;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import zswi.model.enums.Enum;
import zswi.model.enums.EnumItem;

/**
 * * Polozka typu Enum
 * 


 */
public class ItemEnum extends Item {

	/** Pouzity ciselnik */
	private ObjectProperty<Enum> enumProperty;

	/**
	 * Aktualne vybrana polozka ciselniku
	 * 
	 * null - polozka nebyla vybrana
	 */
	private ObjectProperty<EnumItem> selectedProperty;

	/**
	 * Vytvori polozku typu ItemEnum na základě množiny, ze které se bude vybírat
	 * (Enum) a položky, která byla vybrána (EnumItem).
	 * 
	 * Pokud položku EnumItem nelze vybrat, nebude vybrána žádná položka EnumItem
	 * 
	 * @param enm
	 *            ciselnik, ze ktereho se bude vybirat
	 * @param selected
	 *            vybrana polozka (objekt)
	 */
	public ItemEnum(Enum enm, EnumItem selected) {
		this(enm);
		this.selectItem(selected);
	}

	/**
	 * Vytvori polozku typu ItemEnum na základě množiny, ze které se bude vybírat
	 * (Enum) a indexu položky EnumItem uložené v objektu Enum
	 * 
	 * Pokud položku EnumItem nelze vybrat, nebude vybrána žádná položka EnumItem
	 * 
	 * @param enm
	 *            ciselnik, ze ktereho se bude vybirat
	 * @param selected
	 *            vybrana polozka (index)
	 */
	public ItemEnum(Enum enm, int selectedIndex) {
		this(enm);
		this.selectItemIndex(selectedIndex);
	}

	/**
	 * Vytvori polozku typu ItemEnum na základě množiny, ze které se bude vybírat.
	 * Jako vybranou polozku EnumItem zvolí hodnotu null, což znamená že nebyla
	 * vybrána položka žádná.
	 * 
	 * @param enm
	 *            ciselnik, ze ktereho se bude vybirat
	 */
	public ItemEnum(Enum enm) {
		this();
		this.enumProperty.set(enm);
	}

	/**
	 * Vytvori prazdny objekt typu ItemEnum
	 * 
	 */
	public ItemEnum() {
		this.enumProperty = new SimpleObjectProperty<Enum>(null);
		// Vytvoreni vyberove polozky
		this.selectedProperty = new SimpleObjectProperty<EnumItem>(null);
		setType(ItemType.ENUM);
	}

	/**
	 * Provede vyber jedne polozky EnumItem z aktualne pouzivane sady Enum
	 * 
	 * Pokud je vstupem null, zruší se vybrání všech položek
	 * 
	 * @param toSelect
	 *            polozka, ktera se ma vybrat
	 * @return uspesnost operace
	 */

	public boolean selectItem(EnumItem toSelect) {
		// Pokud je vstup null, znamena to odvybrani
		if (toSelect == null) {
			this.selectedProperty.set(null);
			return true;
		}

		Enum savedProperty = this.enumProperty.get();

		// Neprovadej nic, pokud ciselnik nebyl vybran
		if (savedProperty == null) {
			return false;
		}

		// Neprovadej nic pokud neni z ceho vybirat
		if (savedProperty.getItems() == null || savedProperty.getItems().size() < 1) {
			return false;
		}

		// Neprovadej nic, pokud item nepatri do mnoziny ciselniku
		if (!savedProperty.getItems().contains(toSelect)) {
			return false;
		}

		// Proved vyber itemu
		this.selectedProperty.set(toSelect);
		return true;
	}

	/**
	 * Vybere položku z vybrané množiny na základě jejího číselného indexu.
	 * 
	 * Index -1 je vyhrazen na odvýběr položky
	 * 
	 * @param index
	 * @return
	 */
	public boolean selectItemIndex(int index) {
		// Index -1 vyhrazen jako odvýběr položky
		if (index == -1) {
			this.selectedProperty.set(null);
		}

		// Nelze vybirat zaporne indexy z intervalu (-inf, -2>
		if (index < -1) {
			return false;
		}

		Enum savedProperty = this.enumProperty.get();

		// Nelze vybirat z niceho - instance chybi
		if (savedProperty == null) {
			return false;
		}

		// Nelze vybirat z niceho - uloziste chybi
		if (savedProperty.getItems() == null) {
			return false;
		}

		int maximum = savedProperty.getItems().size() - 1;

		// Nelze vybirat z niceho - uloziste neobsahuje polozky
		if (maximum < 0) {
			return false;
		}

		// Nelze vybirat - maximalni index prekrocen
		if (index > maximum) {
			return false;
		}

		// Provedeni vyberu
		EnumItem toSelect = this.enumProperty.get().getItems().get(index);
		this.selectedProperty.set(toSelect);
		return true;

	}

	/**
	 * Setter pro enum
	 * 
	 * @param newEnum
	 */
	public void setEnum(Enum newEnum) {
		// Pokud je polozka stejna nebudu provadet zmenu
		if (this.enumProperty.get() == newEnum) {
			return;
		}

		// Je treba take nastavit vybranou polozku na null pac predchozi vybrana polozka
		// nemusi byt validni
		this.enumProperty.set(newEnum);
		this.selectedProperty.set(null);
	}

	/**
	 * Getter pro Enum
	 * 
	 * @return
	 */
	public Enum getEnum() {
		return this.enumProperty.get();
	}

	@Deprecated
	/**
	 * Pristup k property enumProperty
	 * 
	 * Deprecated - nemelo by se pouzivat, lze obejit settery
	 * 
	 * @return enumProperty
	 */
	public ObjectProperty<Enum> enumProperty() {
		return this.enumProperty;
	}

	/**
	 * Getter pro aktualne vybranou polozku
	 * 
	 * @return
	 * 
	 */
	@XmlElement(name = "selectedItem", type = EnumItem.class)
	public EnumItem getSelected() {
		return this.selectedProperty.get();
	}

	/**
	 * Deprecated metoda pro nastaveni vybraného itemu.
	 * 
	 * Pouze pro přístup z JAXB, nepoužívat.
	 * 
	 * @param enumItem
	 */
	@Deprecated
	public void setSelected(EnumItem enumItem) {
		this.selectItem(enumItem);
	}

	@Deprecated
	/**
	 * Pristup k property selectedProperty
	 * 
	 * Deprecated - nemelo by se pouzivat, lze obejit settery
	 * 
	 * @return selectedProperty
	 */
	public ObjectProperty<EnumItem> selectedProperty() {
		return selectedProperty;

	}

	/**
	 * Resi, zda je z mnoziny Enum vybrana polozka EnumItem a zda je vyber validni
	 * 
	 * false - polozka neni vybrana ci je nevalidni
	 * 
	 * true - polozka vybrana a je validni
	 * 
	 * @return vybrani validni polozky
	 */
	public boolean hasSelected() {
		// Nic neni vybrano - polozka je null
		if (this.selectedProperty.get() == null) {
			return false;
		}

		// Ikdyby bylo cokoliv vybrano, neni to validni pac mnozina vyberu je jina
		if (this.enumProperty.get() == null) {
			return false;
		}

		// Uloziste vyberove mnoziny neexistuje
		if (this.enumProperty.get().getItems() == null) {
			return false;
		}

		// Vybrany predmet neni z mnoziny moznych predmetu
		if (!this.enumProperty.get().getItems().contains(selectedProperty.get())) {
			return false;
		}

		// Vše v pořádku - asi
		return true;
	}

	/**
	 * Pokud je polozka validne vybrana, vrati index na kterem je v Enum ulozena
	 * polozka EnumItem.
	 * 
	 * Pokud polozka vybrana neni, vrati hodnotu -1
	 * 
	 * @return index vyberu
	 */
	public int getSelectedIndex() {
		if (!hasSelected()) {
			return -1;
		}

		return this.enumProperty.get().getItems().indexOf(selectedProperty.get());
	}

	@Override
	public String toString() {
		return selectedProperty.getName();
	}

}
