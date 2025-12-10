package zswi.view.panel;

import java.io.IOException;

import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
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
import zswi.AppData;
import zswi.Main;
import zswi.model.Panel;
import zswi.model.Table;
import zswi.model.Window;
import zswi.util.GTranslator;
import zswi.util.localization.Messages;
import zswi.view.IconType;
import zswi.view.table.TableOverview;

/**
 * Zobrazeni panelu
 */
public class PanelOverview {

	/** obrazek tlacitka */
	private ImageView image;
	
	/** zobrazujici se, kdyz neexistuje panel okna */
	@FXML
	private VBox noPanelVBox;
	
	/** zobrazujici se, kdyz existuje panel okna */
	@FXML
	private VBox panelOverviewVBox;
	
	/** panel tabulek */
	@FXML
	private VBox tablesVBox;
	
	/** tlacitko editace panelu */
	@FXML
	private MenuButton editPanelButton;
	
	/** polozka menu pridani tabulky */
	@FXML
	private MenuItem addTableMI;
	
	/** polozka menu smazani panelu */
	@FXML
	private MenuItem removePanelMI;
	
	/** stitek nazvu pohledu */
	@FXML
	private Label nameLabel;
	
	/** panel nazvu pohledu */
	@FXML
	private StackPane nameStackPane;
	
	/** textove pole nazvu pohledu */
	@FXML
	private TextField nameTextField;
	
	/** pohled */
	private Window window;
	
	/** tlacitko pridani panelu */
	@FXML
	private Button addPanelButton;
	
	/**
	 * Metoda spoustejici se automaticky po nacteni FXML
	 */
	@FXML
	private void initialize() {
		addPanelButton.setText(Messages.getText("addPanel"));
		addTableMI.setText(Messages.getText("addTable"));
		removePanelMI.setText(Messages.getText("deletePanel"));
		image = new ImageView(IconType.PENCIL_CELLO_32.get());
		image.setFitHeight(16D);
		image.setFitWidth(16D);
		editPanelButton.setGraphic(image);
		editPanelButton.setText(null);
		if(window != null ) {
			initializeNameStack();
			if(window.getPanels().isEmpty()) {
				panelOverviewVBox.setVisible(false);
				noPanelVBox.setVisible(true);
			} else {
				noPanelVBox.setVisible(false);
				panelOverviewVBox.setVisible(true);
				initializePanels();
			}
		}
	}

	/**
	 * Inicializace panelu nazvu
	 */
	private void initializeNameStack() {
		nameTextField.setText(window.getName(AppData.getLanguage()));
		nameLabel.setText(window.getName(AppData.getLanguage()));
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
					changeNameOfWindow(nameTextField.getText());
					SwitchVisibilityOfNameElements();	
				}
				if(keyEvent.getCode().equals(KeyCode.ESCAPE)) {
					SwitchVisibilityOfNameElements();	
				}
			}
		});
	}
	
	/**
	 * Inicializace zobrazeni panelu
	 */
	private void initializePanels() {
		// provede opetovne nacteni
		if(window != null && !window.getPanels().isEmpty()) {
			Panel panel = window.getPanels().get(0);
			observeTablesList(panel);
			initializeTables(panel);
		}
	}
	
	/**
	 * Inicializace zobrazeni tabulek
	 * @param panel nadrazeny panel
	 */
	private void initializeTables(Panel panel) {
		// smaze jiz nactene tabulky
		tablesVBox.getChildren().clear();
		// zobrazi tabulky
		if(panel != null) {
			for(Table table : panel.getTables()) {
				showTableContent(panel, table);
			}
		}
	}
	
	/**
	 * Prohozeni viditelnosti stiku nazvu a textoveho pole nazvu
	 */
	private void SwitchVisibilityOfNameElements() {
    	nameTextField.setVisible(!nameTextField.isVisible());
    	nameLabel.setVisible(!nameTextField.isVisible());
		nameTextField.setText(window.getName(AppData.getLanguage()));
		nameLabel.setText(window.getName(AppData.getLanguage()));
	}
	
	/**
	 * Zmena nazvu pohledu
	 * @param newName novy nazev
	 */
	private void changeNameOfWindow(String newName) {
		if(window != null) {
			// zjisti, zdali se jedna o korenove okno projektu
			if(AppData.project != null && AppData.project.getValue().getRoot().equals(window)) {
				// zmena nazvu projektu
				AppData.project.getValue().setName(AppData.getLanguage(), newName);
			} else {
				// zmena nazvu pohledu
				window.setName(AppData.getLanguage(), newName);
			}
		}
	}
	
	/**
	 * Posluchac zmen seznamu tabulek
	 * @param panel jehoz seznam tabulek bude sledovan
	 */
	private void observeTablesList(Panel panel) {
		panel.getTables().addListener((ListChangeListener<? super Table>)(change -> {
			initializeTables(panel);
		}));
	}
	
	/**
	 * Zobrazeni obsahu zvolene tabulky
	 * @param table tabulka
	 */
	private void showTableContent(Panel panel, Table table) {
		try {
			FXMLLoader loader = new FXMLLoader();
			loader.setLocation(Main.class.getResource("view/table/TableOverview.fxml"));
			AnchorPane anchorPane = (AnchorPane) loader.load();
			TableOverview controller = loader.getController();
			AnchorPane.setTopAnchor(anchorPane, 0.0);
			AnchorPane.setRightAnchor(anchorPane, 0.0);
			AnchorPane.setLeftAnchor(anchorPane, 0.0);
			AnchorPane.setBottomAnchor(anchorPane, 0.0);
			controller.setPanel(panel);
			controller.setTable(table);
			tablesVBox.getChildren().add(anchorPane);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	/**
	 * Akce pridani tabulky
	 */
	@FXML
	private void handleAddTable() {
		if(window != null && !window.getPanels().isEmpty()) {
			// vytvoreni tabulky
			Table table = new Table();
			// nastaveni vychoziho nazvu
			table.setName(AppData.getLanguage(), GTranslator.translate("en", AppData.getLanguage(), Table.INIT_NAME));
			// pridani do panelu
			window.getPanels().get(0).getTables().add(table);
			// znovu provede inicializaci
			initialize();
		}
	}
	
	/**
	 * Akce pridani panelu
	 */
	@FXML
	private void handleAddPanel() {
		if(window != null) {
			Panel panel = new Panel();
			window.getPanels().add(panel);
			// znovu provede inicializaci
			initialize();
		}
	}
	
	/**
	 * Akce smazani panelu
	 */
	@FXML
	private void handleRemovePanel() {
		if(this.window != null) {
			if(!this.window.getPanels().isEmpty()) {
				this.window.getPanels().clear();
				// znovu provede inicializaci
				initialize();
			}
		}
	}
	
	/**
	 * Vrati pohled
	 * @return pohled
	 */
	public Window getWindow() {
		return window;
	}

	/**
	 * Nastavi pohled
	 * @param window pohled
	 */
	public void setWindow(Window window) {
		this.window = window;
		// znovu provede inicializaci
		initialize();
	}
	
	
}
