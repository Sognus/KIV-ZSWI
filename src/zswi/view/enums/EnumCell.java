package zswi.view.enums;

import java.util.Optional;

import javafx.collections.ListChangeListener;
import javafx.geometry.HPos;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.MenuItem;
import javafx.scene.image.ImageView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import zswi.AppData;
import zswi.model.enums.Enum;
import zswi.util.localization.Messages;
import zswi.view.IconType;
import zswi.view.dialog.EnumIDDialog;

/**
 * Bunka pro ciselnik
 *
 */
public class EnumCell extends ListCell<Enum> {

	private GridPane gridPane = new GridPane();
	private Label idLabel = new Label("");
	private Label nameLabel = new Label("");
	private Label sizeLabel = new Label("");
	private Text exportText = new Text("");

	private ContextMenu contextMenu = new ContextMenu();

	/** polozka ciselniku */
	private Enum currentEnum;

	public EnumCell() {
		super();
		ColumnConstraints col1 = new ColumnConstraints();
		col1.setPercentWidth(50);
		ColumnConstraints col2 = new ColumnConstraints();
		col2.setPercentWidth(25);
		ColumnConstraints col3 = new ColumnConstraints();
		col3.setPercentWidth(25);
		gridPane.getColumnConstraints().addAll(col1, col2, col3);
		GridPane.setConstraints(idLabel, 0, 0, 1, 1); // column, row, c span, r span
		GridPane.setConstraints(nameLabel, 0, 1, 2, 1);
		GridPane.setConstraints(sizeLabel, 1, 0, 2, 1);
		GridPane.setHalignment(sizeLabel, HPos.RIGHT);
		GridPane.setConstraints(exportText, 0, 2, 2, 1);
		gridPane.setMaxWidth(Double.POSITIVE_INFINITY);
		gridPane.getChildren().addAll(idLabel, nameLabel, sizeLabel, exportText);
	}

	@Override
	protected void updateItem(Enum item, boolean empty) {
		super.updateItem(item, empty);
		setText(null); // Vymazani textu v objektu predka
		if (empty) {
			currentEnum = null;
			setGraphic(null);
		} else {
			currentEnum = item;
			this.nameLabel.setText(item.getName());
			this.nameLabel.setStyle("-fx-font-weight: bold;");
			init();
			setGraphic(gridPane);
			selectionObserver();
			sizeObserver();

			initContextMenu();

			setContextMenu(contextMenu);
		}
	}

	/**
	 * Inicializace
	 */
	private void init() {
		setIdLabel();
		setSizeLabel();
		setExportText();
	}

	/**
	 * Inicializace kontextoveho menu
	 */
	private void initContextMenu() {
		contextMenu.getItems().clear();
		contextMenu.getItems().add(getExportCheckMenuItem());
		contextMenu.getItems().add(getIDChangekMenuItem());
	}

	/**
	 * Zaskrtavaci polozka menu exortu
	 * @return vrati zasktacaci polozku menu
	 */
	private CheckMenuItem getExportCheckMenuItem() {
		CheckMenuItem menuItem = new CheckMenuItem(Messages.getText("exportToProjectFile"));
		menuItem.setSelected(isExported());
		menuItem.setOnAction(action -> handleExport());
		return menuItem;
	}

	/**
	 * Polozka menu zmeny ID
	 * @return vrati polozku menu
	 */
	private MenuItem getIDChangekMenuItem() {
		MenuItem menuItem = new MenuItem(Messages.getText("enumID"));
		menuItem.setOnAction(action -> handleChangeID());
		return menuItem;
	}
	
	/**
	 * Nastaveni textu upozornujici na exportovani ciselniku
	 */
	private void setExportText() {
		if (isExported()) {
			this.exportText.setText(Messages.getText("used"));
			if (isSelected()) {
				this.exportText
						.setStyle("-fx-font: 13px Tahoma;-fx-fill: #FFFFFF;-fx-stroke: #FFFFFF;-fx-stroke-width: 1.0;");
			} else {
				this.exportText
						.setStyle("-fx-font: 13px Tahoma;-fx-fill: #E67E22;-fx-stroke: #D35400;-fx-stroke-width: 1.0;");
			}
		} else {
			this.exportText.setText(Messages.getText("unused"));
			if (isSelected()) {
				this.exportText
						.setStyle("-fx-font: 13px Tahoma;-fx-fill: #FFFFFF;-fx-stroke: #FFFFFF;-fx-stroke-width: 1.0;");
			} else {
				this.exportText
						.setStyle("-fx-font: 13px Tahoma;-fx-fill: #E74C3C;-fx-stroke: #C0392B;-fx-stroke-width: 1.0;");
			}
		}
	}

	/**
	 * Nastaveni stitku id ciselniku
	 */
	private void setIdLabel() {
		if (currentEnum != null) {
			this.idLabel.setText("ID: " + String.valueOf(currentEnum.getID()));
		}
	}
	
	/**
	 * Nastaveni stitku velikosti ciselniku
	 */
	private void setSizeLabel() {
		if (currentEnum != null) {
			this.sizeLabel.setText(Messages.getText("items") + ": " + String.valueOf(currentEnum.getItems().size()));
		}
	}

	/**
	 * Pozorovatel vyberu polozky
	 */
	private void selectionObserver() {
		selectedProperty().addListener((observable, oldValue, newValue) -> {
			setExportText();
		});
	}

	/**
	 * Pozorovatel velikosti seznamu
	 */
	@SuppressWarnings({ "rawtypes", "unchecked" })
	private void sizeObserver() {
		this.currentEnum.getItems().addListener((ListChangeListener) (change -> {
			setSizeLabel();
		}));
	}

	/**
	 * Vrati, zdali bude ciselnik exportovan
	 * 
	 * @return kdyz true, tak ciselnik bude exportovat
	 */
	protected boolean isExported() {
		if (this.currentEnum != null) {
			if (AppData.getProject() != null && AppData.getProject().getEnums().contains(currentEnum)) {
				return true;
			}
		}
		return false;
	}
	
	/**
	 * Akce zmenit ID
	 */
	private void handleChangeID() {
	    Optional<Long> result = showEnumIDDialog();
	    long longValue = result.isPresent() ? result.get() : -1L;
	    if(longValue != -1) {
	    	currentEnum.setID(longValue);;
	    	};
		init();
	}
	
	/**
	 * Akce exportovat
	 */
	private void handleExport() {
		if (isExported()) {
			AppData.getProject().getEnums().remove(currentEnum);
		} else {
			AppData.getProject().getEnums().add(currentEnum);
		}
		init();
	}
	
	/**
	 * Zobrazi dialog pro id
	 * @return zadane id
	 */
	private Optional<Long> showEnumIDDialog() {
		EnumIDDialog idDialog = new EnumIDDialog();
		ImageView idImage = new ImageView(IconType.EDIT_64.get());
		Stage idStage = (Stage) idDialog.getDialogPane().getScene().getWindow();
		idImage.setFitHeight(64);
		idImage.setFitWidth(64);
		idDialog.setTitle(Messages.getText("enumID"));
		idDialog.setHeaderText(Messages.getText("insertEnumIDText"));
		idDialog.setGraphic(idImage);
		idDialog.setPromptText(Messages.getText("enumID"));
		idDialog.setEnumID(currentEnum.getID());
		idStage.getIcons().add(IconType.EDIT_64.get());
	    Optional<Long> result = idDialog.showAndWait();
	    return result;
	}
}
