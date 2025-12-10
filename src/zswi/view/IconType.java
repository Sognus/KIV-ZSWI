package zswi.view;

import javafx.scene.image.Image;

/**
 * Ikony aplikace
 *
 */
public enum IconType {
	PASSWORD_64(new Image("/icons/icon-password-64.png")),
	PENCIL_BLUE_16(new Image("/icons/icon-pencil-blue-16.png")),
	PENCIL_BLUE_32(new Image("/icons/icon-pencil-blue-32.png")),
	PENCIL_GREEN_16(new Image("/icons/icon-pencil-green-16.png")),
	PENCIL_GREEN_32(new Image("/icons/icon-pencil-green-32.png")),
	PENCIL_RED_16(new Image("/icons/icon-pencil-red-16.png")),
	PENCIL_RED_32(new Image("/icons/icon-pencil-red-32.png")),
	PENCIL_CELLO_16(new Image("/icons/icon-pencil-cello-16.png")),
	PENCIL_CELLO_32(new Image("/icons/icon-pencil-cello-32.png")),
	DECIMAL_16(new Image("/icons/icon-dec-16.png")),
	HEXADECIMAL_16(new Image("/icons/icon-hex-16.png")),
	DATA_INT_20(new Image("/icons/icon-data-int-20.png")),
	DATA_NULL_20(new Image("/icons/icon-data-null-20.png")),
	DATA_FLOAT_20(new Image("/icons/icon-data-float-20.png")),
	DATA_DOUBLE_20(new Image("/icons/icon-data-double-20.png")),
	DATA_BIT_20(new Image("/icons/icon-data-bit-20.png")),
	DATA_STRING_20(new Image("/icons/icon-data-string-20.png")),
	DATA_ENUM_20(new Image("/icons/icon-data-enum-20.png")),
	DATA_BOOLEAN_20(new Image("/icons/icon-data-boolean-20.png")),
	DATA_DATE_20(new Image("/icons/icon-data-date-20.png")),
	DATA_DATETIME_20(new Image("/icons/icon-data-datetime-20.png")),
	DATA_TIME_20(new Image("/icons/icon-data-time-20.png")),
	EDIT_64(new Image("/icons/icon-edit-64.png")),
	DELETE_16(new Image("/icons/icon-delete-16.png")),
	NEW_24(new Image("/icons/icon-new-24.png")),
	NEW_32(new Image("/icons/icon-new-32.png"));
	
	/** ikona */
	Image icon;
	
	/**
	 * Konstruktor
	 * @param icon ikona
	 */
	private IconType(Image icon) {
		this.icon = icon;
	}

	/**
	 * Vrati ikonu
	 * @return ikona
	 */
	public Image get() {
		return icon;
	}
	
}
