package zswi.model;

import javafx.collections.ObservableList;

/**
 * Pojmenovatelny
 */
public interface Nameable {

	public ObservableList<Name> getNames();
	
	public String getName(String language);

	public void setName(String language, String name);
	
}
