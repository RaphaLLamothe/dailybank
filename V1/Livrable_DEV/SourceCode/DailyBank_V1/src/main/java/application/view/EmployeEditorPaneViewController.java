package application.view;

import javax.sound.midi.Soundbank;

import application.DailyBankState;
import application.control.ExceptionDialog;
import application.tools.AlertUtilities;
import application.tools.ConstantesIHM;
import application.tools.EditionMode;
import javafx.fxml.FXML;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import model.data.Employe;
import model.orm.exception.ApplicationException;
import model.orm.exception.Order;
import model.orm.exception.Table;

public class EmployeEditorPaneViewController {

	// Etat courant de l'application
	private DailyBankState dailyBankState;

	// Fenêtre physique ou est la scène contenant le fichier xml contrôlé par this
	private Stage containingStage;

	// Données de la fenêtre

	private Employe employeEdite;
	private EditionMode editionMode;
	private Employe employeResultat;

	// Manipulation de la fenêtre

	public void initContext(Stage _containingStage, DailyBankState _dbstate) {
		this.containingStage = _containingStage;
		this.dailyBankState = _dbstate;
		this.configure();
	}

	/*
	 * Configuration de la fenêtre
	 */
	private void configure() {
		this.containingStage.setOnCloseRequest(e -> this.closeWindow(e));
	}


	/**
	 * Affichage de la fenêtre de dialogue
	 * @param employe : employé à afficher
	 * @param mode : mode d'édition
	 * @return l'employé édité
	 */
	public Employe displayDialog(Employe employe, EditionMode mode) {

		this.editionMode = mode;
		if (employe == null) {
			this.employeEdite = new Employe(0, "", "", "", "", "", this.dailyBankState.getEmployeActuel().idAg);
		} else {
			this.employeEdite = new Employe(employe);
		}
		this.employeResultat = null;

		switch (mode) {
			case CREATION:
				this.txtIdEmploye.setDisable(false);
				this.txtNom.setDisable(false);
				this.txtPrenom.setDisable(false);
				this.txtLog.setDisable(false);
				this.txtMDP.setDisable(false);
				this.rbGuichetier.setSelected(true);
				this.rbChefAgence.setSelected(false);
				if (ConstantesIHM.isAdmin(this.dailyBankState.getEmployeActuel())) {
					this.rbGuichetier.setDisable(false);
					this.rbChefAgence.setDisable(false);
				} else {
					this.rbGuichetier.setDisable(true);
					this.rbChefAgence.setDisable(true);
				}
				this.lblMessage.setText("Informations sur le nouveau employé");
				this.butOk.setText("Ajouter");
				this.butCancel.setText("Annuler");
				break;

			case MODIFICATION:
				this.txtIdEmploye.setDisable(false);
				this.txtNom.setDisable(false);
				this.txtPrenom.setDisable(false);
				this.txtLog.setDisable(false);
				this.txtMDP.setDisable(false);

				System.out.println(employe.droitsAccess);

				if (ConstantesIHM.AGENCE_CHEF.equals(employe.droitsAccess)) { // Utilisez .equals pour comparer les chaînes de caractères
					this.rbChefAgence.setSelected(true);
					this.rbGuichetier.setSelected(false);
				} else if (ConstantesIHM.AGENCE_GUICHETIER.equals(employe.droitsAccess)) { // Utilisez .equals pour comparer les chaînes de caractères
					this.rbGuichetier.setSelected(true);
					this.rbChefAgence.setSelected(false);
				}

				if (ConstantesIHM.isAdmin(this.dailyBankState.getEmployeActuel())) {
					this.rbGuichetier.setDisable(false);
					this.rbChefAgence.setDisable(false);
				} else {
					this.rbGuichetier.setDisable(true);
					this.rbChefAgence.setDisable(true);
				}

				this.lblMessage.setText("Informations employé");
				this.butOk.setText("Modifier");
				this.butCancel.setText("Annuler");
				break;

			case SUPPRESSION:
				// ce mode n'est pas utilisé pour les Clients :
				// la suppression d'un client n'existe pas il faut que le chef d'agence
				// bascule son état "Actif" à "Inactif"
				ApplicationException ae = new ApplicationException(Table.NONE, Order.OTHER, "SUPPRESSION EMPLOYÉ NON PREVUE",
						null);
				ExceptionDialog ed = new ExceptionDialog(this.containingStage, this.dailyBankState, ae);
				ed.doExceptionDialog();

				break;
		}

		// Paramétrages spécifiques pour les chefs d'agences
		if (ConstantesIHM.isAdmin(this.dailyBankState.getEmployeActuel())) {
			// rien pour l'instant
		}

		// initialisation du contenu des champs
		this.txtIdEmploye.setText("" + this.employeEdite.idEmploye);
		this.txtNom.setText(this.employeEdite.nom);
		this.txtPrenom.setText(this.employeEdite.prenom);
		this.txtLog.setText(this.employeEdite.login);
		this.txtMDP.setText(this.employeEdite.motPasse);
		this.txtIdAge.setText("" + this.employeEdite.idAg);

		// initialisation des boutons radio (double-check)
		if (ConstantesIHM.AGENCE_CHEF.equals(this.employeEdite.droitsAccess)) {
			this.rbChefAgence.setSelected(true);
			this.rbGuichetier.setSelected(false);
		} else if (ConstantesIHM.AGENCE_GUICHETIER.equals(this.employeEdite.droitsAccess)) {
			this.rbGuichetier.setSelected(true);
			this.rbChefAgence.setSelected(false);
		}

		this.employeResultat = null;

		this.containingStage.showAndWait();
		return this.employeResultat;
	}


	/**
	 * Fermeture de la fenêtre
	 * @param e : événement de fermeture
	 * @return null
	 */
	private Object closeWindow(WindowEvent e) {
		this.doCancel();
		e.consume();
		return null;
	}

	// Attributs de la scene + actions

	@FXML
	private Label lblMessage;
	@FXML
	private TextField txtIdEmploye;
	@FXML
	private TextField txtNom;
	@FXML
	private TextField txtPrenom;
	@FXML
	private TextField txtLog;
	@FXML
	private TextField txtMDP;
	@FXML
	private TextField txtIdAge;
	@FXML
	private RadioButton rbGuichetier;
	@FXML
	private RadioButton rbChefAgence;
	@FXML
	private ToggleGroup actifInactif;
	@FXML
	private Button butOk;
	@FXML
	private Button butCancel;

	@FXML
	
	private void doCancel() {
		this.employeResultat = null;
		this.containingStage.close();
	}

	@FXML
	private void doAjouter() {
		switch (this.editionMode) {
		case CREATION:
			if (this.isSaisieValide()) {
				this.employeResultat = this.employeEdite;
				this.containingStage.close();
			}
			break;
		case MODIFICATION:
			if (this.isSaisieValide()) {
				this.employeResultat = this.employeEdite;
				this.containingStage.close();
			}
			break;
		case SUPPRESSION:
			this.employeResultat = this.employeEdite;
			this.containingStage.close();
			break;
		}

	}

	/*
	 * Vérification de la validité des données saisies
	 */
	private boolean isSaisieValide() {
		this.employeEdite.nom = this.txtNom.getText().trim();
		this.employeEdite.prenom = this.txtPrenom.getText().trim();
		this.employeEdite.login = this.txtLog.getText().trim();
		this.employeEdite.motPasse = this.txtMDP.getText().trim();
		if (this.rbGuichetier.isSelected()) {
			this.employeEdite.droitsAccess = ConstantesIHM.AGENCE_GUICHETIER;
		} else {
			this.employeEdite.droitsAccess = ConstantesIHM.AGENCE_CHEF;
		}

		// on vérifie que les champs obligatoires de nom et prénom ne sont pas vides
		if (this.employeEdite.nom.isEmpty()) {
			AlertUtilities.showAlert(this.containingStage, "Erreur de saisie", null, "Le nom ne doit pas être vide",
					AlertType.WARNING);
			this.txtNom.requestFocus();
			return false;
		}
		if (this.employeEdite.prenom.isEmpty()) {
			AlertUtilities.showAlert(this.containingStage, "Erreur de saisie", null, "Le prénom ne doit pas être vide",
					AlertType.WARNING);
			this.txtPrenom.requestFocus();
			return false;
		}

		// on vérifie que les champs obligatoires de login et mot de passe ne sont pas vides
		if (this.employeEdite.login.isEmpty()) {
			AlertUtilities.showAlert(this.containingStage, "Erreur de saisie", null, "Le login ne doit pas être vide",
					AlertType.WARNING);
			this.txtPrenom.requestFocus();
			return false;
		}
		if (this.employeEdite.motPasse.isEmpty()) {
			AlertUtilities.showAlert(this.containingStage, "Erreur de saisie", null, "Le mot de passe ne doit pas être vide",
					AlertType.WARNING);
			this.txtPrenom.requestFocus();
			return false;
		}


		return true;
	}
}
