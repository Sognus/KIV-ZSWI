package zswi.view.window;

import java.io.IOException;

import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.layout.AnchorPane;
import zswi.AppData;
import zswi.Main;
import zswi.model.Panel;
import zswi.model.Window;
import zswi.util.GTranslator;
import zswi.view.panel.PanelOverview;

/**
 * Prehled oken
 */
public class WindowOverview {

	/** stromove zobrazeni pohledu */
	@FXML
	protected TreeView<Window> treeView;
	
	/** panel obsahujici tabulky */
	@FXML
	protected AnchorPane panel;
	
	/**
	 * Metoda spoustejici se automaticky po nacteni FXML
	 */
	@FXML
	public void initialize() {
		treeView.setCellFactory( cellFactory -> {
			return new WindowTreeCell(this);
		});
		setItems();
		observeProjectLanguage();
		observeSelectedWindow();
	}
	
	/**
	 * Posluchac zmen jazyka projektu
	 */
	private void observeProjectLanguage() {
		AppData.language.addListener((observable, oldValue, newValue) -> {
			if(newValue != null) {
				refresh();
			}
		});
	}
	
	/**
	 * Posluchac zmen vyberu okna
	 */
	private void observeSelectedWindow() {
		treeView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
			panel.getChildren().clear();
			if(newValue != null) {
				showPanelContent(newValue.getValue());
			}
		});
	}
	
	/**
	 * Posluchac existence panelu okna
	 * @param window polozka okna stromove struktury
	 */
	private void observePanelsList(TreeItem<Window> window) {
		window.getValue().getPanels().addListener((ListChangeListener<? super Panel>)(change -> {
			// aktualizace stromoveho pohledu
			treeView.refresh();
		}));
	}
	
	/**
	 * Sledovani nazvu polozky
	 * @param window okno
	 */
	private void observeName(Window window) {
		// prelozeni / vytvoreni nazvu pohledu
		if(window.nameProperty(AppData.getLanguage()) == null) {
			AppData.translateProject(AppData.getLanguage());
			// nema-li pohled stale zadny nazev, nastav vychozi nazev pro pohled
			if(window.nameProperty(AppData.getLanguage()) == null) {
				window.setName(AppData.getLanguage(), GTranslator.translate("en", AppData.getLanguage(), Window.INIT_NAME));
			}
		}
		// sledovani zmeny nazvu (musi existovat! osetreno vyse...)
		window.nameProperty(AppData.getLanguage()).addListener((observable, oldValue, newValue) -> {
			if(treeView != null && newValue != null) {		
				// aktualizace stromoveho pohledu
				treeView.refresh();
			}
		});
	}
	
	/**
	 * Zobrazeni obsahu zvoleneho okna
	 * @param window okno
	 */
	private void showPanelContent(Window window) {
		try {
			FXMLLoader loader = new FXMLLoader();
			loader.setLocation(Main.class.getResource("view/panel/PanelOverview.fxml"));
			AnchorPane anchorPane = (AnchorPane) loader.load();
			PanelOverview controller = loader.getController();
			AnchorPane.setTopAnchor(anchorPane, 0.0);
			AnchorPane.setRightAnchor(anchorPane, 0.0);
			AnchorPane.setLeftAnchor(anchorPane, 0.0);
			AnchorPane.setBottomAnchor(anchorPane, 0.0);
			controller.setWindow(window);
			panel.getChildren().add(anchorPane);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	/**
	 * Obnovi zobrazeni
	 */
	public void refresh() {
		if(treeView != null) {		
			TreeItem<Window> selected = (TreeItem<Window>) treeView.getSelectionModel().getSelectedItem();
			treeView.getSelectionModel().select(null);
			treeView.getSelectionModel().select(selected);
			treeView.refresh();
		}
	}
	
	/**
	 * Nastaveni polozek stromove struktury
	 */
	public void setItems() {
		Window root = AppData.getProject().getRoot();
		TreeItem<Window> rootItem = new TreeItem<Window>(root);
		addWindows(rootItem);
		rootItem.setExpanded(true);
		treeView.setRoot(rootItem);
	}
	
	/**
	 * Rekurzivni pridavani polozek stromove struktury
	 * @param rootItem polozka stromove struktury
	 */
	protected void addWindows(TreeItem<Window> rootItem) {
		// instance okna
		Window root = rootItem.getValue();
		// posluchac existence panelu
		observePanelsList(rootItem);
		observeName(root);
		// pridani potomku
		for(Window window : root.getWindows()) {
			TreeItem<Window> windowItem = new TreeItem<Window>(window);
			addWindows(windowItem);
			rootItem.getChildren().add(windowItem);
		}
	}

}
