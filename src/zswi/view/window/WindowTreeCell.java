package zswi.view.window;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.StrokeType;
import zswi.AppData;
import zswi.model.Name;
import zswi.model.Window;
import zswi.model.enums.Enum;
import zswi.model.enums.EnumItem;
import zswi.util.conflict.EnumConflict;
import zswi.util.localization.Messages;
import zswi.view.dialog.ProjectDialog;

/**
 * Polozka okna ve stromove strukture
 */
public class WindowTreeCell extends TreeCell<Window> {
	
	/** prehled oken */
	protected WindowOverview overview;
	
	/** kontextove menu */
	private ContextMenu contextMenu;
	
	/**
	 * Konstruktor
	 * @param overview prehled oken
	 */
	public WindowTreeCell(WindowOverview overview) {
		this.overview = overview;
		this.contextMenu = new ContextMenu();
	}
	
	@Override
    public void updateItem(Window item, boolean empty) {
		super.updateItem(item, empty);
		contextMenu.getItems().clear();
		if (empty) {
			setText(null);
			setGraphic(null);
		} else {
			setText(getString());
		//	setGraphic(getTreeItem().getGraphic());
			setGraphic(getCircle(item));
			initContextMenu(item);
			setContextMenu(contextMenu);
		}
	}
	
	/**
	 * Inicializace kontextoveho menu
	 * @param window pohled
	 */
	private void initContextMenu(Window window) {
		if(window != null && overview.treeView != null) {
			// spolecne polozky
			contextMenu.getItems().add(getAddWindowMenuItem());
			if(overview.treeView.getRoot().getValue().equals(window)) {
				// polozky pouze pro korenovy prvek
				contextMenu.getItems().add(getRenameProjectMenuItem());
				contextMenu.getItems().add(getChangeLanguageMenu());
				contextMenu.getItems().add(getChangePermissionsMenu());
				contextMenu.getItems().add(getDeleteProjectMenuItem());
			} else {
				// polozky pro nekorenove prvky
				contextMenu.getItems().add(getDeleteWindowMenuItem());
			}
		}
	}
	
	/**
	 * Polozka menu - pridani pohledu
	 * @return polozka menu pro pridani pohledu
	 */
	private MenuItem getAddWindowMenuItem() {
		MenuItem item = new MenuItem(Messages.getText("addWindow"));
		item.setOnAction(action -> {
			contextMenu.hide();
			TreeItem<Window> selected = (TreeItem<Window>) overview.treeView.getSelectionModel().getSelectedItem();
			Window window = new Window();
			selected.getValue().getWindows().add(window);
			TreeItem<Window> newWindow = new TreeItem<Window>(window);
			selected.getChildren().add(newWindow);
			overview.addWindows(newWindow);
		});
		return item;
	}
	
	/**
	 * Polozka menu - Prejmenovani projektu
	 * @return polozka menu pro prejmenovani projektu
	 */
	private MenuItem getRenameProjectMenuItem() {
		MenuItem item = new MenuItem(Messages.getText("renameProject"));
		item.setOnAction(action -> {
			contextMenu.hide();
			ProjectDialog.showDialog(AppData.getProject());
			overview.refresh();
		});
		return item;
	}
	
	/**
	 * Polozka menu - Zmena jazyka projektu
	 * @return polozka menu pro zmenu jazyka
	 */
	private Menu getChangeLanguageMenu() {
		Menu menu = new Menu(Messages.getText("changeLanguage"));
		for(Name n : AppData.getProject().getNames()) {
			MenuItem item = new MenuItem(n.getLanguage());
			menu.getItems().add(item);
			item.setOnAction(action -> {
				contextMenu.hide();
				AppData.setLanguage(n.getLanguage());
				overview.refresh();
			});
		}
		MenuItem addLanguage = getRenameProjectMenuItem();
		addLanguage.setText(Messages.getText("addLanguage"));
		menu.getItems().add(addLanguage);
		return menu;
	}
	
	/**
	 * Polozka menu - Zmena opravneni projektu
	 * @return polozka menu pro zmenu opravneni
	 */
	private Menu getChangePermissionsMenu() {
		// nabidka
		Menu menu = new Menu(Messages.getText("permissions"));
		// ziskani ciselniku opravneni
		//Enum permissionsEnum = AppData.enums.stream().filter(t -> (t.getID().longValue() == 0L)).findFirst().get();
		Enum permissionsEnum = EnumConflict.getEnumByID(0L);
		// soucasne opravneni projektu
		int currentPerm = AppData.getProject().getPermissions();
		// nastaveni polozek
		ObservableList<EnumItem> availablePermissions = FXCollections.observableArrayList(permissionsEnum.getItems());
		for(EnumItem perm : availablePermissions) {
			// vytvoreni polozky menu
			CheckMenuItem item = new CheckMenuItem(perm.getName());
			menu.getItems().add(item);
			// zaskrtnuti
			if(currentPerm == availablePermissions.indexOf(perm)) {
				item.setSelected(true);
			} else {
				item.setSelected(false);
			}
			// pridani akce
			item.setOnAction(action -> {
				contextMenu.hide();
				AppData.getProject().setPermissions(availablePermissions.indexOf(perm));
				overview.refresh();
			});
		}
		return menu;
	}
	
	/**
	 * Polozka menu - smazani pohledu
	 * @return polozka menu pro smazani pohledu
	 */
	private MenuItem getDeleteWindowMenuItem() {
		MenuItem item = new MenuItem(Messages.getText("deleteWindow"));
		item.setOnAction(action -> {
			contextMenu.hide();
			TreeItem<Window> selectedTI = (TreeItem<Window>) overview.treeView.getSelectionModel().getSelectedItem();
			Window selectedW = selectedTI.getValue();
			TreeItem<Window> parrentTI = selectedTI.getParent();
			Window parrentW = parrentTI.getValue();
			parrentTI.getChildren().remove(selectedTI);
			parrentW.getWindows().remove(selectedW);
		});
		return item;
	}
	
	/**
	 * Polozka menu - Smazani projektu
	 * @return polozka menu pro smazani projektu
	 */
	private MenuItem getDeleteProjectMenuItem() {
		MenuItem item = new MenuItem(Messages.getText("deleteProject"));
		item.setOnAction(action -> {
			contextMenu.hide();
			overview.treeView.setRoot(null);
			AppData.setProject(null);
		});
		return item;
	}
	
	/**
	 * Grafika - indikator vytvoreni panelu
	 * @param window okno
	 * @return grafika
	 */
	public Node getCircle(Window window) {
		Circle circle = new Circle();
		circle.setStrokeType(StrokeType.INSIDE);
		circle.setRadius(5);
		if(window.getPanels().isEmpty()) {
			circle.setStroke(Color.rgb(192, 57, 43));
			circle.setFill(Color.rgb(231, 76, 60));
		} else {
			circle.setStroke(Color.rgb(39, 174, 96));
			circle.setFill(Color.rgb(46, 204, 113));
		}
		return circle;
	}
	
	public String getString() {
		return getItem().getName(AppData.getLanguage());
	}
	
}
