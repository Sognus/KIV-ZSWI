package zswi.view.dialog;

import org.controlsfx.control.textfield.CustomTextField;

import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

public class EnumIDDialog extends Dialog<Long> {

	private CustomTextField enumIDField;
	private String promptText = "ID";
	private long longValue = -1;
	
	/** zadano validni ID */
	private BooleanProperty validIDNumber = new SimpleBooleanProperty(false);
	
	public EnumIDDialog() {
		setTitle(super.getTitle());
		setHeaderText(super.getHeaderText());
	    getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
	
	    enumIDField = new CustomTextField();
	    enumIDField.setPromptText(promptText);
	
	    HBox hBox = new HBox();
	    hBox.getChildren().add(enumIDField);
	    hBox.setPadding(new Insets(20));
	
	    HBox.setHgrow(enumIDField, Priority.ALWAYS);
	
	    getDialogPane().setContent(hBox);
	
	    Platform.runLater(() -> enumIDField.requestFocus());
	
	    enumIDField.textProperty().addListener((observable, oldValue, newValue) -> {
	    	if(isValidID()) {
	    		longValue = Long.valueOf(enumIDField.getText());
	    		enumIDField.setStyle(null);
	    		validIDNumber.set(true);
	    	} else {
	    		enumIDField.setStyle("-fx-base: #C0392B;");
	    		validIDNumber.set(false);
	    	}
			});
	    // zablokovani tlacitka OK pri neplatnem ID
	    validIDNumber.addListener((observable, oldValue, newValue) -> {
			getDialogPane().lookupButton(ButtonType.OK).setDisable(!newValue);
		});
	    
	    setResultConverter(dialogButton -> {
	    	if (dialogButton == ButtonType.OK) {
	    		return longValue;
	    	}
	    	return null;
	    });
	}

	/** kontrola hodnoty ID */
	private boolean isValidID() {
		boolean valid = true;
		
		try{
    		long value = Long.valueOf(enumIDField.getText());
    		if(value < 0) {
    			valid = false;
    		}
    	} catch (Exception e) {
    		valid = false;
    	}
		return valid;
	}
	
	public void setEnumID(long id) {
		this.longValue = id;
		this.enumIDField.setText(String.valueOf(id));
		
	}

	public void setPromptText(String promptText) {
		this.promptText = promptText;
		this.enumIDField.setPromptText(promptText);
	}
	
	public CustomTextField getEnumIDField() {
		return enumIDField;
	}
}
