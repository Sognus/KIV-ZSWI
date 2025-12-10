package zswi.view.table;

import java.io.IOException;

import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import zswi.AppData;
import zswi.Main;
import zswi.model.Panel;
import zswi.model.Table;
import zswi.model.item.Item;
import zswi.util.localization.Messages;
import zswi.view.IconType;
import zswi.view.item.ItemOverview;
import zswi.view.item.editor.ItemEditor;

/**
 * Prehled tabulek
 */
public class TableOverview {

	/** obrazek tlacitka */
	private ImageView image;
	
	/** stitek nazvu */
	@FXML
	private Label nameLabel;
	
	/** panel nazvu */
	@FXML
	private StackPane nameStackPane;
	
	/** textove pole nazvu */
	@FXML
	private TextField nameTextField;
	
	/** panel polozek */
	@FXML
	private VBox itemsVBox;

	/** tlacitko editace tabulky */
	@FXML
	private MenuButton editTableButton;
	
	/** tlacitko smazani tabulky */
	@FXML
	private MenuItem removeTableMI;
	
	/** tlacitko pridani polozky */
	@FXML
	private MenuItem addItemMI;
	
	/** tabulka */
	private Table table;
	
	/** nadrazeny panel */
	private Panel panel;
	
	/**
	 * Metoda spoustejici se automaticky po nacteni FXML
	 */
	@FXML
	private void initialize() {
		removeTableMI.setText(Messages.getText("deleteTable"));
		addItemMI.setText(Messages.getText("addItem"));
		editTableButton.setGraphic(null);
		editTableButton.setText(null);
		if(table != null) {
			image = new ImageView(IconType.PENCIL_BLUE_32.get());
			image.setFitHeight(16D);
			image.setFitWidth(16D);
			editTableButton.setGraphic(image);
			initializeItems();
			initializeNameStack();
		}
	}
	
	/**
	 * Inicializace panelu nazvu
	 */
	private void initializeNameStack() {
		nameTextField.setText(table.getName(AppData.getLanguage()));
		nameLabel.setText(table.getName(AppData.getLanguage()));
		nameTextField.setVisible(false);
		nameLabel.setVisible(true);
		nameStackPane.setOnMouseClicked(mouseEvent -> {
			if(mouseEvent.getButton().equals(MouseButton.PRIMARY)){
	            if(mouseEvent.getClickCount() == 2){
	            	SwitchVisibilityOfNameElements();
	            }
	        }
		});
		nameTextField.setOnKeyPressed(keyEvent -> {
			if(nameTextField.isVisible()) {
				if(keyEvent.getCode().equals(KeyCode.ENTER)) {
					table.setName(AppData.getLanguage(), nameTextField.getText());
					SwitchVisibilityOfNameElements();	
				}
				if(keyEvent.getCode().equals(KeyCode.ESCAPE)) {
					SwitchVisibilityOfNameElements();	
				}
			}
		});
	}
	
	/**
	 * Inicializace zobrazeni polozek
	 */
	private void initializeItems() {
		// smaze jiz nactene polozky
		itemsVBox.getChildren().clear();
		// provede opetovne nacteni
		if(table != null) {
			for(Item item : table.getItems()) {
				showItemContent(table, item);
			}
		}
	}
	
	/**
	 * Prohozeni viditelnosti stiku nazvu a textoveho pole nazvu
	 */
	private void SwitchVisibilityOfNameElements() {
    	nameTextField.setVisible(!nameTextField.isVisible());
    	nameLabel.setVisible(!nameTextField.isVisible());
		nameTextField.setText(table.getName(AppData.getLanguage()));
		nameLabel.setText(table.getName(AppData.getLanguage()));
	}
	
	/**
	 * Posluchac zmen seznamu polozek
	 */
	private void observeItemsList() {
		table.getItems().addListener((ListChangeListener<? super Item>)(change -> {
			initializeItems();
		}));
	}
	
	/**
	 * Zobrazeni podrobnosti zvolene polozky
	 * @param table tabulka
	 * @param item polozka
	 */
	private void showItemContent(Table table, Item item) {
		try {
			FXMLLoader loader = new FXMLLoader();
			loader.setLocation(Main.class.getResource("view/item/ItemOverview.fxml"));
			AnchorPane anchorPane = (AnchorPane) loader.load();
			ItemOverview controller = loader.getController();
			AnchorPane.setTopAnchor(anchorPane, 0.0);
			AnchorPane.setRightAnchor(anchorPane, 0.0);
			AnchorPane.setLeftAnchor(anchorPane, 0.0);
			AnchorPane.setBottomAnchor(anchorPane, 0.0);
			controller.setItem(item);
			controller.setTable(table);
			itemsVBox.getChildren().add(anchorPane);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Akce pridani polozky
	 */
	@FXML
	private void handleAddItem() {
		if(table != null) {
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
				
		        // Zobrazi dialog a ceka na zavreni
		        stage.showAndWait();
				
		    	if (controller.isOkClicked()) {
		    		Item item = controller.getItem();
		    		if(item != null) {
		    			this.table.getItems().add(item);
						// znovu provede inicializaci
						initialize();
		    		}
		        }
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}
	
	/**
	 * Akce smazani tabulky
	 */
	@FXML
	private void handleRemoveTable() {
		if(this.panel != null) {
			if(!this.panel.getTables().isEmpty() && this.panel.getTables().contains(this.table)) {
				this.panel.getTables().remove(this.table);
				this.panel = null;
				this.table = null;
			}
		}
	}
	
	/**
	 * Vrati tabulku
	 * @return tabulka
	 */
	public Table getTable() {
		return table;
	}

	/**
	 * Nastavi tabulku
	 * @param table tabulka
	 */
	public void setTable(Table table) {
		this.table = table;
		// znovu provede inicializaci
		initialize();
		// sledovani zmen seznamu
		observeItemsList();
	}

	/**
	 * Vrati nadrazeny panel
	 * @return nadrazeny panel
	 */
	public Panel getPanel() {
		return panel;
	}

	/**
	 * Nastavy nadrazeny panel
	 * @param panel nadrazeny panel
	 */
	public void setPanel(Panel panel) {
		this.panel = panel;
	}
	
}
