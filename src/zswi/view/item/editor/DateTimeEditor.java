package zswi.view.item.editor;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

import com.jfoenix.controls.JFXDatePicker;
import com.jfoenix.controls.JFXTimePicker;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import zswi.model.item.ItemDateTime;
import zswi.util.localization.Messages;

/**
 * Editor datove struktury DateTime
 */
public class DateTimeEditor implements EditorModule {

	/** editovana polozka */
	private ItemDateTime item;

	/** docasne datum */
	private LocalDate tempDate;
	
	/** docasny cas */
	private LocalTime tempTime;
	
	/** docasny cas */
	private LocalDateTime tempDateTime;

	/** vyber casu */
	private JFXDatePicker datePicker = new JFXDatePicker();
	
	/** vyber casu */
	private JFXTimePicker timePicker = new JFXTimePicker();

	/** stitek data */
	@FXML
	private Label dateLabel;

	/** panel data */
	@FXML
	private AnchorPane datePane;

	/** stitek casu */
	@FXML
	private Label timeLabel;

	/** panel casu */
	@FXML
	private AnchorPane timePane;

	/**
	 * Zmena hodnoty bez nutnosti instance tridy
	 * @param itemDate polozka
	 * @param valueTF nova hodnota
	 * @return vrati true pro OK stav
	 */
	public static boolean quickChangeOfValue(ItemDateTime itemDateTime, String value) {
		String tempValue = value;
		boolean ok = quickCheckOfValue(tempValue);
		if(!ok) {
			try {
				long longValue = Long.parseLong(value);
				ZoneId systemZone = ZoneId.systemDefault();
				ZoneOffset systemOffset = systemZone.getRules().getOffset(Instant.now());
				tempValue = LocalDateTime.ofEpochSecond(longValue, 0, systemOffset).toString();
				ok = true;
			} catch(Exception e) {
			//	e.printStackTrace();
			}
		}
		if (ok) {
			itemDateTime.setDateTime(LocalDateTime.parse(tempValue));
			return true;
		}
		return false;
	}

	/**
	 * Kontrola hodnoty bez nutnosti instance tridy
	 * @param valueTF nova hodnota
	 * @return vrati true pro OK stav
	 */
	public static boolean quickCheckOfValue(String value) {
		try {
			@SuppressWarnings("unused")
			LocalDateTime date = LocalDateTime.parse(value);
			return true;
		} catch (Exception e) {
			return false;
		}
	}

	/**
	 * Metoda spoustejici se automaticky po nacteni FXML
	 */
	@FXML
	private void initialize() {
		initializeLabels();
		initializeDatePane();
		initializeTimePane();
	}

	/**
	 * Inicializace stitku
	 */
	private void initializeLabels() {
		dateLabel.setText(Messages.getText("date") + ": ");
		timeLabel.setText(Messages.getText("time") + ": ");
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
	
	/** Kontrola data a casu */
	private boolean dateTimeCheck() {
		tempDateTime = LocalDateTime.of(tempDate, tempTime);
		return true;
	}
	
	/** Kontrola data */
	private boolean dateCheck() {
		tempDate = datePicker.getValue();
		return true;
	}
	
	/** Kontrola casu */
	private boolean timeCheck() {
		tempTime = timePicker.getValue();
		return true;
	}

	/**
	 * Nastavi datum polozky
	 * @param datum polozky
	 */
	private void setDateTimeInEditor(LocalDateTime date) {
		if (date != null) {
			this.tempDateTime = LocalDateTime.from(date);
			this.tempDate = LocalDate.from(date);
			this.tempTime = LocalTime.from(date);
			this.datePicker.setValue(tempDate);
			this.timePicker.setValue(tempTime);
		}
	}

	/**
	 * Vrati polozku datove struktury
	 * 
	 * @return polozka
	 */
	public ItemDateTime getItem() {
		return item;
	}

	/**
	 * Nastavi polozku datove struktury
	 * 
	 * @param item
	 *            polozka
	 */
	public void setItem(ItemDateTime item) {
		this.item = item;
		setDateTimeInEditor(item.getDateTime());
	}

	@Override
	public boolean isSavePossible() {
		if (!timeCheck())
			return false;
		if (!dateCheck())
			return false;
		if (!dateTimeCheck())
			return false;
		return true;
	}

	@Override
	public void save() {
		if (item != null) {
			item.setDateTime(tempDateTime);
		}
	}

}
