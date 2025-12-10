package zswi.view.item;

import java.io.IOException;

import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import zswi.AppData;
import zswi.Main;
import zswi.model.Table;
import zswi.model.enums.EnumItem;
import zswi.model.item.Item;
import zswi.model.item.ItemBit;
import zswi.model.item.ItemDate;
import zswi.model.item.ItemDateTime;
import zswi.model.item.ItemDouble;
import zswi.model.item.ItemEnum;
import zswi.model.item.ItemFloat;
import zswi.model.item.ItemInteger;
import zswi.model.item.ItemString;
import zswi.model.item.ItemTime;
import zswi.model.item.ItemType;
import zswi.util.localization.Messages;
import zswi.view.IconType;
import zswi.view.item.editor.BitEditor;
import zswi.view.item.editor.DateEditor;
import zswi.view.item.editor.DateTimeEditor;
import zswi.view.item.editor.DoubleEditor;
import zswi.view.item.editor.FloatEditor;
import zswi.view.item.editor.IntegerEditor;
import zswi.view.item.editor.ItemEditor;
import zswi.view.item.editor.StringEditor;
import zswi.view.item.editor.TimeEditor;

/**
 * Zobrazeni polozky
 */
public class ItemOverview {

	/** obrazek tlacitka */
	private ImageView image;
	
	/** tlacitko nabidky polozky */
	@FXML
	private MenuButton itemMenuButton;
	
	/** polozka menu editace polozky */
	@FXML
	private MenuItem editItemMI;
	
	/** polozka menu smazani polozky */
	@FXML
	private MenuItem removeItemMI;
	
	/** nazev polozky */
	@FXML
	private TextField keyTF;
	
	/** hodnota polozky */
	@FXML
	private AnchorPane valuePane;
	
	/** polozka */
	private Item item;
	
	/** nadrazena tabulka */
	private Table table;
	
	/** posluchac zmen nazvu */
	private final ChangeListener<String> keyListener = (observable, oldValue, newValue) -> {
		if(newValue != null) {
			if(item != null) {
				item.setName(AppData.getLanguage(), newValue);
			}
		}
	};
	
	/**
	 * Metoda spoustejici se automaticky po nacteni FXML
	 */
	@FXML
	private void initialize() {
		removeObservers();
		editItemMI.setText(Messages.getText("editItem"));
		removeItemMI.setText(Messages.getText("deleteItem"));
		image = new ImageView(IconType.DATA_NULL_20.get());
		image.setFitHeight(16D);
		image.setFitWidth(16D);
		itemMenuButton.setGraphic(image);
		itemMenuButton.setText(null);
		keyTF.setText("");
		if(item != null) {
			keyTF.setText(item.getName(AppData.getLanguage()));
			initializeValueTF(item);
			addObservers();
		}
	}

	/**
	 * Nastavi textove pole hodnoty dle datového typu
	 * @param item polozka
	 */
	private void initializeValueTF(Item item) {
		if(item != null) {
			valuePane.getChildren().clear();
			if(item.getType().equals(ItemType.INTEGER)) {
				ItemInteger itemInteger = (ItemInteger) item;
				image.setImage(IconType.DATA_INT_20.get());
				TextField valueTF = new TextField();
				valuePane.getChildren().add(valueTF);
				AnchorPane.setTopAnchor(valueTF, 0.0);
				AnchorPane.setRightAnchor(valueTF, 0.0);
				AnchorPane.setLeftAnchor(valueTF, 0.0);
				AnchorPane.setBottomAnchor(valueTF, 0.0);
				valueTF.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #000000;");
				valueTF.setText(String.valueOf(itemInteger.getValue()));
				valueTF.textProperty().addListener((observable, oldValue, newValue) -> {
					boolean ok = IntegerEditor.quickChangeOfValue(itemInteger, valueTF.getText());
					if(!ok) {
						valueTF.setStyle("-fx-background-color: #E74C3C; -fx-border-color: #C0392B;");;
					} else {
						valueTF.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #000000;");
					}
					});
			} else if(item.getType().equals(ItemType.FLOAT)) {
				ItemFloat itemFloat = (ItemFloat) item;
				image.setImage(IconType.DATA_FLOAT_20.get());
				TextField valueTF = new TextField();
				valuePane.getChildren().add(valueTF);
				AnchorPane.setTopAnchor(valueTF, 0.0);
				AnchorPane.setRightAnchor(valueTF, 0.0);
				AnchorPane.setLeftAnchor(valueTF, 0.0);
				AnchorPane.setBottomAnchor(valueTF, 0.0);
				valueTF.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #000000;");
				valueTF.setText(String.valueOf(itemFloat.getValue()));
				valueTF.textProperty().addListener((observable, oldValue, newValue) -> {
					boolean ok = FloatEditor.quickChangeOfValue(itemFloat, valueTF.getText());
					if(!ok) {
						valueTF.setStyle("-fx-background-color: #E74C3C; -fx-border-color: #C0392B;");;
					} else {
						valueTF.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #000000;");
					}
					});
			} else if(item.getType().equals(ItemType.DOUBLE)) {
				ItemDouble itemDouble = (ItemDouble) item;
				image.setImage(IconType.DATA_DOUBLE_20.get());
				TextField valueTF = new TextField();
				valuePane.getChildren().add(valueTF);
				AnchorPane.setTopAnchor(valueTF, 0.0);
				AnchorPane.setRightAnchor(valueTF, 0.0);
				AnchorPane.setLeftAnchor(valueTF, 0.0);
				AnchorPane.setBottomAnchor(valueTF, 0.0);
				valueTF.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #000000;");
				valueTF.setText(String.valueOf(itemDouble.getValue()));
				valueTF.textProperty().addListener((observable, oldValue, newValue) -> {
					boolean ok = DoubleEditor.quickChangeOfValue(itemDouble, valueTF.getText());
					if(!ok) {
						valueTF.setStyle("-fx-background-color: #E74C3C; -fx-border-color: #C0392B;");;
					} else {
						valueTF.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #000000;");
					}
					});
			} else if(item.getType().equals(ItemType.ENUM)) {
				ItemEnum itemEnum = (ItemEnum) item;
				image.setImage(IconType.DATA_ENUM_20.get());
				ChoiceBox<EnumItem> valueCB = new ChoiceBox<>(itemEnum.enumProperty().get().getItems());
				valueCB.getSelectionModel().select(itemEnum.getSelected());
				valuePane.getChildren().add(valueCB);
				AnchorPane.setTopAnchor(valueCB, 0.0);
				AnchorPane.setRightAnchor(valueCB, 0.0);
				AnchorPane.setLeftAnchor(valueCB, 0.0);
				AnchorPane.setBottomAnchor(valueCB, 0.0);
				valueCB.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #000000;");
				valueCB.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
					itemEnum.selectItem(newValue);
					});
			} else if(item.getType().equals(ItemType.STRING)) {
				ItemString itemString = (ItemString) item;
				image.setImage(IconType.DATA_STRING_20.get());
				TextField valueTF = new TextField();
				valuePane.getChildren().add(valueTF);
				AnchorPane.setTopAnchor(valueTF, 0.0);
				AnchorPane.setRightAnchor(valueTF, 0.0);
				AnchorPane.setLeftAnchor(valueTF, 0.0);
				AnchorPane.setBottomAnchor(valueTF, 0.0);
				valueTF.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #000000;");
				valueTF.setText(String.valueOf(itemString.getValue()));
				valueTF.textProperty().addListener((observable, oldValue, newValue) -> {
					boolean ok = StringEditor.quickChangeOfValue(itemString, valueTF.getText());
					if(!ok) {
						valueTF.setStyle("-fx-background-color: #E74C3C; -fx-border-color: #C0392B;");;
					} else {
						valueTF.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #000000;");
					}
					});
			} else if(item.getType().equals(ItemType.DATE)) {
				ItemDate itemDate = (ItemDate) item;
				image.setImage(IconType.DATA_DATE_20.get());
				TextField valueTF = new TextField();
				valuePane.getChildren().add(valueTF);
				AnchorPane.setTopAnchor(valueTF, 0.0);
				AnchorPane.setRightAnchor(valueTF, 0.0);
				AnchorPane.setLeftAnchor(valueTF, 0.0);
				AnchorPane.setBottomAnchor(valueTF, 0.0);
				valueTF.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #000000;");
				valueTF.setText(String.valueOf(itemDate.getDate().toString()));
				valueTF.textProperty().addListener((observable, oldValue, newValue) -> {
					boolean ok = DateEditor.quickChangeOfValue(itemDate, valueTF.getText());
					if(!ok) {
						valueTF.setStyle("-fx-background-color: #E74C3C; -fx-border-color: #C0392B;");;
					} else {
						valueTF.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #000000;");
					}
					});
			} else if(item.getType().equals(ItemType.DATETIME)) {
				ItemDateTime itemDateTime = (ItemDateTime) item;
				image.setImage(IconType.DATA_DATETIME_20.get());
				TextField valueTF = new TextField();
				valuePane.getChildren().add(valueTF);
				AnchorPane.setTopAnchor(valueTF, 0.0);
				AnchorPane.setRightAnchor(valueTF, 0.0);
				AnchorPane.setLeftAnchor(valueTF, 0.0);
				AnchorPane.setBottomAnchor(valueTF, 0.0);
				valueTF.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #000000;");
				valueTF.setText(String.valueOf(itemDateTime.getDateTime().toString()));
				valueTF.textProperty().addListener((observable, oldValue, newValue) -> {
					boolean ok = DateTimeEditor.quickChangeOfValue(itemDateTime, valueTF.getText());
					if(!ok) {
						valueTF.setStyle("-fx-background-color: #E74C3C; -fx-border-color: #C0392B;");;
					} else {
						valueTF.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #000000;");
					}
					});	
			} else if(item.getType().equals(ItemType.TIME)) {
				ItemTime itemTime = (ItemTime) item;
				image.setImage(IconType.DATA_TIME_20.get());
				TextField valueTF = new TextField();
				valuePane.getChildren().add(valueTF);
				AnchorPane.setTopAnchor(valueTF, 0.0);
				AnchorPane.setRightAnchor(valueTF, 0.0);
				AnchorPane.setLeftAnchor(valueTF, 0.0);
				AnchorPane.setBottomAnchor(valueTF, 0.0);
				valueTF.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #000000;");
				valueTF.setText(String.valueOf(itemTime.getTime().toString()));
				valueTF.textProperty().addListener((observable, oldValue, newValue) -> {
					boolean ok = TimeEditor.quickChangeOfValue(itemTime, valueTF.getText());
					if(!ok) {
						valueTF.setStyle("-fx-background-color: #E74C3C; -fx-border-color: #C0392B;");;
					} else {
						valueTF.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #000000;");
					}
					});
			} else if(item.getType().equals(ItemType.BIT)) {
				ItemBit itemBit = (ItemBit) item;
				image.setImage(IconType.DATA_BIT_20.get());
				TextField valueTF = new TextField();
				valuePane.getChildren().add(valueTF);
				AnchorPane.setTopAnchor(valueTF, 0.0);
				AnchorPane.setRightAnchor(valueTF, 0.0);
				AnchorPane.setLeftAnchor(valueTF, 0.0);
				AnchorPane.setBottomAnchor(valueTF, 0.0);
				valueTF.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #000000;");
				valueTF.setText(itemBit.getValue().equals(true) ? "1" : "0");
				valueTF.textProperty().addListener((observable, oldValue, newValue) -> {
					boolean ok = BitEditor.quickChangeOfValue(itemBit, valueTF.getText());
					if(!ok) {
						valueTF.setStyle("-fx-background-color: #E74C3C; -fx-border-color: #C0392B;");;
					} else {
						valueTF.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #000000;");
					}
					});
			}
		}
	}	
	
	/**
	 * Prida posluchace
	 */
	private void addObservers() {
		keyTF.textProperty().addListener(keyListener);
	}
	
	/**
	 * Odstrani posluchace
	 */
	private void removeObservers() {
		keyTF.textProperty().removeListener(keyListener);
	}
	
	/**
	 * Akce editovani polozky
	 */
	@FXML
	private void handleEditItem() {
		if(this.item != null) {
			try {
				FXMLLoader loader = new FXMLLoader();
				loader.setLocation(Main.class.getResource("view/item/editor/ItemEditor.fxml"));
				AnchorPane anchorPane = (AnchorPane) loader.load();
				
				// Vytvoreni Stage.
				Stage stage = new Stage();
				stage.setTitle(Messages.getText("itemEditor"));
				stage.initModality(Modality.WINDOW_MODAL);
				stage.setResizable(false);
		        stage.initOwner(Main.mainInstance.getPrimaryStage());
		        Scene scene = new Scene(anchorPane);
		        stage.setScene(scene);
				
				ItemEditor controller = loader.getController();
				AnchorPane.setTopAnchor(anchorPane, 0.0);
				AnchorPane.setRightAnchor(anchorPane, 0.0);
				AnchorPane.setLeftAnchor(anchorPane, 0.0);
				AnchorPane.setBottomAnchor(anchorPane, 0.0);
				
				controller.setStage(stage);
				controller.setItem(item);

		        // Zobrazi dialog a ceka na zavreni
		        stage.showAndWait();
				
		    	if (controller.isOkClicked()) {
		    		// znovu provede inicializaci
		    		initialize();
		        }
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}
	
	/**
	 * Akce smazani polozky
	 */
	@FXML
	private void handleRemoveItem() {
		if(this.table != null && this.item != null) {
			if(!this.table.getItems().isEmpty() && this.table.getItems().contains(this.item)) {
				this.table.getItems().remove(this.item);
				this.item = null;
				this.table = null;
			}
		}
	}
	
	/**
	 * Vrati polozku
	 * @return polozka
	 */
	public Item getItem() {
		return item;
	}

	/**
	 * Nastavi polozku
	 * @param item polozka
	 */
	public void setItem(Item item) {
		this.item = item;
		// znovu provede inicializaci
		initialize();
	}

	/**
	 * Vrati nadrazenou tabulku
	 * @return tabulka
	 */
	public Table getTable() {
		return table;
	}

	/**
	 * Nastavi nadrazenou tabulku
	 * @param table tabulka
	 */
	public void setTable(Table table) {
		this.table = table;
	}
	
}
