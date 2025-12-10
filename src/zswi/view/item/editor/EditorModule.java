package zswi.view.item.editor;

/**
 * Polozka editoru datove struktury


 */
public interface EditorModule {

	/**
	 * Vrati, zdali je mozne provest ulozeni
	 * @return je mozne provest ulozeni
	 */
	public boolean isSavePossible();
	
	/**
	 * Ulozeni
	 */
	public void save();
	
}
