package zswi.view.item.editor;

import java.time.LocalTime;

import com.jfoenix.controls.JFXTimePicker;

import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import zswi.model.TimeFormat;
import zswi.model.item.ItemTime;
import zswi.util.localization.Messages;

/**
 * Editor datove struktury Time
 * 


 */
public class TimeEditor implements EditorModule {

	/** editovana polozka */
	private ItemTime item;

	/** docasny format */
	private TimeFormat tempFormat;

	/** docasny cas */
	private LocalTime tempTime;

	/** vyber casu */
	private JFXTimePicker timePicker = new JFXTimePicker();

	/** stitek casu */
	@FXML
	private Label timeLabel;

	/** panel casu */
	@FXML
	private AnchorPane timePane;

	/** stitek formatu */
	@FXML
	private Label formatLabel;

	/** vyber formatu */
	@FXML
	private ChoiceBox<TimeFormat> formatCB;

	/**
	 * Zmena hodnoty bez nutnosti instance tridy
	 * 
	 * @param itemTime
	 *            polozka
	 * @param valueTF
	 *            nova hodnota
	 * @return vrati true pro OK stav
	 */
	public static boolean quickChangeOfValue(ItemTime itemTime, String value) {
		boolean ok = quickCheckOfValue(value);
		if (ok) {
			itemTime.setTime(LocalTime.parse(value));
			return true;
		}
		return false;
	}

	/**
	 * Kontrola casu bez nutnosti instance tridy
	 * 
	 * @param valueTF
	 *            nova hodnota
	 * @return vrati true pro OK stav
	 */
	public static boolean quickCheckOfValue(String value) {
		try {
			@SuppressWarnings("unused")
			LocalTime time = LocalTime.parse(value);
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
		initializeTimePane();
		initializeformatChoiceBox();
	}

	/**
	 * Inicializace stitku
	 */
	private void initializeLabels() {
		formatLabel.setText(Messages.getText("format") + ": ");
		timeLabel.setText(Messages.getText("time") + ": ");
	}
	
	/**
	 * Inicializace panelu casu
	 */
	private void initializeTimePane() {
		timePane.getChildren().add(timePicker);
		AnchorPane.setTopAnchor(timePicker, 0.0);
		AnchorPane.setRightAnchor(timePicker, 0.0);
		AnchorPane.setLeftAnchor(timePicker, 0.0);
		AnchorPane.setBottomAnchor(timePicker, 0.0);
		timePane.setStyle("-fx-padding: 0 0 0 10px; -fx-background-color: #FFFFFF; -fx-border-color: #000000;");
	}

	/**
	 * Inicializace formatu datove struktury
	 */
	private void initializeformatChoiceBox() {
		formatCB.setItems(TimeFormat.getDefaultList());
		formatCB.getSelectionModel().select(0);
	}

	/** Kontrola casu */
	private boolean timeCheck() {
		boolean result = quickCheckOfValue(timePicker.getValue().toString());
		if (result) {
			tempTime = timePicker.getValue();
		}
		return result;
	}

	/** Kontrola formatu */
	private boolean formatCheck() {
		boolean result = false;
		if (formatCB.getSelectionModel().getSelectedItem() != null) {
			tempFormat = formatCB.getSelectionModel().getSelectedItem();
			result = true;
		}
		return result;
	}

	/**
	 * Nastavi cas polozky
	 * 
	 * @param cas
	 *            polozky
	 */
	private void setTimeInEditor(LocalTime time) {
		if (time != null) {
			this.tempTime = LocalTime.from(time);
			this.timePicker.setValue(tempTime);
		}
	}

	/**
	 * Vrati polozku datove struktury
	 * 
	 * @return polozka
	 */
	public ItemTime getItem() {
		return item;
	}

	/**
	 * Nastavi polozku datove struktury
	 * 
	 * @param item
	 *            polozka
	 */
	public void setItem(ItemTime item) {
		this.item = item;
		setTimeInEditor(item.getTime());
	}

	@Override
	public boolean isSavePossible() {
		if (!formatCheck())
			return false;
		if (!timeCheck())
			return false;
		return true;
	}

	@Override
	public void save() {
		if (item != null) {
			item.setTimeFormat(tempFormat);
			item.setTime(tempTime);
		}
	}

}
