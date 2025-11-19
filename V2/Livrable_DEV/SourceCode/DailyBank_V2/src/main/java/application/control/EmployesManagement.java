package application.control;

import java.util.ArrayList;

import application.DailyBankApp;
import application.DailyBankState;
import application.tools.EditionMode;
import application.tools.StageManagement;
import application.view.EmployesManagementViewController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.data.Employe;
import model.orm.Access_BD_Employe;
import model.orm.exception.ApplicationException;
import model.orm.exception.DatabaseConnexionException;

/**
 * Classe permettant d'ouvrir la fenêtre de gestion des employés
 */
public class EmployesManagement {

	private Stage emStage;
	private DailyBankState dailyBankState;
	private EmployesManagementViewController emViewController;

	/**
	* Permet de lancer la fenêtre FXML permettant de gestion des employés
	* @param _parentStage : fenêtre parente
	* @param _dbstate : état courant de la base de données
	*/
	public EmployesManagement(Stage _parentStage, DailyBankState _dbstate) {
		this.dailyBankState = _dbstate;
		try {
			FXMLLoader loader = new FXMLLoader(EmployesManagementViewController.class.getResource("employesmanagement.fxml"));
			BorderPane root = loader.load();

			Scene scene = new Scene(root, root.getPrefWidth() + 50, root.getPrefHeight() + 10);
			scene.getStylesheets().add(DailyBankApp.class.getResource("application.css").toExternalForm());

			this.emStage = new Stage();
			this.emStage.initModality(Modality.WINDOW_MODAL);
			this.emStage.initOwner(_parentStage);
			StageManagement.manageCenteringStage(_parentStage, this.emStage);
			this.emStage.setScene(scene);
			this.emStage.setTitle("Gestion des employés");
			this.emStage.setResizable(false);

			this.emViewController = loader.getController();
			this.emViewController.initContext(this.emStage, this, _dbstate);

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * Affiche le dialogue de l'opération réussie
	 */
	public void doEmployeManagementDialog() {
		this.emViewController.displayDialog();
	}

	/**
	 * Permet la modification d'un employé sauf si erreur
	 * @param em
	 * @return l'employé modifié
	 */
	public Employe modifierEmploye(Employe em) {
		EmployeEditorPane eep = new EmployeEditorPane(this.emStage, this.dailyBankState);
		Employe result = eep.doEmployeEditorDialog(em, EditionMode.MODIFICATION);
		if (result != null) {
			try {
				Access_BD_Employe ac = new Access_BD_Employe();
				ac.updateEmploye(result);
			} catch (DatabaseConnexionException e) {
				ExceptionDialog ed = new ExceptionDialog(this.emStage, this.dailyBankState, e);
				ed.doExceptionDialog();
				result = null;
				this.emStage.close();
			} catch (ApplicationException ae) {
				ExceptionDialog ed = new ExceptionDialog(this.emStage, this.dailyBankState, ae);
				ed.doExceptionDialog();
				result = null;
			}
		}
		return result;
	}

	/**
	 * Crée un nouveau employé sauf si erreur
	 * @return le nouveau employé
	 */
	public Employe nouveauEmploye() {
		Employe employe;
		EmployeEditorPane eep = new EmployeEditorPane(this.emStage, this.dailyBankState);
		employe = eep.doEmployeEditorDialog(null, EditionMode.CREATION);
		if (employe != null) {
			try {
				Access_BD_Employe ac = new Access_BD_Employe();

				ac.insertEmploye(employe);
			} catch (DatabaseConnexionException e) {
				ExceptionDialog ed = new ExceptionDialog(this.emStage, this.dailyBankState, e);
				ed.doExceptionDialog();
				this.emStage.close();
				employe = null;
			} catch (ApplicationException ae) {
				ExceptionDialog ed = new ExceptionDialog(this.emStage, this.dailyBankState, ae);
				ed.doExceptionDialog();
				employe = null;
			}
		}
		return employe;
	}

	/**
	 * Supprimer un employé sauf si une erreur se produit.
	 * 
	 * @return L'employé supprimé, ou null en cas d'échec de la suppression.
	 */
	public Employe supprimerEmploye(Employe pfEmploye) {
		Employe employe = pfEmploye;
		
		if (employe != null) {
			try {
				// Accède à la base de données pour supprimer l'employé
				Access_BD_Employe ac = new Access_BD_Employe();
				ac.deleteEmploye(employe);
				
			} catch (DatabaseConnexionException e) {
				// Gère les erreurs de connexion à la base de données
				ExceptionDialog ed = new ExceptionDialog(this.emStage, this.dailyBankState, e);
				ed.doExceptionDialog();
				this.emStage.close();
				employe = null;
			} catch (ApplicationException ae) {
				// Gère les erreurs d'application
				ExceptionDialog ed = new ExceptionDialog(this.emStage, this.dailyBankState, ae);
				ed.doExceptionDialog();
				employe = null;
			}
		}
		
		return employe;
	}

	/**
	 * Cherche la liste des employés à travers la base de données
	 * @param _numEmploye 
	 * @param _debutNom
	 * @param _debutPrenom
	 * @return la liste des employés trouvés
	 */
	public ArrayList<Employe> getlisteEmployes(int _numEmploye, String _debutNom, String _debutPrenom) {
		ArrayList<Employe> listeEmp = new ArrayList<>();
		try {
			// Recherche des employés en BD. cf. AccessEmploye > getEmployes(.)
			// numEmploye != -1 => recherche sur numCompte
			// numEmploye == -1 et debutNom non vide => recherche nom/prenom
			// numEmploye == -1 et debutNom vide => recherche tous les employés

			Access_BD_Employe ac = new Access_BD_Employe();
			listeEmp = ac.getEmployes(this.dailyBankState.getEmployeActuel().idAg, _numEmploye, _debutNom, _debutPrenom);

		} catch (DatabaseConnexionException e) {
			ExceptionDialog ed = new ExceptionDialog(this.emStage, this.dailyBankState, e);
			ed.doExceptionDialog();
			this.emStage.close();
			listeEmp = new ArrayList<>();
		} catch (ApplicationException ae) {
			ExceptionDialog ed = new ExceptionDialog(this.emStage, this.dailyBankState, ae);
			ed.doExceptionDialog();
			listeEmp = new ArrayList<>();
		}
		return listeEmp;
	}
}