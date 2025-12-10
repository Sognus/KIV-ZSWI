package zswi.view.dialog;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

public class PasswordDialog extends Dialog<String> {

	private PasswordField passwordField;
	private String promptText = "Password";
	
	public PasswordDialog() {
		setTitle(super.getTitle());
		setHeaderText(super.getHeaderText());
	    getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
	
	    passwordField = new PasswordField();
	    passwordField.setPromptText(promptText);
	
	    HBox hBox = new HBox();
	    hBox.getChildren().add(passwordField);
	    hBox.setPadding(new Insets(20));
	
	    HBox.setHgrow(passwordField, Priority.ALWAYS);
	
	    getDialogPane().setContent(hBox);
	
	    Platform.runLater(() -> passwordField.requestFocus());
	
	    setResultConverter(dialogButton -> {
	    	if (dialogButton == ButtonType.OK) {
	    		return passwordField.getText();
	    	}
	    	return null;
	    });
	}
	
	public void setPromptText(String promptText) {
		this.promptText = promptText;
		this.passwordField.setPromptText(promptText);
	}
	
	public PasswordField getPasswordField() {
		return passwordField;
	}
}
