package zswi.view.item.editor;

import java.math.BigInteger;

import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import zswi.model.IntegerFormat;
import zswi.model.item.ItemInteger;
import zswi.util.localization.Messages;

/**
 * Editor datove struktury Integer


 */
public class IntegerEditor implements EditorModule {
	
	/** editovana polozka */
	private ItemInteger item;
	
	/** docasna hodnota */
	private BigInteger tempValue = BigInteger.valueOf(0);
	
	/** docasny format */
	private IntegerFormat tempFormat;
	
	/** docasna delka */
	private int tempLength = 8;
	
	/** stitek hodnoty */
	@FXML
	private Label valueLabel;
	
	/** textove pole hodnoty */
	@FXML
	private TextField valueTF;
	
	/** stitek delky */
	@FXML
	private Label lengthLabel;
	
	/** spinner pro nastaveni delky */
	@FXML
	private Spinner<IntegerLengthType> lengthSpinner;
	
	/** stitek formatu */
	@FXML
	private Label formatLabel;
	
	/** vyber formatu */
	@FXML
	private ChoiceBox<IntegerFormat> formatCB;
	
	/**
	 * Zmena hodnoty bez nutnosti instance tridy
	 * @param itemInteger polozka
	 * @param valueTF nova hodnota
	 * @return vrati true pro OK stav
	 */
	public static boolean quickChangeOfValue(ItemInteger itemInteger, String value) {
		boolean ok = quickCheckOfValue(itemInteger, value);
		if(ok) {
			itemInteger.setValue(parseBigInteger(value).intValue());
			return true;
		}
		return false;
	}
	
	/**
	 * Kontrola cisla bez nutnosti instance tridy
	 * @param checkedItem kontrolovana polozka
	 * @param valueTF nova hodnota
	 * @return vrati true pro OK stav
	 */
	public static boolean quickCheckOfValue(ItemInteger checkedItem, String value) {
		BigInteger bigInteger = parseBigInteger(value);
		if(bigInteger != null) {
			if(!isValidFormat(bigInteger, checkedItem.getFormat())) return false;
			if(!isValidLength(bigInteger, checkedItem.getLength(), checkedItem.getFormat())) return false;
			return true;
		}
		return false;
	}
	
	/**
	 * Pokusi se o prevod Stringu na BigInteger
	 * @param value ciselna hodnota
	 * @return uspesny prevod vrati BigInteger, pri selhani vraci null
	 */
	public static BigInteger parseBigInteger(String value) {
		try {
			BigInteger bigInteger = new BigInteger(value);
			return bigInteger;
		} catch(Exception e) {
			return null;
		}
	}
	
	/**
	 * Validni format cisla
	 * @param bigInteger cislo
	 * @param format format cisla
	 * @return vrati, zdali ma cislo nastaveny spravny format
	 */
	public static boolean isValidFormat(BigInteger bigInteger, IntegerFormat format) {
		boolean result = true;
		if(format.equals(IntegerFormat.UNSIGNED) && bigInteger.compareTo(BigInteger.valueOf(0)) < 0) {
			result = false;
		}
		return result;
	}
	
	/**
	 * Vrati, zdali je validni delka cisla
	 * @param bigInteger cislo
	 * @param length delka cisla
	 * @param format foramt cisla
	 * @return vrati, zdali ma cislo nastavenou dostatecnou delku
	 */
	public static boolean isValidLength(BigInteger bigInteger, int length, IntegerFormat format) {
		boolean result = true;
		int bits = length * 8;
		if(format.equals(IntegerFormat.SIGNED)) {
			bits -= 1;
		}
		BigInteger maxValue = BigInteger.valueOf(((long) Math.pow(2, bits) - 1));
		BigInteger minValue = BigInteger.valueOf(0L);
		if(format.equals(IntegerFormat.SIGNED)) {
			minValue = BigInteger.valueOf(((long) Math.pow(2, bits) - 2) * -1);
		}
		if(maxValue.compareTo(bigInteger) < 0 || minValue.compareTo(bigInteger) > 0) {
			result = false;
		}
		return result;
	}
	
	/*
	 * Metoda spoustejici se automaticky po nacteni FXML
	 */
	@FXML
	private void initialize() {
		initializeLabels();
		initializeLengthSpinner();
		initializeformatChoiceBox();
		initializeValueTextField();
	}

	/**
	 * Inicializace stitku
	 */
	private void initializeLabels() {
		formatLabel.setText(Messages.getText("format") + ": ");
		lengthLabel.setText(Messages.getText("length") + ": ");
		valueLabel.setText(Messages.getText("value") + ": ");
	}
	
	/**
	 * Inicializace spinneru pro nastaveni delky
	 */
	private void initializeLengthSpinner() {
		SpinnerValueFactory<IntegerLengthType> valueFactory = new SpinnerValueFactory.ListSpinnerValueFactory<IntegerLengthType>(IntegerLengthType.getDefaultList());
		lengthSpinner.setValueFactory(valueFactory);
		if(item != null) {
			IntegerLengthType temp = IntegerLengthType.getIntegerLengthType(item.getLength());
			if(temp != null) {
				lengthSpinner.getValueFactory().setValue(temp);
			}
		} else {
			lengthSpinner.getValueFactory().setValue(IntegerLengthType.EIGHT);
		}
		observeLengthSpinner();
	}
	
	/**
	 * Inicializace formatu datove struktury 
	 */
	private void initializeformatChoiceBox() {
		formatCB.setItems(IntegerFormat.getDefaultList());
		observeFormatChoiceBox();
		formatCB.getSelectionModel().select(0);
	}
	
	/**
	 * Inicializace hodnoty datove struktury 
	 */
	private void initializeValueTextField() {
		observeValueTextField();
		valueTF.setText("0");
	}
	
	/** Kontrola formatu */
	private boolean formatCheck() {
		boolean result = isValidFormat(tempValue, tempFormat);
		if(!result) {
			formatCB.setStyle("-fx-background-color: #E74C3C; -fx-border-color: #C0392B;");
		} else {
			formatCB.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #000000;");
		}
		return result;
	}
	
	/** Kontrola delky */
	private boolean lengthCheck() {
		boolean result = isValidLength(tempValue, tempLength, tempFormat);
		if(!result) {
			lengthSpinner.setStyle("-fx-base: #E74C3C; -fx-control-inner-background: #E74C3C; -fx-background-color: #E74C3C; -fx-border-color: #C0392B;");
		} else {
			lengthSpinner.setStyle("-fx-base: #FFFFFF; -fx-control-inner-background: #FFFFFF; -fx-background-color: #FFFFFF; -fx-border-color: #000000;");
		}
		return result;
	}
	
	/** Kontrola hodnoty */
	private boolean valueCheck(String value) {
		boolean result = true;
		BigInteger bigInteger = parseBigInteger(value);
		if(bigInteger != null) {
			this.tempValue = bigInteger;
			valueTF.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #000000;");
			if(bigInteger.compareTo(new BigInteger("0")) < 0) {
				formatCB.setValue(IntegerFormat.SIGNED);
			}
		} else {
			valueTF.setStyle("-fx-background-color: #E74C3C; -fx-border-color: #C0392B;");
			result = false;
		}
		return result;
	}
	
	/**
	 * Posluchac zmen hodnoty datove struktury 
	 */
	private void observeFormatChoiceBox() {
		formatCB.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
			if(newValue != null) {
				this.tempFormat = newValue;
				formatCheck();
				lengthCheck();
			}
		});
	}
	
	/**
	 * Posluchac zmen formatu datove struktury 
	 */
	private void observeLengthSpinner() {
		lengthSpinner.valueProperty().addListener((observable, oldValue, newValue) -> {
			if(newValue != null) {
				this.tempLength = newValue.getLength();
				formatCheck();
				lengthCheck();
			}
		});
	}
	
	/**
	 * Posluchac zmen hodnoty datove struktury 
	 */
	private void observeValueTextField() {
		valueTF.textProperty().addListener((observable, oldValue, newValue) -> {
			if(newValue != null && !newValue.isEmpty()) {
				valueCheck(newValue);
				formatCheck();
				lengthCheck();
			} else {
				valueTF.setStyle("-fx-background-color: #E74C3C; -fx-border-color: #C0392B;");
			}
		});
	}
	
	/** 
	 * Nastavi hodnotu polozky
	 * @param hodnotu polozky
	 */
	private void setValueInEditor(BigInteger value) {
		if(value != null) {
			this.tempValue = new BigInteger(value.toString());
			this.valueTF.setText(value.toString());
		}
	}
	
	/**
	 * Vrati polozku datove struktury integer
	 * @return polozka
	 */
	public ItemInteger getItem() {
		return item;
	}

	/**
	 * Nastavi polozku datove struktury integer
	 * @param item polozka
	 */
	public void setItem(ItemInteger item) {
		this.item = item;
		setValueInEditor(BigInteger.valueOf((long)item.getValue()));
	}
	
	@Override
	public boolean isSavePossible() {
		if(!formatCheck()) return false;
		if(!lengthCheck()) return false;
		if(!valueCheck(String.valueOf(tempValue))) return false;
		return true;
	}

	@Override
	public void save() {
		if(item != null) {
			item.setValue(tempValue.intValue());
			item.setFormat(tempFormat);
			item.setLength(tempLength);
		}
	}
	
}
