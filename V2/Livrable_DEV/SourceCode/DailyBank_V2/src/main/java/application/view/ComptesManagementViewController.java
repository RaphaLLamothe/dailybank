package application.view;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

import application.DailyBankState;
import application.control.ComptesManagement;
import application.control.GestionPDF;
import application.tools.AlertUtilities;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import model.data.Client;
import model.data.CompteCourant;

import java.awt.Desktop;

public class ComptesManagementViewController {

	// Etat courant de l'application
	private DailyBankState dailyBankState;

	// Contrôleur de Dialogue associé à ComptesManagementController
	private ComptesManagement cmDialogController;

	// Fenêtre physique ou est la scène contenant le fichier xml contrôlé par this
	private Stage containingStage;

	// Données de la fenêtre
	private Client clientDesComptes;
	private ObservableList<CompteCourant> oListCompteCourant;

	Desktop desktop = Desktop.getDesktop();  

	// Manipulation de la fenêtre
	public void initContext(Stage _containingStage, ComptesManagement _cm, DailyBankState _dbstate, Client client) {
		this.cmDialogController = _cm;
		this.containingStage = _containingStage;
		this.dailyBankState = _dbstate;
		this.clientDesComptes = client;
		this.configure();
	}

	/**
	 * Configuration de la fenêtre
	 */
	private void configure() {
		String info;

		this.containingStage.setOnCloseRequest(e -> this.closeWindow(e));

		this.oListCompteCourant = FXCollections.observableArrayList();
		this.lvComptes.setItems(this.oListCompteCourant);
		this.lvComptes.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		this.lvComptes.getFocusModel().focus(-1);
		this.lvComptes.getSelectionModel().selectedItemProperty().addListener(e -> this.validateComponentState());

		info = this.clientDesComptes.nom + "  " + this.clientDesComptes.prenom + "  (id : "
				+ this.clientDesComptes.idNumCli + ")";
		this.lblInfosClient.setText(info);

		this.loadList();
		this.validateComponentState();
	}

	/**
	 * Affichage de la fenêtre de dialogue
	 */
	public void displayDialog() {
		this.containingStage.showAndWait();
	}

	// Gestion du stage
	private Object closeWindow(WindowEvent e) {
		this.doCancel();
		e.consume();
		return null;
	}

	// Attributs de la scene + actions

	@FXML
	private Label lblInfosClient;
	@FXML
	private ListView<CompteCourant> lvComptes;
	@FXML
	private Button btnVoirOpes;
	@FXML
	private Button btnSupprCompte;
	@FXML
	private Button btnPDF;
	@FXML
	private Button btnClotCompte;

	private GestionPDF pdf;

	@FXML
	private void doCancel() {
		this.containingStage.close();
	}

	@FXML
	public void générerPDF() throws IOException{
		int selectedIndice = this.lvComptes.getSelectionModel().getSelectedIndex();
		CompteCourant cpt = this.oListCompteCourant.get(selectedIndice);
		pdf.setNumCompte(cpt.idNumCompte);
		File fichier = pdf.creationPDF();
		desktop.open(fichier);
	}

	@FXML
	private void doVoirOperations() {
		int selectedIndice = this.lvComptes.getSelectionModel().getSelectedIndex();
		if (selectedIndice >= 0) {
			CompteCourant cpt = this.oListCompteCourant.get(selectedIndice);
			this.cmDialogController.gererOperationsDUnCompte(cpt);
		}
		this.loadList();
		this.validateComponentState();
	}

	@FXML
private void doSupprimerCompte() {
    try {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("verificationsuppressioncompte.fxml"));
        VBox root = loader.load();

        VerificationSuppressionCompteViewController SuppCompteController = loader.getController();

		int selectedIndice = this.lvComptes.getSelectionModel().getSelectedIndex();
        CompteCourant compte = this.oListCompteCourant.get(selectedIndice);

		SuppCompteController.setCompteCourant(compte);
		SuppCompteController.setComptesManagement(cmDialogController);

        Stage dialogStage = new Stage();
        dialogStage.setTitle("Confirmation de Suppression");
        dialogStage.initModality(Modality.WINDOW_MODAL);
        dialogStage.initOwner(this.containingStage);
        dialogStage.setScene(new Scene(root));
        dialogStage.showAndWait();

		SuppCompteController.setStage(dialogStage);
        loadList();
    } catch (IOException e) {
        e.printStackTrace();
    }
}



	@FXML
	private void doCloturerCompte() {
		int selectedIndice = this.lvComptes.getSelectionModel().getSelectedIndex();
		if (selectedIndice >= 0) {
			CompteCourant cpt = this.oListCompteCourant.get(selectedIndice);
			if (cpt.solde == 0){
				cpt.estCloture = "O";
				this.cmDialogController.cloturerCompte(cpt);
			}
			else {
				AlertUtilities.showAlert(this.containingStage, "Erreur clôture compte", null, "Le compte doit avoir un solde égal à 0 pour être clôturé",
				AlertType.WARNING);
			}
		}
		this.validateComponentState();
		loadList();
	}

	@FXML
	private void doNouveauCompte() {
		CompteCourant compte = this.cmDialogController.creerNouveauCompte();
		if (compte != null) {
			this.oListCompteCourant.add(compte);
		}
	}

	private void loadList() {
		ArrayList<CompteCourant> listeCpt;
		listeCpt = this.cmDialogController.getComptesDunClient();
		this.oListCompteCourant.clear();
		this.oListCompteCourant.addAll(listeCpt);
		validateComponentState();
	}

	/**
	 * Validation de l'état des composants
	 */
	private void validateComponentState() {
		int selectedIndice = this.lvComptes.getSelectionModel().getSelectedIndex();
		this.btnPDF.setDisable(true);
		this.btnVoirOpes.setDisable(true);
		this.btnClotCompte.setDisable(true);
		this.btnSupprCompte.setDisable(true);
		if (selectedIndice >= 0) {
			CompteCourant compte = this.oListCompteCourant.get(selectedIndice);
			this.btnVoirOpes.setDisable(false);
			this.btnPDF.setDisable(false);
			this.btnSupprCompte.setDisable(false);
			if(!compte.estCloture.equals("O")) {
				this.btnClotCompte.setDisable(false);
			}
		}
	}
}
