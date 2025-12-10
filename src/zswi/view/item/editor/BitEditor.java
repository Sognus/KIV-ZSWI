package zswi.view.item.editor;

import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import zswi.model.item.ItemBit;
import zswi.util.localization.Messages;

/**
 * Editor datove struktury Bit


 */
public class BitEditor implements EditorModule {
	
	/** editovana polozka */
	private ItemBit item;
	
	/** docasna hodnota */
	private boolean tempValue;
	
	/** stitek hodnoty */
	@FXML
	private Label valueLabel;
	
	/** textove pole hodnoty */
	@FXML
	private TextField valueTF;
	
	/** posluchac zmen hodnoty */
	private final ChangeListener<String> valueListener = (observable, oldValue, newValue) -> {
		if(newValue != null) {
			valueCheck(newValue);
		}
	};
	
	/**
	 * Zmena hodnoty bez nutnosti instance tridy
	 * @param itemBit polozka
	 * @param valueTF nova hodnota
	 * @return vrati true pro OK stav
	 */
	public static boolean quickChangeOfValue(ItemBit itemBit, String value) {
		boolean ok = quickCheckOfValue(value);
		if(ok) {
			itemBit.setValue(value.equals("1") ? true : false);
			return true;
		}
		return false;
	}
	
	/**
	 * Kontrola hodnoty bez nutnosti instance tridy
	 * @param value nova hodnota
	 * @return vrati true pro OK stav
	 */
	public static boolean quickCheckOfValue(String value) {
		boolean result = true;
		if(value.isEmpty() || (!value.equals("0") && !value.equals("1"))) {
			result = false;
		}
		return result;
	}
	
	/*
	 * Metoda spoustejici se automaticky po nacteni FXML
	 */
	@FXML
	private void initialize() {
		removeObservers();
		initializeLabels();
		initializeValueTextField();
		addObservers();
	}
	
	/**
	 * Inicializace stitku
	 */
	private void initializeLabels() {
		valueLabel.setText(Messages.getText("value") + ": ");
	}
	
	/**
	 * Inicializace textoveho pole hodnoty
	 */
	private void initializeValueTextField() {
		valueTF.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #000000;");
	}
	
	/** Kontrola hodnoty */
	private boolean valueCheck(String value) {
		boolean result = quickCheckOfValue(value);
		if(!result) {
			valueTF.setStyle("-fx-background-color: #E74C3C; -fx-border-color: #C0392B;");
		} else {
			valueTF.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #000000;");
			tempValue = (value.equals("1") ? true : false);
		}
		return result;
	}
	
	/**
	 * Prida posluchace
	 */
	private void addObservers() {
		valueTF.textProperty().addListener(valueListener);
	}
	
	/**
	 * Odstrani posluchace
	 */
	private void removeObservers() {
		valueTF.textProperty().removeListener(valueListener);
	}
	
	/** 
	 * Nastavi hodnotu polozky
	 * @param value hodnota polozky
	 */
	private void setValueInEditor(boolean value) {
		this.tempValue = value;
		this.valueTF.setText((value ? "1" : "0"));
	}
	
	/**
	 * Vrati polozku datove struktury
	 * @return polozka
	 */
	public ItemBit getItem() {
		return item;
	}

	/**
	 * Nastavi polozku datove struktury
	 * @param item polozka
	 */
	public void setItem(ItemBit item) {
		this.item = item;
		setValueInEditor(item.getValue());
	}

	@Override
	public boolean isSavePossible() {
		if(!valueCheck(valueTF.getText())) return false;
		return true;
	}

	@Override
	public void save() {
		if(item != null) {
			item.setValue(tempValue);
		}
	}
	
}
