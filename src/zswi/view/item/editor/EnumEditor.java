package zswi.view.item.editor;

import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import zswi.AppData;
import zswi.model.enums.Enum;
import zswi.model.enums.EnumItem;
import zswi.model.item.ItemEnum;
import zswi.util.localization.Messages;

/**
 * Editor datove struktury String
 * 


 */
public class EnumEditor implements EditorModule {

	/** editovana polozka */
	private ItemEnum item;

	private Enum category;
	private EnumItem selection;

	/** stitek ciselniku */
	@FXML
	private Label enumLabel;

	/** vyber ciselniku */
	@FXML
	private ChoiceBox<Enum> enumCB;

	/** stitek hodnoty */
	@FXML
	private Label valueLabel;

	/** vyber hodnoty */
	@FXML
	private ChoiceBox<EnumItem> valueCB;

	/** posluchac zmen kategorie */
	private final ChangeListener<Enum> categoryListener = (observable, oldValue, newValue) -> {
		if (newValue != null) {
			setCategoryInEditor(newValue);
			initializeCategories();
			initializeValues();
		}
	};

	/** posluchac zmen hodnoty */
	private final ChangeListener<EnumItem> valueListener = (observable, oldValue, newValue) -> {
		if (newValue != null) {
			setSelectionInEditor(newValue);
			initializeCategories();
			initializeValues();
		}
	};

	/*
	 * Metoda spoustejici se automaticky po nacteni FXML
	 */
	@FXML
	private void initialize() {
		removeObservers();
		initializeLabels();
		initializeCategories();
		initializeValues();
		addObservers();
	}

	/**
	 * Inicializace stitku
	 */
	private void initializeLabels() {
		enumLabel.setText(Messages.getText("enum") + ": ");
		valueLabel.setText(Messages.getText("value") + ": ");
	}

	/**
	 * Inicializace kategorii
	 */
	private void initializeCategories() {
		this.enumCB.setItems(AppData.enums);
		if (this.category != null) {
			this.enumCB.getSelectionModel().select(category);
		}
	}

	/**
	 * Inicializace hodnot
	 */
	private void initializeValues() {
		if (this.category != null) {
			this.valueCB.setItems(this.category.getItems());
			if (this.selection != null) {
				this.valueCB.getSelectionModel().select(selection);
			}
		}
	}

	/** Kontrola hodnoty */
	private boolean valueCheck() {
		if (this.category != null) {
			return true;
		} else {
			return false;
		}
	}

	/**
	 * Prida posluchace
	 */
	private void addObservers() {
		enumCB.getSelectionModel().selectedItemProperty().addListener(categoryListener);
		valueCB.getSelectionModel().selectedItemProperty().addListener(valueListener);
	}

	/**
	 * Odstrani posluchace
	 */
	private void removeObservers() {
		enumCB.getSelectionModel().selectedItemProperty().removeListener(categoryListener);
		valueCB.getSelectionModel().selectedItemProperty().removeListener(valueListener);
	}

	/**
	 * Nastavi delku polozky
	 * 
	 * @param category
	 *            kategorie
	 */
	private void setCategoryInEditor(Enum category) {
		this.category = category;
		this.enumCB.getSelectionModel().select(category);
	}

	/**
	 * Nastavi hodnotu polozky
	 * 
	 * @param selection
	 *            hodnota
	 */
	private void setSelectionInEditor(EnumItem selection) {
		if (selection != null) {
			this.selection = selection;
			this.valueCB.getSelectionModel().select(selection);
		}
	}

	/**
	 * Vrati polozku datove struktury
	 * 
	 * @return polozka
	 */
	public ItemEnum getItem() {
		return item;
	}

	/**
	 * Nastavi polozku datove struktury
	 * 
	 * @param item
	 *            polozka
	 */
	public void setItem(ItemEnum item) {
		this.item = item;
		setCategoryInEditor(item.getEnum());
		setSelectionInEditor(item.getSelected());
	}

	@Override
	public boolean isSavePossible() {
		if (!valueCheck())
			return false;
		return true;
	}

	@Override
	public void save() {
		if (item != null) {
			item.setEnum(category);
			item.selectItem(selection);
		}
	}

}
