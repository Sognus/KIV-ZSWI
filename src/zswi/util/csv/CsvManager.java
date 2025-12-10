package zswi.util.csv;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.zip.Deflater;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

import javafx.collections.ObservableList;
import zswi.AppData;
import zswi.model.enums.Enum;
import zswi.model.enums.EnumItem;
import zswi.util.conflict.EnumConflict;

/**
 * Správce pro ukládání a načítání číselníků do CSV souboru
 *
 *
 */
public class CsvManager {

	/**
	 * Převede Objekt Enum a jeho obsah na řetězec vyhovující formátu csv. Pokud
	 * 
	 * Pokud ukládaná data obsahují jeden číselník, je vytvořen jeden soubor. Pokud
	 * ukládaná data obsahují více číselníků, číselníky jsou zabaleny do zip souboru
	 * 
	 * @param file
	 *            soubor, do kterého se má ukládat
	 * @param data
	 *            číselníky, které se mají ukládat
	 * @throws Exception
	 *             může nastat tuna chyb
	 */
	public static void serializeZIP(File file, ObservableList<Enum> data) throws Exception {
		int count = data.size();

		if (count < 1) {
			// Není co ukládat, přeskakuji
			return;
		}

		if (count == 1) {
			// Ukládáme jeden číselník
			FileWriter fw = new FileWriter(file);
			BufferedWriter bw = new BufferedWriter(fw);

			// Ulozit ciselnik na prvni radek CSV
			Enum enumData = data.get(0);
			bw.write(enumData.serialize());
			bw.newLine();

			// Ulozit polozky ciselniku
			ObservableList<EnumItem> enumItems = enumData.getItems();
			for (EnumItem item : enumItems) {
				bw.write(item.serialize());
				bw.newLine();
			}

			bw.flush();
			bw.close();
			fw.close();

			return;
		}

		// Ukládáme více číselníků
		File folder = file.getParentFile();
		String name = stripExtension(file.getName()) + ".zip";
		ArrayList<File> files = new ArrayList<File>();

		// Pripraveni promennych
		FileWriter fw2 = null;
		BufferedWriter bw2 = null;

		// Pripravime si docasne soubory
		for (Enum enm : data) {
			File tmp = File.createTempFile(String.format("enum_%s_%d", enm.getName(), System.currentTimeMillis()),
					".csv");
			fw2 = new FileWriter(tmp);
			bw2 = new BufferedWriter(fw2);

			// Serializovat objekt typu Enum
			bw2.write(enm.serialize());

			bw2.newLine();

			// Serializovat polozky ciselniku - typ EnumItem
			ObservableList<EnumItem> enumItems = enm.getItems();
			for (EnumItem item : enumItems) {
				bw2.write(item.serialize());
				bw2.newLine();
			}

			// Donuti buffer zapsat do souboru
			bw2.flush();

			// Pridame docasny soubor do seznamu k zazipovani
			files.add(tmp);

		}

		// Uklidime bordel pokud to jde
		try {
			fw2.close();
			bw2.close();
		} catch (Exception e) {
		}

		// Zazipujeme docasne soubory
		File zipFile = new File(folder, name);
		createZip(zipFile, files);

		// Uklizeni - smazani docasnych souboru
		for (File toDelete : files) {
			toDelete.delete();
		}

	}

	/**
	 * Uřízne poslední příponu souboru
	 * 
	 * @param str
	 *            původní text
	 * @return text s uříznutou připonou souboru
	 */
	private static String stripExtension(String str) {

		// Overeni jestli retezec neni null
		if (str == null) {
			return null;
		}

		// Nalezeni pozice posledni tecky
		int pos = str.lastIndexOf(".");

		// Pokud neexistuje zadna tecka, vrat retezec
		if (pos == -1) {
			return str;
		}

		// Jinak vrat retezec bez extension
		return str.substring(0, pos);
	}

	/**
	 * Z daného seznamu souborů vytvoří zip a uloží jej dle parametru zipFile
	 * 
	 * @param zipFile
	 *            název, lokace souboru
	 * @param files
	 *            soubory ke kompresi do zip
	 * 
	 */
	private static void createZip(File zipFile, File[] files) {
		try {
			byte[] buffer = new byte[1024];
			ZipOutputStream out = new ZipOutputStream(new FileOutputStream(zipFile));
			out.setLevel(Deflater.DEFAULT_COMPRESSION);
			for (int i = 0; i < files.length; i++) {
				FileInputStream in = new FileInputStream(files[i]);
				out.putNextEntry(new ZipEntry(files[i].getName()));
				int len;
				while ((len = in.read(buffer)) > 0) {
					out.write(buffer, 0, len);
				}
				out.closeEntry();
				in.close();
			}
			out.close();
		} catch (IllegalArgumentException iae) {
			iae.printStackTrace();
		} catch (FileNotFoundException fnfe) {
			fnfe.printStackTrace();
		} catch (IOException ioe) {
			ioe.printStackTrace();
		}
	}

	/**
	 * Z daného seznamu souborů vytvoří zip a uloží jej dle parametru zipFile
	 * 
	 * @param zipFile
	 *            název, lokace souboru
	 * @param files
	 *            soubory ke kompresi do zip
	 * 
	 */
	private static void createZip(File zipFile, ArrayList<File> files) {
		createZip(zipFile, files.toArray(new File[files.size()]));
	}

	/**
	 * Převede serializovanou formu CSV souborů na objekty a uloží je do daného
	 * listu
	 * 
	 * Vstupní soubor může být samostatný číselník s příponou csv nebo skupina
	 * číselníků v zip souboru
	 * 
	 * @param file
	 *            soubor k deserializaci
	 * @param data
	 *            ukazatel, kam se maji data ukladat
	 * @throws Exception
	 *             může nastat tuna chyb
	 */
	public static void deserializeZIP(File file, ObservableList<Enum> data) throws Exception {
		if (file.isDirectory()) {
			// Nelze cist slozku
			throw new IOException("Cannot read folder " + file.getAbsolutePath());
		}

		if (!file.canRead()) {
			// Nelze cist soubor - chybi prava ke cteni
			throw new IOException("Cannot read file " + file.getAbsolutePath() + " - permissions missing");
		}

		if (!isZipFile(file)) {
			// Soubor není ZIP
			FileReader fr = new FileReader(file);
			BufferedReader br = new BufferedReader(fr);
			String line;

			Enum enm = null;

			while ((line = br.readLine()) != null) {
				if (line.startsWith("Enum;")) {
					enm = Enum.deserialize(line);
				}

				if (line.startsWith("EnumItem;")) {
					// Enum existuje
					if (enm != null) {
						EnumItem enumItem = EnumItem.deserialize(line);
						// Deserializace se povedla
						if (enumItem != null) {
							enm.getItems().add(enumItem);
						}
					}
				}
			}

			// TODO: mozna lepe overovat jestli uz enum neexistuje?
			if (!data.contains(enm)) {

				// Pridat polozku pouze pokud se nacetla
				if (enm != null) {
					data.add(enm);
				}
			}

			br.close();
			fr.close();

			return;
		}

		// Soubor je ZIP
		ZipFile zipFile = new ZipFile(file);
		Enumeration<? extends ZipEntry> entries = zipFile.entries();

		// Priprava hodnot
		BufferedReader br2 = null;
		ZipEntry entry = null;
		InputStream stream = null;
		InputStreamReader reader = null;

		while (entries.hasMoreElements()) {
			entry = entries.nextElement();
			stream = zipFile.getInputStream(entry);
			reader = new InputStreamReader(stream);
			br2 = new BufferedReader(reader);

			String line2;

			Enum enm2 = null;

			while ((line2 = br2.readLine()) != null) {
				if (line2.startsWith("Enum;")) {
					enm2 = Enum.deserialize(line2);
				}

				if (line2.startsWith("EnumItem;")) {
					// Enum existuje
					if (enm2 != null) {
						EnumItem enumItem = EnumItem.deserialize(line2);
						// Deserializace se povedla
						if (enumItem != null) {
							enm2.getItems().add(enumItem);
						}
					}
				}
			}

			// TODO: mozna lepe overovat jestli uz enum neexistuje?
			if (!data.contains(enm2)) {
				// Pridat polozku pouze pokud se nacte
				if (enm2 != null) {
					data.add(enm2);
				}
			}

		}

		// Zavreme resources pokud muzeme
		try {
			zipFile.close();
			br2.close();
			stream.close();
			reader.close();
		} catch (Exception e) {
		}

	}

	/**
	 * Zjisteni, zda je soubor zip na zaklade prvniho intu
	 * 
	 * @param file
	 *            soubor k overeni
	 * @return je nebo neni zip?
	 * @throws IOException
	 *             chyba pri cteni
	 */
	public static boolean isZipFile(File file) throws IOException {
		// Nelze cist slozku
		if (file.isDirectory()) {
			return false;
		}

		// Nejsou prava na cteni
		if (!file.canRead()) {
			throw new IOException("Cannot read file " + file.getAbsolutePath());
		}

		// Soubor je moc maly
		if (file.length() < 4) {
			return false;
		}

		// Kouzlo
		DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(file)));
		int test = in.readInt();
		in.close();
		return test == 0x504b0304;
	}

	public static boolean csvAutoload(File folder) throws Exception {
		// Složka neexistuje, nenačítám nic
		if (!folder.exists()) {
			return false;
		}

		// Jedná se o soubor a ne složku
		if (!folder.isDirectory()) {
			// Pokusíme se získat nadřazenou složku
			folder = folder.getParentFile();
		}

		// Nelze získat nadřazenou složku
		if (!folder.isDirectory()) {
			return false;
		}

		// Projdeme všechny soubory v dané složce
		for (File file : folder.listFiles()) {
			// Vyfiltrujeme ty, co nemají správnou příponu
			String filename = file.getName().toLowerCase();
			if (filename.endsWith(".csv") || filename.endsWith(".zip")) {
				CsvManager.deserializeZIP(file, AppData.enums);
				EnumConflict.solveConflicts();
				EnumConflict.sortEnum();
			}
		}

		return true;

	}
}
