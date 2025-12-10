package zswi.view.item.editor;

import java.io.IOException;
import java.math.BigInteger;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import zswi.AppData;
import zswi.Main;
import zswi.model.enums.Enum;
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
import zswi.util.Addresses;
import zswi.util.GTranslator;
import zswi.util.conflict.EnumConflict;
import zswi.util.localization.Messages;

/**
 * Editor polozky
 * 


 */
public class ItemEditor implements EditorModule {

	/** docasna adresa */
	private BigInteger tempAddress;

	/** docasny nazev */
	private String tempName;

	/** docasny opravneni */
	private int tempPermissions;
	
	/** stage okna */
	private Stage stage;

	/** editovana polozka */
	private Item item;

	/** zvoleny modul pro editace datove struktury */
	private EditorModule module;

	/** stisknuto tlacitko OK */
	private boolean okClicked;

	/** stitek adresy */
	@FXML
	private Label addressLabel;

	/** textove pole adresy */
	@FXML
	private TextField addressTF;

	/** stitek nazvu */
	@FXML
	private Label nameLabel;

	/** textove pole nazvu polozky */
	@FXML
	private TextField nameTF;

	/** stitek datove struktury */
	@FXML
	private Label typeLabel;
	
	/** vyber datove struktury */
	@FXML
	private ChoiceBox<ItemType> typeCB;

	/** stitek opravneni */
	@FXML
	private Label permissionsLabel;
	
	/** vyber opravneni */
	@FXML
	private Spinner<EnumItem> permissionsCB;
	
	/** panel obsahu dle zvolene datove struktury */
	@FXML
	private AnchorPane contentPane;

	/** potvrzujici tlacitko */
	@FXML
	private Button okButton;

	/** stornovaci tlacitko */
	@FXML
	private Button closeButton;

	/**
	 * Konstruktor
	 */
	public ItemEditor() {
		this.item = new Item();
		this.okClicked = false;
		this.tempAddress = BigInteger.valueOf(0);
	}

	/**
	 * Metoda spoustejici se automaticky po nacteni FXML
	 */
	@FXML
	private void initialize() {
		okButton.setText(Messages.getText("create"));
		closeButton.setText(Messages.getText("close"));
		nameLabel.setText(Messages.getText("name") + ":");
		typeLabel.setText(Messages.getText("type") + ":");
		typeCB.setItems(ItemType.getDefaultList());
		addressLabel.setText(Messages.getText("address") + ":");
		addressTF.setText(tempAddress.toString());
		permissionsLabel.setText(Messages.getText("permissions") + ":");
		initializePermissionsCB();
		observeTypeCB();
		observeNameTextField();
		observeAddressTextField();
		nameTF.setText(GTranslator.translate("en", AppData.getLanguage(), Item.INIT_NAME));
		typeCB.getSelectionModel().select(ItemType.NONE);
	}

	/**
	 * Inicializace vyberu opravneni
	 */
	private void initializePermissionsCB() {
		// ziskani ciselniku opravneni
		//Enum permissionsEnum = AppData.enums.stream().filter(t -> (t.getID().longValue() == 0L)).findFirst().get();
		Enum permissionsEnum = EnumConflict.getEnumByID(0L);
		// nastaveni polozek
		ObservableList<EnumItem> availablePermissions = FXCollections.observableArrayList(permissionsEnum.getItems());
		SpinnerValueFactory<EnumItem> valueFactory = new SpinnerValueFactory.ListSpinnerValueFactory<EnumItem>(availablePermissions);
		permissionsCB.setValueFactory(valueFactory);
		permissionsCB.getValueFactory().setValue(availablePermissions.get(item.getPermissions()));
		permissionsCB.valueProperty().addListener((observable, oldValue, newValue) -> {
			tempPermissions = availablePermissions.indexOf(newValue);
		});
	}
	
	/**
	 * Inicializace panelu obsahu dle zvolene datove struktury
	 * 
	 * @param itemType
	 *            typ datove struktury
	 */
	private void initializeContentPane(ItemType itemType) {
		if (itemType != null) {
			switch (itemType) {
			case INTEGER:
				showIntegerEditor();
				break;
			case TIME:
				showTimeEditor();
				break;
			case DATE:
				showDateEditor();
				break;
			case DATETIME:
				showDateTimeEditor();
				break;
			case STRING:
				showStringEditor();
				break;
			case DOUBLE:
				showDoubleEditor();
				break;
			case FLOAT:
				showFloatEditor();
				break;
			case ENUM:
				showEnumEditor();
				break;
			case BIT:
				showBitEditor();
				break;
			default:
				contentPane.getChildren().clear();
			}
		} else {

		}
	}

	/** Kontrola adresy */
	private boolean addressCheck(String value) {
		boolean result = true;
		try {
			// pozadovana adresa
			BigInteger address = new BigInteger(value);
			this.tempAddress = address;
			// mapa adres v projektu
			Addresses addresses = new Addresses();
			addresses.analyzeProject(AppData.getProject());
			// aktualni polozka na dane adrese
			Item memItem = addresses.getItem(address);
			addressTF.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #000000;");
			if (address.compareTo(BigInteger.valueOf(0)) < 0) {
				addressTF.setStyle("-fx-background-color: #E74C3C; -fx-border-color: #C0392B;");
				result = false; // zaporna adresa
			} else if (this.item != null && memItem != null && !this.item.equals(memItem)) {
				addressTF.setStyle("-fx-background-color: #E67E22; -fx-border-color: #D35400;");
				result = false; // obsazena adresa
			}
		} catch (Exception e) {
			addressTF.setStyle("-fx-background-color: #E74C3C; -fx-border-color: #C0392B;");
			result = false; // neplatne cislo
		}
		return result;
	}

	/**
	 * Posluchac zmen nazvu datove struktury
	 */
	private void observeAddressTextField() {
		addressTF.textProperty().addListener((observable, oldValue, newValue) -> {
			if (newValue != null) {
				addressCheck(newValue);
			}
		});
	}

	/**
	 * Posluchac zmen vyberu datove struktury
	 */
	private void observeTypeCB() {
		typeCB.getSelectionModel().selectedItemProperty().addListener((obsevable, oldValue, newValue) -> {
			if (newValue != null) {
				if (newValue.equals(ItemType.INTEGER)) {
					if (this.item.getType() != ItemType.INTEGER) {
						this.item = new ItemInteger();
					}
				} else if (newValue.equals(ItemType.TIME)) {
					if (this.item.getType() != ItemType.TIME) {
						this.item = new ItemTime();
					}
				} else if (newValue.equals(ItemType.DATE)) {
					if (this.item.getType() != ItemType.DATE) {
						this.item = new ItemDate();
					}
				} else if (newValue.equals(ItemType.DATETIME)) {
					if (this.item.getType() != ItemType.DATETIME) {
						this.item = new ItemDateTime();
					}
				} else if (newValue.equals(ItemType.STRING)) {
					if (this.item.getType() != ItemType.STRING) {
						this.item = new ItemString();
					}
				} else if (newValue.equals(ItemType.DOUBLE)) {
					if (this.item.getType() != ItemType.DOUBLE) {
						this.item = new ItemDouble();
					}
				} else if (newValue.equals(ItemType.FLOAT)) {
					if (this.item.getType() != ItemType.FLOAT) {
						this.item = new ItemFloat();
					}
				} else if (newValue.equals(ItemType.ENUM)) {
					if (this.item.getType() != ItemType.ENUM) {
						this.item = new ItemEnum();
					}
				} else if (newValue.equals(ItemType.BIT)) {
					if (this.item.getType() != ItemType.BIT) {
						this.item = new ItemBit();
					}
				}
				contentPane.getChildren().clear();
				initializeContentPane(newValue);
			} else {
				contentPane.getChildren().clear();
				initializeContentPane(null);
			}
		});
	}

	/**
	 * Posluchac zmen nazvu datove struktury
	 */
	private void observeNameTextField() {
		nameTF.textProperty().addListener((observable, oldValue, newValue) -> {
			if (newValue != null) {
				this.tempName = newValue;
			}
		});
	}

	/**
	 * Zobrazeni podrobnosti zvolene polozky
	 */
	private void showEnumEditor() {
		try {
			FXMLLoader loader = new FXMLLoader();
			loader.setLocation(Main.class.getResource("view/item/editor/EnumEditor.fxml"));
			AnchorPane anchorPane = (AnchorPane) loader.load();
			EnumEditor controller = loader.getController();
			AnchorPane.setTopAnchor(anchorPane, 0.0);
			AnchorPane.setRightAnchor(anchorPane, 0.0);
			AnchorPane.setLeftAnchor(anchorPane, 0.0);
			AnchorPane.setBottomAnchor(anchorPane, 0.0);
			controller.setItem((ItemEnum) item);
			this.module = controller;
			contentPane.getChildren().add(anchorPane);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	/**
	 * Zobrazeni podrobnosti zvolene polozky
	 */
	private void showIntegerEditor() {
		try {
			FXMLLoader loader = new FXMLLoader();
			loader.setLocation(Main.class.getResource("view/item/editor/IntegerEditor.fxml"));
			AnchorPane anchorPane = (AnchorPane) loader.load();
			IntegerEditor controller = loader.getController();
			AnchorPane.setTopAnchor(anchorPane, 0.0);
			AnchorPane.setRightAnchor(anchorPane, 0.0);
			AnchorPane.setLeftAnchor(anchorPane, 0.0);
			AnchorPane.setBottomAnchor(anchorPane, 0.0);
			controller.setItem((ItemInteger) item);
			this.module = controller;
			contentPane.getChildren().add(anchorPane);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Zobrazeni podrobnosti zvolene polozky
	 */
	private void showBitEditor() {
		try {
			FXMLLoader loader = new FXMLLoader();
			loader.setLocation(Main.class.getResource("view/item/editor/BitEditor.fxml"));
			AnchorPane anchorPane = (AnchorPane) loader.load();
			BitEditor controller = loader.getController();
			AnchorPane.setTopAnchor(anchorPane, 0.0);
			AnchorPane.setRightAnchor(anchorPane, 0.0);
			AnchorPane.setLeftAnchor(anchorPane, 0.0);
			AnchorPane.setBottomAnchor(anchorPane, 0.0);
			controller.setItem((ItemBit) item);
			this.module = controller;
			contentPane.getChildren().add(anchorPane);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Zobrazeni podrobnosti zvolene polozky
	 */
	private void showDoubleEditor() {
		try {
			FXMLLoader loader = new FXMLLoader();
			loader.setLocation(Main.class.getResource("view/item/editor/DoubleEditor.fxml"));
			AnchorPane anchorPane = (AnchorPane) loader.load();
			DoubleEditor controller = loader.getController();
			AnchorPane.setTopAnchor(anchorPane, 0.0);
			AnchorPane.setRightAnchor(anchorPane, 0.0);
			AnchorPane.setLeftAnchor(anchorPane, 0.0);
			AnchorPane.setBottomAnchor(anchorPane, 0.0);
			controller.setItem((ItemDouble) item);
			this.module = controller;
			contentPane.getChildren().add(anchorPane);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Zobrazeni podrobnosti zvolene polozky
	 */
	private void showFloatEditor() {
		try {
			FXMLLoader loader = new FXMLLoader();
			loader.setLocation(Main.class.getResource("view/item/editor/FloatEditor.fxml"));
			AnchorPane anchorPane = (AnchorPane) loader.load();
			FloatEditor controller = loader.getController();
			AnchorPane.setTopAnchor(anchorPane, 0.0);
			AnchorPane.setRightAnchor(anchorPane, 0.0);
			AnchorPane.setLeftAnchor(anchorPane, 0.0);
			AnchorPane.setBottomAnchor(anchorPane, 0.0);
			controller.setItem((ItemFloat) item);
			this.module = controller;
			contentPane.getChildren().add(anchorPane);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Zobrazeni podrobnosti zvolene polozky
	 */
	private void showTimeEditor() {
		try {
			FXMLLoader loader = new FXMLLoader();
			loader.setLocation(Main.class.getResource("view/item/editor/TimeEditor.fxml"));
			AnchorPane anchorPane = (AnchorPane) loader.load();
			TimeEditor controller = loader.getController();
			AnchorPane.setTopAnchor(anchorPane, 0.0);
			AnchorPane.setRightAnchor(anchorPane, 0.0);
			AnchorPane.setLeftAnchor(anchorPane, 0.0);
			AnchorPane.setBottomAnchor(anchorPane, 0.0);
			controller.setItem((ItemTime) item);
			this.module = controller;
			contentPane.getChildren().add(anchorPane);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Zobrazeni podrobnosti zvolene polozky
	 */
	private void showDateEditor() {
		try {
			FXMLLoader loader = new FXMLLoader();
			loader.setLocation(Main.class.getResource("view/item/editor/DateEditor.fxml"));
			AnchorPane anchorPane = (AnchorPane) loader.load();
			DateEditor controller = loader.getController();
			AnchorPane.setTopAnchor(anchorPane, 0.0);
			AnchorPane.setRightAnchor(anchorPane, 0.0);
			AnchorPane.setLeftAnchor(anchorPane, 0.0);
			AnchorPane.setBottomAnchor(anchorPane, 0.0);
			controller.setItem((ItemDate) item);
			this.module = controller;
			contentPane.getChildren().add(anchorPane);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Zobrazeni podrobnosti zvolene polozky
	 */
	private void showDateTimeEditor() {
		try {
			FXMLLoader loader = new FXMLLoader();
			loader.setLocation(Main.class.getResource("view/item/editor/DateTimeEditor.fxml"));
			AnchorPane anchorPane = (AnchorPane) loader.load();
			DateTimeEditor controller = loader.getController();
			AnchorPane.setTopAnchor(anchorPane, 0.0);
			AnchorPane.setRightAnchor(anchorPane, 0.0);
			AnchorPane.setLeftAnchor(anchorPane, 0.0);
			AnchorPane.setBottomAnchor(anchorPane, 0.0);
			controller.setItem((ItemDateTime) item);
			this.module = controller;
			contentPane.getChildren().add(anchorPane);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	/**
	 * Zobrazeni podrobnosti zvolene polozky
	 */
	private void showStringEditor() {
		try {
			FXMLLoader loader = new FXMLLoader();
			loader.setLocation(Main.class.getResource("view/item/editor/StringEditor.fxml"));
			AnchorPane anchorPane = (AnchorPane) loader.load();
			StringEditor controller = loader.getController();
			AnchorPane.setTopAnchor(anchorPane, 0.0);
			AnchorPane.setRightAnchor(anchorPane, 0.0);
			AnchorPane.setLeftAnchor(anchorPane, 0.0);
			AnchorPane.setBottomAnchor(anchorPane, 0.0);
			controller.setItem((ItemString) item);
			this.module = controller;
			contentPane.getChildren().add(anchorPane);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Zavreni okna
	 */
	@FXML
	private void handleClose() {
		stage.close();
	}

	/**
	 * Ulozeni zmen
	 */
	@FXML
	private void handleOK() {
		if (module != null) {
			if (module.isSavePossible()) {
				if (isSavePossible()) {
					this.okClicked = true;
					save();
					handleClose();
				}
			}
		}
	}

	/**
	 * Nastavi adresu polozk
	 * 
	 * @param address
	 *            adresa polozky
	 */
	private void setAddressInEditor(BigInteger address) {
		if (address != null) {
			this.tempAddress = address;
			this.addressTF.setText(address.toString());
		}
	}

	/**
	 * Nastavi nazev polozky
	 * 
	 * @param nazev
	 *            polozky
	 */
	private void setNameInEditor(String name) {
		if (name != null) {
			this.tempName = name;
			this.nameTF.setText(name);
		}
	}

	/**
	 * Nastavi typ polozky
	 * 
	 * @param type
	 *            typ polozky
	 * @param lock
	 *            zamek (zamceni zmeny typu)
	 */
	private void setTypeInEditor(ItemType type, boolean lock) {
		if (type != null) {
			typeCB.getSelectionModel().select(type);
			if (lock) {
				typeCB.setDisable(true);
			}
		}
	}

	/**
	 * Vrati polozku datove struktury
	 * 
	 * @return polozka
	 */
	public Item getItem() {
		return item;
	}

	/**
	 * Nastavi polozku datove struktury
	 * 
	 * @param item
	 *            polozka
	 */
	public void setItem(Item item) {
		if (item != null) {
			this.item = item;
			setAddressInEditor(item.getAddress());
			setNameInEditor(item.getName(AppData.getLanguage()));
			setTypeInEditor(item.getType(), true);
			okButton.setText(Messages.getText("save"));
			initializePermissionsCB();
		}
	}

	/**
	 * Vrati stage okna editoru
	 * 
	 * @return stage okna editoru
	 */
	public Stage getStage() {
		return stage;
	}

	/**
	 * Nastavi stage okna editoru
	 * 
	 * @param stage
	 *            okna editoru
	 */
	public void setStage(Stage stage) {
		this.stage = stage;
	}

	/**
	 * Vrati, zdali bylo stisknuto tlacitko OK
	 * 
	 * @return stisknuto tlacitko OK
	 */
	public boolean isOkClicked() {
		return okClicked;
	}

	@Override
	public boolean isSavePossible() {
		if (tempName != null && !tempName.isEmpty()) {
			if (addressCheck(tempAddress.toString())) {
				return true;
			}
		}
		return false;
	}

	@Override
	public void save() {
		module.save();
		item.setName(AppData.getLanguage(), tempName);
		item.setPermissions(tempPermissions);
		item.setAddress(tempAddress);
	}

}
