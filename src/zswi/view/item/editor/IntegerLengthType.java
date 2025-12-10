package zswi.view.item.editor;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Seznam moznych delek datove struktury Integer


 */
public enum IntegerLengthType {
    ONE(1), 
    TWO(2), 
    FOUR(4), 
    EIGHT(8);

	/** pocet bytu - delka */
    private final int bytes;

    /**
     * Konstruktor
     * @param bytes pocet bytu
     */
    private IntegerLengthType(int bytes) {
        this.bytes = bytes;
    }

    /**
     * Vrati delku datove struktury Integer v bytech
     * @return delka datove struktury Integer v bytech
     */
    public int getLength() {
    	return bytes;
    }
    
	@Override
	public String toString() {
		return String.valueOf(this.bytes) + " B";
	}
    
	/**
	 * Vrati polozku vyctoveho typu dle delky
	 * @param bytes delka
	 * @return polozku vyctoveho typu
	 */
	public static IntegerLengthType getIntegerLengthType(int bytes) {
		IntegerLengthType lengthType = null;
		for(IntegerLengthType length : getDefaultList()) {
			if(length.getLength() == bytes) {
				lengthType = length;
				break;
			}
		}
		return lengthType;
	}
	
	/**
	 * Vrati seznam moznych delek datove struktury Integer
	 * @return seznam moznych delek datove struktury Integer
	 */
	public static ObservableList<IntegerLengthType> getDefaultList() {
		ObservableList<IntegerLengthType> result = FXCollections.observableArrayList(IntegerLengthType.values());
		return result;
	}
}
