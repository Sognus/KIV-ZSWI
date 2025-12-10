package zswi;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.xml.bind.JAXBException;

import org.apache.commons.io.IOUtils;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import zswi.model.Project;
import zswi.model.enums.Enum;
import zswi.util.JAXBController;
import zswi.util.ProjectTranslator;
import zswi.util.conflict.EnumConflict;
import zswi.util.csv.CsvManager;
import zswi.util.security.Encryption;
import zswi.util.xml.EnumXML;

/**
 * Data
 *
 */
public class AppData {

	/** aktualni jazyk */
	public static StringProperty language = new SimpleStringProperty("en");

	/** aktualni projekt */
	public static ObjectProperty<Project> project = new SimpleObjectProperty<Project>();

	/** aktualni ciselniky (export do CSV) */
	public static ObservableList<Enum> enums = FXCollections.observableArrayList();

	/** prekladac projektu */
	private static ProjectTranslator translator = new ProjectTranslator();
	
	/** Privatni konstruktor knihovni tridy */
	private AppData() {}
	
	/**
	 * Ulozeni aktualniho projektu
	 * @param file soubor FLO
	 */
	public static void saveCryptetProject(File file, String key) {
		try {
			JAXBController.save(file, getProject());
			Encryption.encryptFile(file, key);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * Nacteni projektu
	 * @param file soubor FLOC
	 * @param key klic
	 * @return vratu true, kdyz nenastane chyba
	 */
	public static boolean loadCryptetProject(File file, String key) {
		Boolean ok = true;
		File temp = null;
		try {
			temp = File.createTempFile(UUID.randomUUID().toString(), ".flo");
			temp.deleteOnExit();
			FileInputStream inputStream = new FileInputStream(file);
			FileOutputStream outputStream = new FileOutputStream(temp);
			IOUtils.copy(inputStream, outputStream);
			Encryption.decryptFile(temp, key);
			// Load project from XML
			Project loadedProject = JAXBController.load(new FileInputStream(temp));
			if (loadedProject != null) {
				setProject(loadedProject);
				// Project post load actions
				EnumXML.locateEnums(loadedProject);
			}
		} catch (InvalidKeyException | InvalidAlgorithmParameterException | NoSuchPaddingException
				| IllegalBlockSizeException | BadPaddingException e) {
			ok = false;
		} catch (JAXBException | IOException e) {
			ok = false;
		} catch (NoSuchAlgorithmException e) {
			ok = false;
		}
		if(temp != null) {
			temp.delete();
		}
		return ok;
	}
	
	/**
	 * Ulozeni aktualniho projektu
	 * 
	 * @param file soubor FLO
	 */
	public static void saveProject(File file) {
		try {
			JAXBController.save(file, getProject());
		} catch (IOException e) {
			e.printStackTrace();
		} catch (JAXBException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Nacteni projektu
	 * 
	 * @param file soubor FLO
	 */
	public static void loadProject(File file) {
		try {
			// Load project from XML
			InputStream inputStream = new FileInputStream(file);
			Project loadedProject = JAXBController.load(inputStream);
			if (loadedProject != null) {
				setProject(loadedProject);
				// Project post load actions
				EnumXML.locateEnums(loadedProject);
			}
		} catch (JAXBException | FileNotFoundException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Ulozeni ciselniku
	 * 
	 * @param file
	 *            soubor CSV
	 */
	public static void exportEnums(File file) {
		try {
			CsvManager.serializeZIP(file, enums);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * Nacteni ciselniku
	 * 
	 * @param file
	 *            soubor CSV nebo ZIP
	 */
	public static void importEnums(File file) {
		try {
			CsvManager.deserializeZIP(file, enums);
		} catch (Exception e) {
			e.printStackTrace();
		}

		// TODO: smazat
		EnumConflict.solveConflicts();
	}

	/**
	 * Prelozeni projektu
	 * @param prevLang predchozi jazyk
	 */
	public static void translateProject(String prevLang) {
		translator.previousLanguage = prevLang;
		translator.translateProject(project.get(), language.get());
		translator.previousLanguage = language.get();
	}
	
	public static String getLanguage() {
		return language.get();
	}

	public static void setLanguage(String lang) {
		String prevLang = AppData.getLanguage();
		AppData.language.set(lang);
		translateProject(prevLang);
	}

	/**
	 * Vrati aktualni projekt
	 * 
	 * @return aktualni projekt
	 */
	public static Project getProject() {
		return project.get();
	}

	/**
	 * Nastavi aktualni projekt
	 * 
	 * @param currentProject
	 *            aktualni projekt
	 */
	public static void setProject(Project currentProject) {
		// nastaveni projektu
		project.set(currentProject);
		// nastaveni hlavniho jazyka projektu
		if(currentProject != null && !currentProject.getLanguages().isEmpty()) {
			AppData.language.set(currentProject.getLanguages().get(0));
		}
	}

}
