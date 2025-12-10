package zswi.view.enums;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import zswi.AppData;
import zswi.model.enums.Enum;
import zswi.model.enums.EnumItem;
import zswi.util.conflict.EnumConflict;
import zswi.util.localization.Messages;
import zswi.view.IconType;

/**
 * Prehled ciselniku
 *
 */
public class EnumsOverview {

	/** tlacitka */
	@FXML
	private Button newButton, addButton, hexButton;

	/** textova pole */
	@FXML
	private TextField nameTextField;

	/** panely */
	@FXML
	private AnchorPane namePane;

	/** stitky */
	@FXML
	private Label nameLabel, enumsLabel;

	/** vboxy */
	@FXML
	private VBox detailsVBox;

	/** seznamy */
	@FXML
	private ListView<Enum> enumList;

	/** tabulky */
	@FXML
	private TableView<EnumItem> itemsTable;

	@FXML
	private TableColumn<EnumItem, Long> idColumn;

	@FXML
	private TableColumn<EnumItem, EnumItem> nameColumn;

	@FXML
	private TableColumn<EnumItem, EnumItem> valueColumn;

	@FXML
	private TableColumn<EnumItem, EnumItem> actionsColumn;

	/** vybrany ciselnik */
	private Enum selected;

	/** hexadecimalni zadavani hodnot */
	private boolean hexa = false;

	/**
	 * Metoda spoustejici se automaticky po nacteni FXML
	 */
	@FXML
	public void initialize() {
		enumsLabel.setText(Messages.getText("enums"));
		ImageView newImage = new ImageView(IconType.NEW_24.get());
		newImage.setFitHeight(16D);
		newImage.setFitWidth(16D);
		newButton.setGraphic(newImage);
		newButton.setText(null);
		ImageView addImage = new ImageView(IconType.NEW_24.get());
		addImage.setFitHeight(16D);
		addImage.setFitWidth(16D);
		addButton.setGraphic(addImage);
		addButton.setText(null);

		newButton.setOnAction(action -> addNewEnum());
		addButton.setOnAction(action -> addNewEnumItem());

		nameTextField.setVisible(false);

		initializeEnumList();
		initializeHexButton();
	}

	/**
	 * Inicializace panelu nazvu
	 */
	private void initializeNamePane() {
		nameTextField.setText(selected.getName());
		nameLabel.setText(selected.getName());
		nameTextField.setVisible(false);
		nameLabel.setVisible(true);
		namePane.setOnMouseClicked(mouseEvent -> {
			if (mouseEvent.getButton().equals(MouseButton.PRIMARY)) {
				if (mouseEvent.getClickCount() == 2) {
					SwitchVisibilityOfNameElements();
				}
			}
		});
		nameTextField.setOnKeyPressed(keyEvent -> {
			if (nameTextField.isVisible()) {
				if (keyEvent.getCode().equals(KeyCode.ENTER)) {
					selected.setName(nameTextField.getText());
					SwitchVisibilityOfNameElements();
				}
				if (keyEvent.getCode().equals(KeyCode.ESCAPE)) {
					SwitchVisibilityOfNameElements();
				}
			}
		});
	}

	/**
	 * Inicializace tlacitka pouzivane soustavy
	 */
	private void initializeHexButton() {
		ImageView decImage = new ImageView(IconType.DECIMAL_16.get());
		ImageView hexImage = new ImageView(IconType.HEXADECIMAL_16.get());
		hexButton.setGraphic(decImage);
		hexButton.setText(null);
		hexButton.setOnAction(action -> {
			if (hexa) {
				hexButton.setGraphic(decImage);
				hexa = false;
				if (selected != null) {
					initializeValueColumn();
					itemsTable.setItems(null);
					itemsTable.setItems(selected.getItems());
				}
			} else {
				hexButton.setGraphic(hexImage);
				hexa = true;
				if (selected != null) {
					initializeValueColumn();
					itemsTable.setItems(null);
					itemsTable.setItems(selected.getItems());
				}
			}
		});
	}

	/**
	 * Inicializace seznamu ciselniku
	 */
	public void initializeEnumList() {
		detailsVBox.setVisible(false);
		enumList.setItems(AppData.enums);
		enumList.setCellFactory(list -> {
			EnumCell cell = new EnumCell();
			return cell;
		});
		enumList.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
			if (newValue != null) {
				detailsVBox.setVisible(true);
				this.selected = newValue;
				itemsTable.setItems(this.selected.getItems());
				nameLabel.setText(this.selected.getName());
				initializeIdColumn();
				initializeNameColumn();
				initializeValueColumn();
				initializeActionsColumn();
				initializeNamePane();
			} else {
				detailsVBox.setVisible(false);
				this.selected = null;
				itemsTable.setItems(null);
			}
		});
	}

	/** Inicializace sloupce nazvu */
	@SuppressWarnings("unchecked")
	private void initializeNameColumn() {
		nameColumn.setText(Messages.getText("name"));
		nameColumn.setCellValueFactory(cellData -> cellData.getValue().enumItemProperty());
		nameColumn.setCellFactory(column -> {
			return new TableCell<EnumItem, EnumItem>() {
				@Override
				protected void updateItem(EnumItem item, boolean empty) {
					super.updateItem(item, empty);
					setAlignment(Pos.CENTER_LEFT);
					if (item == null || empty) {
						setText("");
						setGraphic(null);
					} else {
						setText(null);
						TextField valueTF = new TextField(item.getName());
						valueTF.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #000000;");
						valueTF.textProperty().addListener((observable, oldValue, newValue) -> {
							if (newValue != null && !newValue.isEmpty()) {
								item.setName(newValue);
							} else {
								valueTF.setStyle("-fx-background-color: #E74C3C; -fx-border-color: #C0392B;");
							}
						});
						setGraphic(valueTF);
					}
				}
			};
		});
	}

	/** Inicializace sloupce id */
	private void initializeIdColumn() {
		idColumn.setText(Messages.getText("id"));
		idColumn.setCellValueFactory(cellData -> cellData.getValue().idProperty().asObject());
		idColumn.setCellFactory(column -> {
			return new TableCell<EnumItem, Long>() {
				@Override
				protected void updateItem(Long item, boolean empty) {
					super.updateItem(item, empty);
					setAlignment(Pos.CENTER_RIGHT);
					if (item == null || empty) {
						setText("");
					} else {
						setText(String.valueOf(item));
					}
				}
			};
		});
	}

	/** Inicializace sloupce hodnoty */
	@SuppressWarnings("unchecked")
	private void initializeValueColumn() {
		valueColumn.setText(Messages.getText("value"));
		valueColumn.setCellValueFactory(cellData -> cellData.getValue().enumItemProperty());
		valueColumn.setCellFactory(column -> {
			return new TableCell<EnumItem, EnumItem>() {
				@Override
				protected void updateItem(EnumItem item, boolean empty) {
					super.updateItem(item, empty);
					setAlignment(Pos.CENTER_RIGHT);
					if (item == null || empty) {
						setText("");
						setGraphic(null);
					} else {
						setText(null);
						TextField valueTF = new TextField();
						if (hexa) {
							valueTF.setText(Integer.toHexString(item.getValue()).toUpperCase());
						} else {
							valueTF.setText(String.valueOf(item.getValue()));
						}
						valueTF.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #000000;");
						valueTF.textProperty().addListener((observable, oldValue, newValue) -> {
							if (newValue != null && !newValue.isEmpty()) {
								try {
									EnumItem enumItem = (EnumItem) getTableRow().getItem();
									boolean success = false;
									if (hexa) {
										success = enumItem.setValue(Integer.parseInt(newValue.trim(), 16));
									} else {
										success = enumItem.setValue(Integer.valueOf(newValue));
									}
									if (!success) {
										throw new Exception();
									} else {
										valueTF.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #000000;");
									}
								} catch (Exception e) {
									valueTF.setStyle("-fx-background-color: #E74C3C; -fx-border-color: #C0392B;");
								}
							} else {
								valueTF.setStyle("-fx-background-color: #E74C3C; -fx-border-color: #C0392B;");
							}
						});
						setGraphic(valueTF);
					}
				}
			};
		});
	}

	/** Inicializace sloupce akci */
	@SuppressWarnings("unchecked")
	private void initializeActionsColumn() {
		actionsColumn.setText(Messages.getText("actions"));
		actionsColumn.setCellValueFactory(cellData -> cellData.getValue().enumItemProperty());
		actionsColumn.setCellFactory(column -> {
			return new TableCell<EnumItem, EnumItem>() {
				@Override
				protected void updateItem(EnumItem item, boolean empty) {
					super.updateItem(item, empty);
					setAlignment(Pos.CENTER_RIGHT);
					if (item == null || empty) {
						setText("");
						setGraphic(null);
					} else {
						Button deleteButton = new Button("", new ImageView(IconType.DELETE_16.get()));
						deleteButton.setOnAction(delAction -> deleteNewEnumItem(item));
						setText(null);
						setGraphic(deleteButton);
					}
				}
			};
		});
	}

	/**
	 * Prohozeni viditelnosti stiku nazvu a textoveho pole nazvu
	 */
	private void SwitchVisibilityOfNameElements() {
		nameTextField.setVisible(!nameTextField.isVisible());
		nameLabel.setVisible(!nameTextField.isVisible());
		nameTextField.setText(selected.getName());
		nameLabel.setText(selected.getName());
		enumList.refresh();
	}

	/** Obsluha pridani ciselniku */
	public void addNewEnum() {
		Enum newEnum = new Enum();
		Long calculatedID = EnumConflict.getFreeID();
		if (calculatedID == null || calculatedID < 0) {
			// Ciselnik neexistuje nebo je zaporny
			calculatedID = new Long(-1);
		}
		newEnum.setID(calculatedID);
		AppData.enums.add(newEnum);
	}

	/** Obsluha pridani polozky ciselniku */
	public void addNewEnumItem() {
		if (selected != null) {
			EnumItem newEnumItem = new EnumItem();
			Long calculatedID = EnumConflict.getFreeItemID(selected);

			// Prvni polozka bude mít ID 0
			if (selected.getItems().size() == 0) {
				calculatedID = new Long(0);
			} else {
				if (calculatedID == null) {
					// Chybně spočítané číslo
					calculatedID = new Long(-1);
				}
			}
			// Nastaveni vypocteneho ID
			newEnumItem.setID(calculatedID);
			selected.getItems().add(newEnumItem);
		}
	}

	/** Obsluha smazani polozky ciselniku */
	public void deleteNewEnumItem(EnumItem item) {
		if (selected != null) {
			selected.getItems().remove(item);
		}
	}

}
