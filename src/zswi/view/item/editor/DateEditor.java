package zswi.view.item.editor;

import java.time.LocalDate;

import com.jfoenix.controls.JFXDatePicker;

import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import zswi.model.DateFormat;
import zswi.model.item.ItemDate;
import zswi.util.localization.Messages;

/**
 * Editor datove struktury Date
 * 


 */
public class DateEditor implements EditorModule {

	/** editovana polozka */
	private ItemDate item;

	/** docasny format */
	private DateFormat tempFormat;

	/** docasne datum */
	private LocalDate tempDate;

	/** vyber casu */
	private JFXDatePicker datePicker = new JFXDatePicker();

	/** stitek data */
	@FXML
	private Label dateLabel;

	/** panel data */
	@FXML
	private AnchorPane datePane;

	/** stitek formatu */
	@FXML
	private Label formatLabel;

	/** vyber formatu */
	@FXML
	private ChoiceBox<DateFormat> formatCB;

	/**
	 * Zmena hodnoty bez nutnosti instance tridy
	 * 
	 * @param itemDate
	 *            polozka
	 * @param valueTF
	 *            nova hodnota
	 * @return vrati true pro OK stav
	 */
	public static boolean quickChangeOfValue(ItemDate itemDate, String value) {
		boolean ok = quickCheckOfValue(value);
		if (ok) {
			itemDate.setDate(LocalDate.parse(value));
			return true;
		}
		return false;
	}

	/**
	 * Kontrola hodnoty bez nutnosti instance tridy
	 * 
	 * @param valueTF
	 *            nova hodnota
	 * @return vrati true pro OK stav
	 */
	public static boolean quickCheckOfValue(String value) {
		try {
			@SuppressWarnings("unused")
			LocalDate date = LocalDate.parse(value);
			return true;
		} catch (Exception e) {
			return false;
		}
	}

	/*
	 * Metoda spoustejici se automaticky po nacteni FXML
	 */
	@FXML
	private void initialize() {
		initializeLabels();
		initializeDatePane();
		initializeformatChoiceBox();
	}

	/**
	 * Inicializace stitku
	 */
	private void initializeLabels() {
		dateLabel.setText(Messages.getText("date") + ": ");
		formatLabel.setText(Messages.getText("format") + ": ");
	}
	
	/**
	 * Inicializace panelu casu
	 */
	private void initializeDatePane() {
		datePane.getChildren().add(datePicker);
		AnchorPane.setTopAnchor(datePicker, 0.0);
		AnchorPane.setRightAnchor(datePicker, 0.0);
		AnchorPane.setLeftAnchor(datePicker, 0.0);
		AnchorPane.setBottomAnchor(datePicker, 0.0);
		datePane.setStyle("-fx-padding: 0 0 0 10px; -fx-background-color: #FFFFFF; -fx-border-color: #000000;");
	}

	/**
	 * Inicializace formatu datove struktury
	 */
	private void initializeformatChoiceBox() {
		formatCB.setItems(DateFormat.getDefaultList());
		formatCB.getSelectionModel().select(0);
	}

	/** Kontrola data */
	private boolean dateCheck() {
		tempDate = datePicker.getValue();
		return true;
	}

	/** Kontrola formatu */
	private boolean formatCheck() {
		tempFormat = formatCB.getSelectionModel().getSelectedItem();
		return true;
	}

	/**
	 * Nastavi datum polozky
	 * 
	 * @param datum
	 *            polozky
	 */
	private void setDateInEditor(LocalDate date) {
		if (date != null) {
			this.tempDate = LocalDate.from(date);
			this.datePicker.setValue(tempDate);
		}
	}

	/**
	 * Vrati polozku datove struktury
	 * 
	 * @return polozka
	 */
	public ItemDate getItem() {
		return item;
	}

	/**
	 * Nastavi polozku datove struktury
	 * 
	 * @param item
	 *            polozka
	 */
	public void setItem(ItemDate item) {
		this.item = item;
		setDateInEditor(item.getDate());
	}

	@Override
	public boolean isSavePossible() {
		if (!formatCheck())
			return false;
		if (!dateCheck())
			return false;
		return true;
	}

	@Override
	public void save() {
		if (item != null) {
			item.setDateFormat(tempFormat);
			item.setDate(tempDate);
		}
	}

}
