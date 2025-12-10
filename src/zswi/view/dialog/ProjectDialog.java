package zswi.view.dialog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.controlsfx.control.textfield.AutoCompletionBinding;
import org.controlsfx.control.textfield.CustomTextField;
import org.controlsfx.control.textfield.TextFields;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import zswi.AppData;
import zswi.model.Project;
import zswi.util.localization.Messages;

/**
 * Dialog pri zalozeni a uprave projektu
 */
@SuppressWarnings("rawtypes")
public class ProjectDialog extends Dialog {

	/** textove pole nazvu projektu */
	private TextField nameTF;

	/** textove pole jazyka projektu */
	private CustomTextField languageTF;

	/** potvrzujici tlacitko */
	private ButtonType buttonTypeOK;

	/** stornovaci tlacitko */
	private ButtonType buttonTypeClose;

	/** projekt */
	private Project project = null;

	/** zadan validni jazyk */
	private BooleanProperty validLanguage = new SimpleBooleanProperty(true);
	
	/** platne iso kody jazyku */
	private List<String> isoLanguages = new ArrayList<>(Arrays.asList(Locale.getISOLanguages()));
	
	/**
	 * Otevre dialog pro zalozeni projektu
	 */
	public static Project showDialog() {
		return showDialog(null);
	}

	/**
	 * Otevre dialog pro upravu projektu
	 */
	public static Project showDialog(Project project) {
		ProjectDialog instance = new ProjectDialog();
		instance.setProject(project);
		instance.initialize();
		return instance.showDialogWindow();
	}

	/**
	 * Inicializace
	 */
	private void initialize() {
		nameTF = new TextField();
		languageTF = new CustomTextField();
		// novy projekt
		if (project == null) {
			nameTF.setText(Messages.getText("newProject"));
			languageTF.setText(Messages.getLanguage().getLanguage());
			buttonTypeOK = new ButtonType(Messages.getText("create"), ButtonData.OK_DONE);
		// prejmenovani projektu
		} else {
			nameTF.setText(project.getName(AppData.getLanguage()));
			languageTF.setText(AppData.getLanguage());
			buttonTypeOK = new ButtonType(Messages.getText("rename"), ButtonData.OK_DONE);
		}
		// tlacitko zrusit
		buttonTypeClose = new ButtonType(Messages.getText("close"), ButtonData.CANCEL_CLOSE);
		// jazyk projektu
		AutoCompletionBinding<String> auto = TextFields.bindAutoCompletion(languageTF, FXCollections.observableArrayList(isoLanguages));
		languageTF.textProperty().addListener((observable, oldValue, newValue) -> {
			validLanguage.set(isoLanguages.stream().anyMatch(s -> s.equals(languageTF.getText())));
			if(!validLanguage.get()) {
				languageTF.setStyle("-fx-base: #C0392B;");
			} else {
				languageTF.setStyle(null);
			}
			});
		// zablokovani tlacitka OK pri neplatnem jazyku
		validLanguage.addListener((observable, oldValue, newValue) -> {
			getDialogPane().lookupButton(buttonTypeOK).setDisable(!newValue);
		});
	}

	/**
	 * Obsah okna
	 * @return obsah okna
	 */
	public Node getContent() {
		AnchorPane anchorPane = new AnchorPane();
		GridPane gridPane = new GridPane();
		Label nameLabel = new Label(Messages.getText("name") + ":");
		Label languageLabel = new Label(Messages.getText("language") + ":");
		gridPane.add(nameLabel, 0, 0, 1, 1);
		gridPane.add(nameTF, 1, 0, 1, 1);
		gridPane.add(languageLabel, 0, 1, 1, 1);
		gridPane.add(languageTF, 1, 1, 1, 1);

		GridPane.setHgrow(nameTF, Priority.ALWAYS);
		GridPane.setHgrow(languageTF, Priority.ALWAYS);

		gridPane.setHgap(5D);
		gridPane.setVgap(5D);
		gridPane.setPadding(new Insets(5D, 5D, 5D, 5D));
		anchorPane.getChildren().add(gridPane);

		return (Node) anchorPane;
	}

	/**
	 * Zobrazeni okna dialogu
	 */
	private Project showDialogWindow() {
		if (project == null) {
			setTitle(Messages.getText("newProject"));
		} else {
			setTitle(Messages.getText("renameProject"));
		}
		setHeaderText(null);
		getDialogPane().setContent(getContent());
		getDialogPane().getChildren().stream().filter(node -> node instanceof Label)
				.forEach(node -> ((Label) node).setMinHeight(Region.USE_PREF_SIZE));
		getDialogPane().getButtonTypes().setAll(buttonTypeClose, buttonTypeOK);

		@SuppressWarnings("unchecked")
		Optional<ButtonType> result = showAndWait();

		if(result.get() == buttonTypeOK) {
			// zalozeni noveho projektu, je-li to treba
			if (project == null) {
				project = new Project();
			}
			// nazev projektu
			project.setName(languageTF.getText(), nameTF.getText());
			// nazev hlavniho pohledu
			project.getRoot().setName(languageTF.getText(), nameTF.getText());
			// nastaveni jazyka projektu
			AppData.setLanguage(languageTF.getText());
		}
		return project;
	}

	/**
	 * Vrati projekt
	 * @return projekt
	 */
	public Project getProject() {
		return project;
	}

	/**
	 * Nastavi projekt
	 * @param project projekt
	 */
	public void setProject(Project project) {
		this.project = project;
	}

}
