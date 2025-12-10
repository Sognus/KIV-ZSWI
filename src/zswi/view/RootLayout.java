package zswi.view;

import java.io.File;
import java.io.IOException;
import java.util.Optional;

import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TabPane.TabClosingPolicy;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import zswi.AppData;
import zswi.AppPrefs;
import zswi.Main;
import zswi.model.Name;
import zswi.model.Project;
import zswi.util.conflict.EnumConflict;
import zswi.util.localization.Language;
import zswi.util.localization.Messages;
import zswi.view.dialog.PasswordDialog;
import zswi.view.dialog.ProjectDialog;

/**
 * Zakladni rozvrzeni okna
 *
 */
public class RootLayout {

	/** Hlavni panel aplikace */
	@FXML
	protected BorderPane borderPane;
	
	/** Lista horniho menu */
	@FXML
	protected MenuBar menuBar;
	
	@FXML
	private Menu fileMenu, enumsMenu, viewMenu, languageMenu, interfaceLanguageMenu, projectLanguageMenu;
	
	@FXML
	private MenuItem newMI, openMI, saveMI, saveAsMI, importEnumsMI, exportEnumsMI, QuitMi, fullscreenMI, solveEnumConflictsMI;
	
	/** Panel zalozek */
	private TabPane tabPane;
	
	/** Zalozky */
	private Tab firstTab, secondTab;
	
	/**
	 * Konstruktor tridy
	 */
	public RootLayout() {
		observeProject();
	}
	
	/**
	 * Metoda spoustejici se automaticky po nacteni FXML
	 */
	@FXML
	public void initialize() {
		fileMenu.setText(Messages.getText("file"));
		viewMenu.setText(Messages.getText("view"));
		languageMenu.setText(Messages.getText("language"));
		interfaceLanguageMenu.setText(Messages.getText("interfaceLanguage"));
		projectLanguageMenu.setText(Messages.getText("projectLanguage"));
		newMI.setText(Messages.getText("new"));
		openMI.setText(Messages.getText("open") + "...");
		saveMI.setText(Messages.getText("save"));
		saveAsMI.setText(Messages.getText("saveAs") + "...");
		enumsMenu.setText(Messages.getText("enums"));
		importEnumsMI.setText(Messages.getText("import") + "...");
		exportEnumsMI.setText(Messages.getText("export") + "...");
		QuitMi.setText(Messages.getText("quit"));
		fullscreenMI.setText(Messages.getText("fullscreen"));
		solveEnumConflictsMI.setText(Messages.getText("solveEnumConflicts"));
		showContent();
	}
	
	/**
	 * Inicializace nabidky jazyku projektu
	 */
	private void initializeProjectLanguageMenu() {
		projectLanguageMenu.getItems().clear();
		if(AppData.getProject() != null) {
			for(Name n : AppData.getProject().getNames()) {
				MenuItem item = new MenuItem(n.getLanguage());
				projectLanguageMenu.getItems().add(item);
				item.setOnAction(action -> {
					AppData.setLanguage(n.getLanguage());
				});
			}
			projectLanguageMenu.getItems().add(getAddLanguageMenuItem());
		}
	}
	
	/**
	 * Polozka menu - Pridani jazyka
	 * @return polozka menu pro pridani jazyka
	 */
	private MenuItem getAddLanguageMenuItem() {
		MenuItem item = new MenuItem(Messages.getText("addLanguage"));
		item.setOnAction(action -> {
			// zobrazeni dialogu
			ProjectDialog.showDialog(AppData.getProject());
			// obnoveni zobrazeni
			showContent();
		});
		return item;
	}
	
	/**
	 * Posluchac zmen projektu
	 */
	private void observeProject() {
		AppData.project.addListener((observable, oldValue, newValue) -> {
			if(newValue == null) {
				initialize();
				initializeProjectLanguageMenu();
			} else {
				AppData.project.get().getNames().addListener((ListChangeListener)(change -> {
					initializeProjectLanguageMenu();
				}));
			}
		});
	}
	
	/** Zobrazi obsah okna */
	public void showContent() {
		if(AppData.project.get() == null) {
			showProjectChoicer();
		} else {
			showTabs();
		}
	}
	
	/**
	 * Zobrazi varovani pri spatne zadanem heslu
	 */
	private void showWrongPasswordDialog() {
		Alert alert = new Alert(AlertType.WARNING);
		Stage alertStage = (Stage) alert.getDialogPane().getScene().getWindow();
		alert.setTitle(Messages.getText("wrongKey"));
		alert.setHeaderText(Messages.getText("wrongKey"));
		alert.setContentText(Messages.getText("wrongKeyText"));
		alert.showAndWait();
		alertStage.getIcons().add(IconType.PASSWORD_64.get());
	}
	
	/**
	 * Zobrazi dialog pro zadani hesla
	 * @return zadane heslo
	 */
	private Optional<String> showPasswordDialog() {
		PasswordDialog passwdDialog = new PasswordDialog();
		ImageView passwdImage = new ImageView(IconType.PASSWORD_64.get());
		Stage passwdStage = (Stage) passwdDialog.getDialogPane().getScene().getWindow();
		passwdImage.setFitHeight(64);
		passwdImage.setFitWidth(64);
		passwdDialog.setTitle(Messages.getText("key"));
		passwdDialog.setHeaderText(Messages.getText("insertKeyText"));
		passwdDialog.setGraphic(passwdImage);
		passwdDialog.setPromptText(Messages.getText("key"));
		passwdStage.getIcons().add(IconType.PASSWORD_64.get());
	    Optional<String> result = passwdDialog.showAndWait();
	    return result;
	}
	
	
	public void showProjectChoicer() {
		double buttonWidth = 200;
		StackPane stack = new StackPane();
		VBox vBox = new VBox();
		Button newProjectButton = new Button(Messages.getText("newProject"));
		newProjectButton.setPrefWidth(buttonWidth);
		newProjectButton.setOnAction(action -> handleNew());
		Button openProjectButton = new Button(Messages.getText("openProject"));
		openProjectButton.setPrefWidth(buttonWidth);
		openProjectButton.setOnAction(action -> handleOpen());
		Button demoProjectButton = new Button(Messages.getText("demoProject"));
		demoProjectButton.setPrefWidth(buttonWidth);
		demoProjectButton.setOnAction(action -> handleDemo());
		vBox.getChildren().addAll(newProjectButton, openProjectButton, demoProjectButton);
		stack.getChildren().addAll(vBox);
		vBox.setAlignment(Pos.CENTER);
		vBox.setSpacing(5D);
		borderPane.setCenter(stack);
	}
	
	/**
	 * Zobrazi zalozky uvnitr zakladniho rozvrzeni
	 */
	public void showTabs() {
		StackPane stack = new StackPane();
		
		tabPane = new TabPane();
		
		// css styl
		tabPane.getStylesheets().add("zswi/view/css/transparentTabPane.css");
		
		// zalozky nelze zavirat
		tabPane.setTabClosingPolicy(TabClosingPolicy.UNAVAILABLE);
		
		stack.getChildren().add(tabPane);
		stack.setPadding(new Insets(0, 3, 3, 3));
		
		// nastaveni do stredni tabule zakladniho rozvrzeni
		borderPane.setCenter(stack);

		initTabs();
	}
	
	/** Inicializace zalozek */
	private void initTabs() {
		// vyprazdni seznam zalozek
		this.tabPane.getTabs().clear();
		
		// zalozka
		this.firstTab = new Tab();
		this.tabPane.getTabs().add(firstTab);
		this.firstTab.setText(Messages.getText("dataStructures"));
		this.firstTab.setStyle("-fx-base: #AAB8ED;");
		// zalozka
		this.secondTab = new Tab();
		this.tabPane.getTabs().add(secondTab);
		this.secondTab.setText(Messages.getText("enumerations"));
		this.secondTab.setStyle("-fx-base: #AAB8ED;");

		// pozorovani zmeny
		this.tabPane.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) ->  {
			if(newValue != null) {
				if(newValue.equals(firstTab)) {
					removeTabsContent();
					showWindowOverview();
				} else if(newValue.equals(secondTab)) {
					removeTabsContent();
					showEnumsOverview();
				}
			}
		});
		
		this.tabPane.getSelectionModel().select(firstTab);
		showWindowOverview();

	}
	
	/** Smazani obsahu zalozek */
	private void removeTabsContent() {
		this.firstTab.setContent(null);
		this.secondTab.setContent(null);
	}
	
	/**
	 * Zobrazi prehled pod prvni zalozkou
	 */
	public void showWindowOverview() {
		try {
			// nacteni layoutu z FXML
			FXMLLoader loader = new FXMLLoader();
			loader.setLocation(Main.class.getResource("view/window/WindowOverview.fxml"));
			AnchorPane firstTabOverview = (AnchorPane) loader.load();
			// nastaveni obsahu
			this.firstTab.setContent(firstTabOverview);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	/**
	 * Zobrazi prehled pod druhou zalozkou
	 */
	public void showEnumsOverview() {
		try {
			// nacteni layoutu z FXML
			FXMLLoader loader = new FXMLLoader();
			loader.setLocation(Main.class.getResource("view/enums/EnumsOverview.fxml"));
			AnchorPane secondTabOverview = (AnchorPane) loader.load();
			// nastaveni obsahu
			this.secondTab.setContent(secondTabOverview);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
    /** Otevre FileChooser pro zvoleni lokace umisteni souboru aplikace */
    @FXML
    private void handleSaveAs() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(Messages.getText("saveProject"));
        fileChooser.setInitialDirectory(new File(AppPrefs.getProjectDirectory()));
        String initialName = "new_project.flo";
        if(AppData.getProject() != null) {
        	initialName = AppData.getProject().getName(AppData.getLanguage());
        }
        fileChooser.setInitialFileName(initialName);
        
        // Nastaveni filtru pripony
        FileChooser.ExtensionFilter flocExtFilter = new FileChooser.ExtensionFilter(Messages.getText("flocFileExtension"), "*.floc");
        FileChooser.ExtensionFilter floExtFilter = new FileChooser.ExtensionFilter(Messages.getText("floFileExtension"), "*.flo");
        fileChooser.getExtensionFilters().addAll(flocExtFilter, floExtFilter);

        // Zobrazeni ukladaciho dialogu
        File file = fileChooser.showSaveDialog(Main.mainInstance.getPrimaryStage());

        if (file != null) {
        	// Pro hashovany soubor FLOC
            if(fileChooser.getSelectedExtensionFilter().equals(flocExtFilter)) {
                if (!file.getPath().endsWith(".floc")) {
                    file = new File(file.getPath() + ".floc");
                }
        	    Optional<String> result = showPasswordDialog();
        	    String key = result.isPresent() ? result.get() : "";
        	    if(!key.isEmpty()) {
       	    		AppData.saveCryptetProject(file, key);
       	    	};
       	    // Pro nehashovany soubor FLO
            } else {
                if (!file.getPath().endsWith(".flo")) {
                    file = new File(file.getPath() + ".flo");
                }
                AppData.saveProject(file);
            }
        	// Ulozeni umisteni
        	AppPrefs.setProjectDirectory(file.getAbsoluteFile().getParent());
        }
    }
    
    /** Otevre FileChooser pro vyber souboru aplikace */
    @FXML
    private void handleOpen() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(Messages.getText("openProject"));
        fileChooser.setInitialDirectory(new File(AppPrefs.getProjectDirectory()));
        
        // Nastaveni filtru pripony
        FileChooser.ExtensionFilter flocExtFilter = new FileChooser.ExtensionFilter(Messages.getText("flocFileExtension"), "*.floc");
        FileChooser.ExtensionFilter floExtFilter = new FileChooser.ExtensionFilter(Messages.getText("floFileExtension"), "*.flo");
        fileChooser.getExtensionFilters().addAll(flocExtFilter, floExtFilter);

        // Zobrazeni oteviraciho dialogu
        File file = fileChooser.showOpenDialog(Main.mainInstance.getPrimaryStage());

        if (file != null) {
        	// Pro hashovany soubor FLOC
        	if(fileChooser.getSelectedExtensionFilter().equals(flocExtFilter)) {
        	    Optional<String> result = showPasswordDialog();
       	    	result.ifPresent(key -> {
       	    		boolean ok = AppData.loadCryptetProject(file, key);
       	    		if(!ok) {
       	    			showWrongPasswordDialog();
       	    		}
       	    	});
       	    // Pro nehashovany soubor FLO
        	} else {
        		AppData.loadProject(file);
        	}
        	if(AppData.getProject() != null) {
        		if(!AppData.getProject().getNames().isEmpty()) {
        			AppData.getProject().setName(AppData.getProject().getNames().get(0).getLanguage(), AppData.getProject().getNames().get(0).getName());
        			AppData.setLanguage(AppData.getProject().getNames().get(0).getLanguage());
        			initializeProjectLanguageMenu();
        		}
        	}
        	// Ulozeni umisteni
        	AppPrefs.setProjectDirectory(file.getAbsoluteFile().getParent());
        	// Obnoveni zobrazeni
        	showContent();
        }
    }
    
    /** Vyreseni konfliktu ID ciselniku */
    @FXML
    private void handleSolveEnumConflicts() {
    	EnumConflict.solveConflicts();
    }
    
    /** Otevre FileChooser pro zvoleni lokace umisteni souboru ciselniku */
    @FXML
    private void handleExportEnums() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(Messages.getText("export"));
        fileChooser.setInitialDirectory(new File(System.getProperty("user.home")));
        fileChooser.setInitialFileName("enums.csv");
        
        // Nastaveni filtru pripony
        FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter(Messages.getText("csvFileExtension"), "*.csv");
        fileChooser.getExtensionFilters().add(extFilter);

        // Zobrazeni ukladaciho dialogu
        File file = fileChooser.showSaveDialog(Main.mainInstance.getPrimaryStage());

        if (file != null) {
            if (!file.getPath().endsWith(".csv")) {
                file = new File(file.getPath() + ".csv");
            }
            AppData.exportEnums(file);;
        }
    }
    
    /** Otevre FileChooser pro vyber souboru ciselniku */
    @FXML
    private void handleImportEnums() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(Messages.getText("import"));
        fileChooser.setInitialDirectory(new File(System.getProperty("user.home")));
        
        // Nastaveni filtru pripony
        FileChooser.ExtensionFilter csvExtFilter = new FileChooser.ExtensionFilter(Messages.getText("csvFileExtension"), "*.csv");
        FileChooser.ExtensionFilter zipExtFilter = new FileChooser.ExtensionFilter(Messages.getText("zipFileExtension"), "*.zip");
        fileChooser.getExtensionFilters().addAll(csvExtFilter, zipExtFilter);

        // Zobrazeni oteviraciho dialogu
        File file = fileChooser.showOpenDialog(Main.mainInstance.getPrimaryStage());

        if (file != null) {
        	AppData.importEnums(file);
        	// Obnoveni zobrazeni
        	showContent();
        }
    }
    
    /** Otevre dialog pro vytvoreni noveho projektu */
    @FXML
    private void handleNew() {
    	Project project = ProjectDialog.showDialog();
    	if (project != null) {
        	AppData.setProject(project);
           	// Inicializace menu jazyku
           	initializeProjectLanguageMenu();
        	// Obnoveni zobrazeni
        	showContent();
        }
    }
    
    /** Nacte demo projekt */
    @FXML
    private void handleDemo() {
    	Main.demoProject();
       	// Inicializace menu jazyku
       	initializeProjectLanguageMenu();
       	// Obnoveni zobrazeni
       	showContent();
    }
    
    /** Rezim cele obrazovky */
    @FXML
    private void handleFullScreen() {
    	boolean fullscreen = Main.mainInstance.getPrimaryStage().isFullScreen();
    	Main.mainInstance.getPrimaryStage().setFullScreen(!fullscreen);
    }
    
    /** Nastavi na ceskou lokalizaci programu */
    @FXML
    private void handleCzechLoc() {
    	if(!Messages.getLanguage().equals(Language.cs_CZ)) {
    		Messages.setLanguage(Language.cs_CZ);
    		initialize();
    	}
    }
    
    /** Nastavi na anglickou lokalizaci programu */
    @FXML
    private void handleEnglishLoc() {
    	if(!Messages.getLanguage().equals(Language.en_UK)) {
    		Messages.setLanguage(Language.en_UK);
    		initialize();
    	}
    }
    
    /**
     * Ukonci aplikaci
     */
    @FXML
    private void handleExit() {
    	Main.mainInstance.closeApp();
    }
}
