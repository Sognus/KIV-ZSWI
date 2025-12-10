package zswi.view.item.editor;

import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import zswi.model.item.ItemString;
import zswi.util.localization.Messages;

/**
 * Editor datove struktury String


 */
public class StringEditor implements EditorModule {
	
	/** editovana polozka */
	private ItemString item;
	
	/** docasna hodnota */
	private String tempValue;
	
	/** docasna delka */
	private int tempLength;
	
	/** stitek delky */
	@FXML
	private Label lengthLabel;
	
	/** textove pole delky */
	@FXML
	private TextField lengthTF;
	
	/** stitek hodnoty */
	@FXML
	private Label valueLabel;
	
	/** textove pole hodnoty */
	@FXML
	private TextField valueTF;
	
	/** posluchac zmen hodnoty */
	private final ChangeListener<String> valueListener = (observable, oldValue, newValue) -> {
		if(newValue != null) {
			valueCheck();
		}
	};
	
	/**
	 * Zmena hodnoty bez nutnosti instance tridy
	 * @param itemFloat polozka
	 * @param valueTF nova hodnota
	 * @return vrati true pro OK stav
	 */
	public static boolean quickChangeOfValue(ItemString itemString, String value) {
		boolean ok = quickCheckOfValue(itemString.getLength(), value);
		if(ok) {
			itemString.setValue(value);
			return true;
		}
		return false;
	}
	
	/**
	 * Kontrola hodnoty bez nutnosti instance tridy
	 * @param value nova hodnota
	 * @return vrati true pro OK stav
	 */
	public static boolean quickCheckOfValue(int length, String value) {
		boolean result = true;
		if(length < value.getBytes().length) result = false;
		return result;
	}
	
	/*
	 * Metoda spoustejici se automaticky po nacteni FXML
	 */
	@FXML
	private void initialize() {
		removeObservers();
		initializeLabels();
		initializeLengthTextField();
		initializeValueTextField();
		addObservers();
	}

	/**
	 * Inicializace stitku
	 */
	private void initializeLabels() {
		lengthLabel.setText(Messages.getText("length") + ": ");
		valueLabel.setText(Messages.getText("value") + ": ");
	}
	
	/**
	 * Inicializace textoveho pole delky
	 */
	private void initializeLengthTextField() {

	}
	
	/**
	 * Inicializace textoveho pole hodnoty
	 */
	private void initializeValueTextField() {

	}
	
	/** Kontrola hodnoty */
	private boolean valueCheck() {
		boolean result = true;
		int length = 0;
		try {
			length = Integer.parseInt(lengthTF.getText());
		} catch(Exception e) {
			result = false;
		}
		if(result) {
			result = quickCheckOfValue(length, valueTF.getText());
		}
		if(result) {
			tempLength = length;
			tempValue = valueTF.getText();
			lengthTF.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #000000;");
		} else {
			lengthTF.setStyle("-fx-background-color: #E74C3C; -fx-border-color: #C0392B;");
		}
		return result;
	}
	
	/**
	 * Prida posluchace
	 */
	private void addObservers() {
		valueTF.textProperty().addListener(valueListener);
		lengthTF.textProperty().addListener(valueListener);
	}
	
	/**
	 * Odstrani posluchace
	 */
	private void removeObservers() {
		valueTF.textProperty().removeListener(valueListener);
		lengthTF.textProperty().removeListener(valueListener);
	}
	
	/** 
	 * Nastavi delku polozky
	 * @param length delka polozky
	 */
	private void setLengthInEditor(int length) {
		this.tempLength = length;
		this.lengthTF.setText(String.valueOf(length));
	}
	
	/** 
	 * Nastavi hodnotu polozky
	 * @param value hodnota polozky
	 */
	private void setValueInEditor(String value) {
		if(value != null) {
			this.tempValue = value;
			this.valueTF.setText(value);
		}
	}
	
	/**
	 * Vrati polozku datove struktury
	 * @return polozka
	 */
	public ItemString getItem() {
		return item;
	}

	/**
	 * Nastavi polozku datove struktury
	 * @param item polozka
	 */
	public void setItem(ItemString item) {
		this.item = item;
		setLengthInEditor(item.getLength());
		setValueInEditor(item.getValue());
	}

	@Override
	public boolean isSavePossible() {
		if(!valueCheck()) return false;
		return true;
	}

	@Override
	public void save() {
		if(item != null) {
			item.setLength(tempLength);
			item.setValue(tempValue);
		}
	}
	
}
