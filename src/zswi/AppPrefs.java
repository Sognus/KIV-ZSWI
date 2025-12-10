package zswi;

import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

/**
 * Nastaveni aplikace
 *
 */

public class AppPrefs {
	
	/** Preference */
	private static Preferences prefs = Preferences.userNodeForPackage(Main.class);

	/** Vrati preference */
	public static Preferences getPrefs() {
		return prefs;
	}	
	
	// KNIHOVNI TRIDA ===========================================================================================================================
	/** Privatni konstruktor knihovni tridy */
	private AppPrefs() {}
	
	// NASTAVENI APLIKACE =======================================================================================================================
	
	/** Smaze vsechna nastaveni aplikace z systemu */
	public static void removeAll() {
		try {
			prefs.clear();
		} catch (BackingStoreException e) {
			e.printStackTrace();
		}
	}
	
	/** Vrati sirku hlavni stage */
	public static double getPrimaryStageX() {
		return prefs.getDouble("PrimaryStageX", 1280);
	}	
	
	/** Nastavi sirku hlavni stage */
	public static void setPrimaryStageX(double width) {
		prefs.putDouble("PrimaryStageX", width);
	}	
	
	/** Smaze sirku hlavni stage */
	public static void removePrimaryStageX() {
			prefs.remove("PrimaryStageX");
	}
	
	/** Vrati vysku hlavni stage */
	public static double getPrimaryStageY() {
		return prefs.getDouble("PrimaryStageY", 768);
	}	
	
	/** Nastavi vysku hlavni stage */
	public static void setPrimaryStageY(double height) {
		prefs.putDouble("PrimaryStageY", height);
	}
	
	/** Smaze vysku hlavni stage */
	public static void removePrimaryStageY() {
		prefs.remove("PrimaryStageY");
	}
	
	// UKLADANI DAT =============================================================================================================================
	
	/** Vrati adresar aplikace */
	public static String getProjectDirectory() {
		return prefs.get("ProjectDirectory", System.getProperty("user.home"));
	}	
	
	/** Nastavi adresar aplikace */
	public static void setProjectDirectory(String value) {
		prefs.put("ProjectDirectory", value);
	}
	
	/** Smaze nastavenou cestu na adresar aplikace */
	public static void removeProjectDirectory() {
		prefs.remove("ProjectDirectory");
	}
	
}
