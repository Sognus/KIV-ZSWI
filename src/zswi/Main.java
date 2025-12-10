package zswi;

import java.io.File;
import java.io.IOException;
import java.math.BigInteger;
import java.time.LocalDate;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import zswi.model.Panel;
import zswi.model.Project;
import zswi.model.Table;
import zswi.model.Window;
import zswi.model.enums.Enum;
import zswi.model.enums.EnumItem;
import zswi.model.item.ItemBit;
import zswi.model.item.ItemDate;
import zswi.model.item.ItemDateTime;
import zswi.model.item.ItemDouble;
import zswi.model.item.ItemEnum;
import zswi.model.item.ItemFloat;
import zswi.model.item.ItemInteger;
import zswi.model.item.ItemString;
import zswi.model.item.ItemTime;
import zswi.util.csv.CsvManager;
import zswi.view.IconType;
import zswi.view.RootLayout;

/**
 * Hlavni trida
 *
 */
public class Main extends Application {

	/** nazev aplikace */
	public static final String APP_NAME = "FlowGen";

	/** instance hlavni tridy */
	public static Main mainInstance;

	/** hlavni stage aplikace */
	private Stage primaryStage;

	/** panel zakladniho rozvrzeni okna */
	private BorderPane rootLayout;

	/**
	 * Hlavni metoda aplikace
	 * 
	 * @param args
	 */
	public static void main(String[] args) {
		launch(args);
	}

	/**
	 * Vytvoreni testovaciho projektu
	 */
	@SuppressWarnings("unused")
	public static void demoProject() {
		Project demoProject = new Project();
		demoProject.setName("cs", "Demo Projekt");
		AppData.setProject(demoProject);
		AppData.getProject().getRoot().getPanels().add(new Panel());

		Window window1 = new Window();
		window1.setName("cs", "Nepoužíváný oddíl");
		Window window1a = new Window();
		window1a.setName("cs", "Pododdíl A");
		Window window1b = new Window();
		window1b.setName("cs", "Pododdíl B");
		window1.getWindows().addAll(window1a, window1b); // pridani podoken do pohledu

		Window window2 = new Window();
		window2.setName("cs", "Demo Oddíl");
		Panel panel2 = new Panel();
		Table table2 = new Table();
		table2.setName("cs", "Demo Tabulka");

		ItemInteger item2 = new ItemInteger();
		item2.setName("cs", "Demo celé číslo");
		item2.setAddress(BigInteger.valueOf(2));
		item2.setLength(1);
		item2.setValue(LocalDate.now().getDayOfMonth());
		ItemDate item3 = new ItemDate();
		item3.setName("cs", "Demo datum");
		item3.setAddress(BigInteger.valueOf(3));
		ItemDouble item4 = new ItemDouble();
		item4.setName("cs", "Demo double");
		item4.setAddress(BigInteger.valueOf(4));
		item4.setValue(3.14159D);
		ItemFloat item5 = new ItemFloat();
		item5.setName("cs", "Demo float");
		item5.setAddress(BigInteger.valueOf(5));
		item5.setValue(2.718f);
		ItemString item6 = new ItemString();
		item6.setName("cs", "Demo řetězec");
		item6.setLength(16);
		item6.setValue("Ukazkovy projekt");
		item6.setAddress(BigInteger.valueOf(6));
		ItemTime item7 = new ItemTime();
		item7.setName("cs", "Demo čas");
		item7.setAddress(BigInteger.valueOf(7));
		ItemBit item8 = new ItemBit();
		item8.setName("cs", "Demo bit");
		item8.setAddress(BigInteger.valueOf(8));

		/* ENUM DEMO */
		Enum demoEnum = new Enum();
		demoEnum.setID(888L);
		demoEnum.setName("Demo číselník");

		EnumItem firstEI = new EnumItem();
		firstEI.setID(666);
		firstEI.setName("První :-)");
		firstEI.setValue(1);

		EnumItem secondEI = new EnumItem();
		secondEI.setID(555);
		secondEI.setName("Druhý :-(");
		secondEI.setValue(2);

		demoEnum.getItems().addAll(firstEI, secondEI);

		ItemEnum itemEnum = new ItemEnum(demoEnum);
		itemEnum.setName("cs", "Demo číselník");
		itemEnum.selectItem(firstEI);
		itemEnum.setAddress(BigInteger.valueOf(9));

		AppData.enums.add(demoEnum);
		AppData.getProject().getEnums().add(demoEnum);

		/* ENUM DEMO END */

		window2.getPanels().add(panel2); // pridani panelu do pohledu
		panel2.getTables().add(table2); // pridani tabulky do panelu
		table2.getItems().addAll(itemEnum, item2, item3, item4, item5, item6, item7, item8); // pridani polozky do
																								// tabulky

		// TEST
		ItemDateTime itemDateTime = new ItemDateTime();
		itemDateTime.setName("cs", "Demo datum a čas");
		itemDateTime.setAddress(BigInteger.valueOf(10));
		table2.getItems().add(itemDateTime);

		// TEST END

		AppData.getProject().getRoot().getWindows().addAll(window1, window2); // pridani pohledu do korenoveho pohledu

		// // Enumy
		// Enum enum1 = new Enum();
		// Enum enum2 = new Enum();
		//
		// EnumItem enumItem1 = new EnumItem();
		// enumItem1.setName("TestName");
		// enumItem1.setValue(40);
		// enumItem1.setValue(Integer.MAX_VALUE);
		//
		// enum1.getItems().add(enumItem1);
		//
		// // Prida
		// AppData.getProject().getEnums().addAll(enum1, enum2);
		// AppData.enums.addAll(enum1, enum2);

		// Vytvoření testovacích dat
		int pocet = 2;

		if (true == false) {
			for (int a = 0; a < pocet; a++) {
				for (int b = 0; b < pocet; b++) {
					int name = a * pocet + b;

					Enum enm = new Enum();
					enm.setName(String.format("Test%d", name));
					enm.setID(Long.valueOf(a));

					AppData.enums.add(enm);
				}
			}
		}

	}

	/**
	 * Spusteni GUI
	 */
	@Override
	public void start(Stage primaryStage) throws Exception {
		// Hlavni instance aplikace
		Main.mainInstance = this;

		// Vlastnosti okna
		this.primaryStage = primaryStage;
		this.primaryStage.setTitle(APP_NAME);
		this.primaryStage.getIcons().add(IconType.EDIT_64.get());
		this.primaryStage.setMinWidth(800D);
		this.primaryStage.setMinHeight(500D);

		// Rozvrzeni okna
		initRootLayout();

		// Prida, co se vykona pri pozadavku na ukonceni aplikace
		addCloseRequest();

		// Automaticke nacteni ciselniku ve stejne slozce
		enumAutoload();

		// Zobrazeni okna
		this.primaryStage.show();
	}

	private void enumAutoload() {
		try {
			File f = new File("");
			f = f.getAbsoluteFile();
			CsvManager.csvAutoload(f);
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	/**
	 * Inicializace zakladniho rozvrzeni okna
	 */
	public void initRootLayout() {
		try {
			// nacteni layoutu z FXML
			final FXMLLoader loader = new FXMLLoader();
			loader.setLocation(Main.class.getResource("view/RootLayout.fxml"));
			rootLayout = (BorderPane) loader.load();

			// zobrazeni sceny obsahujici zakladni rozvrzeni
			final Scene scene = new Scene(rootLayout, AppPrefs.getPrimaryStageX(), AppPrefs.getPrimaryStageY());
			primaryStage.setScene(scene);

			@SuppressWarnings("unused")
			final RootLayout controller = loader.getController();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Prida pozadovanou akci pri ukonceni aplikace
	 */
	public void addCloseRequest() {
		primaryStage.setOnCloseRequest(event -> {
			// ulozeni rozmeru okna
			AppPrefs.setPrimaryStageX(primaryStage.getWidth());
			AppPrefs.setPrimaryStageY(primaryStage.getHeight());
			// ukonceni
			event.consume();
			closeApp();
		});
	}

	/**
	 * Bezpecne ukonceni aplikace
	 */
	public void closeApp() {
		Platform.exit();
	}

	/**
	 * Vrati hlavni stage aplikace
	 * 
	 * @return hlavni stage aplikace
	 */
	public Stage getPrimaryStage() {
		return primaryStage;
	}
}
