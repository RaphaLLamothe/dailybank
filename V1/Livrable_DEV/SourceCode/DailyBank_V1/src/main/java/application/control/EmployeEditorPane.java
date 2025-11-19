package application.control;

import application.DailyBankApp;
import application.DailyBankState;
import application.tools.EditionMode;
import application.tools.StageManagement;
import application.view.EmployeEditorPaneViewController;
import application.view.EmployesManagementViewController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.data.Employe;

/**
 * Classe permettant de générer la fenêtre pour éditer et créer un employé
 */
public class EmployeEditorPane {

	private Stage eepStage;
	private EmployeEditorPaneViewController eepViewController;
	private DailyBankState dailyBankState;

	/**
	 * Permet de lancer la fenêtre FXML permettant la création ou la modification d'employé
	 * @param _parentStage : fenêtre parente
	 * @param _dbstate : état courant de la base de données
	 */
	public EmployeEditorPane(Stage _parentStage, DailyBankState _dbstate) {
		this.dailyBankState = _dbstate;
		try {
			FXMLLoader loader = new FXMLLoader(EmployesManagementViewController.class.getResource("employeeditorpane.fxml"));
			BorderPane root = loader.load();

			Scene scene = new Scene(root, root.getPrefWidth() + 20, root.getPrefHeight() + 10);
			scene.getStylesheets().add(DailyBankApp.class.getResource("application.css").toExternalForm());

			this.eepStage = new Stage();
			this.eepStage.initModality(Modality.WINDOW_MODAL);
			this.eepStage.initOwner(_parentStage);
			StageManagement.manageCenteringStage(_parentStage, this.eepStage);
			this.eepStage.setScene(scene);
			this.eepStage.setTitle("Gestion d'un employé");
			this.eepStage.setResizable(false);

			this.eepViewController = loader.getController();
			this.eepViewController.initContext(this.eepStage, this.dailyBankState);

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * Affiche le dialogue de l'opération réussie
	 * @param employe : employé concerné
	 * @param em : mode d'édition
	 * @return fenêtre d'édition du client 
	 */
	public Employe doEmployeEditorDialog(Employe employe, EditionMode em) {
		return this.eepViewController.displayDialog(employe, em);
	}
}
