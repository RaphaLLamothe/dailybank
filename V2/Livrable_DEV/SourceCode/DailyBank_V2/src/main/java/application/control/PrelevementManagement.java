package application.control;

import java.util.ArrayList;

import application.DailyBankApp;
import application.DailyBankState;
import application.tools.EditionMode;
import application.tools.StageManagement;
import application.view.PrelevementManagementViewController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.data.PrelevementAutomatique;
import model.orm.Access_BD_PrelevementAutomatique;
import model.orm.exception.ApplicationException;
import model.orm.exception.DatabaseConnexionException;

public class PrelevementManagement {
    private Stage prStage;
	private DailyBankState dailyBankState;
	private PrelevementManagementViewController prViewController;

	/**
	* Permet de lancer la fenêtre FXML permettant de gestion des prélèvements
	* @param _parentStage : fenêtre parente
	* @param _dbstate : état courant de la base de données
	*/
	public PrelevementManagement(Stage _parentStage, DailyBankState _dbstate) {
		this.dailyBankState = _dbstate;
		try {
			FXMLLoader loader = new FXMLLoader(PrelevementManagementViewController.class.getResource("prelevementmanagement.fxml"));
			BorderPane root = loader.load();

			Scene scene = new Scene(root, root.getPrefWidth() + 50, root.getPrefHeight() + 10);
			scene.getStylesheets().add(DailyBankApp.class.getResource("application.css").toExternalForm());

			this.prStage = new Stage();
			this.prStage.initModality(Modality.WINDOW_MODAL);
			this.prStage.initOwner(_parentStage);
			StageManagement.manageCenteringStage(_parentStage, this.prStage);
			this.prStage.setScene(scene);
			this.prStage.setTitle("Gestion des prélèvements automatiques");
			this.prStage.setResizable(false);

			this.prViewController = loader.getController();
			this.prViewController.initContext(this.prStage, this, _dbstate);

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

    /**
	 * Affiche le dialogue de l'opération réussie
	 */
	public void doPrelevementManagementDialog() {
		this.prViewController.displayDialog();
	}

    /**
	 * Permet la modification d'un prélèvement sauf si erreur
	 * @param pr
	 * @return le prélèvement modifié
	 */
	public PrelevementAutomatique modifierPrelevement(PrelevementAutomatique pr) {
		PrelevementEditorPane pep = new PrelevementEditorPane(this.prStage, this.dailyBankState);
		PrelevementAutomatique result = pep.doPrelevementEditorDialog(pr, EditionMode.MODIFICATION);
		if (result != null) {
			try {
				Access_BD_PrelevementAutomatique ac = new Access_BD_PrelevementAutomatique();
				ac.updatePrelevement(result);
			} catch (DatabaseConnexionException e) {
				ExceptionDialog ed = new ExceptionDialog(this.prStage, this.dailyBankState, e);
				ed.doExceptionDialog();
				result = null;
				this.prStage.close();
			} catch (ApplicationException ae) {
				ExceptionDialog ed = new ExceptionDialog(this.prStage, this.dailyBankState, ae);
				ed.doExceptionDialog();
				result = null;
			}
		}
		return result;
	}

	/**
	 * Crée un nouveau prélèvement sauf si erreur
	 * @return le nouveau prélèvement
	 */
	public PrelevementAutomatique nouveauPrelevement() {
		PrelevementAutomatique prelevement;
		PrelevementEditorPane pep = new PrelevementEditorPane(this.prStage, this.dailyBankState);
		prelevement = pep.doPrelevementEditorDialog(null, EditionMode.CREATION);
		if (prelevement != null) {
			try {
				Access_BD_PrelevementAutomatique ac = new Access_BD_PrelevementAutomatique();

				ac.insertPrelevement(prelevement);
			} catch (DatabaseConnexionException e) {
				ExceptionDialog ed = new ExceptionDialog(this.prStage, this.dailyBankState, e);
				ed.doExceptionDialog();
				this.prStage.close();
				prelevement = null;
			} catch (ApplicationException ae) {
				ExceptionDialog ed = new ExceptionDialog(this.prStage, this.dailyBankState, ae);
				ed.doExceptionDialog();
				prelevement = null;
			}
		}
		return prelevement;
	}

	/**
	 * Supprimer un prélèvement sauf si une erreur se produit.
	 * 
	 * @return Le prélèvement supprimé, ou null en cas d'échec de la suppression.
	 */
	public PrelevementAutomatique supprimerPrelevement(PrelevementAutomatique pfPrelevement) {
		PrelevementAutomatique prelevement = pfPrelevement;
		
		if (prelevement != null) {
			try {
				// Accède à la base de données pour supprimer le prélèvement automatique
				Access_BD_PrelevementAutomatique ac = new Access_BD_PrelevementAutomatique();
				ac.deletePrelevement(prelevement);
				
			} catch (DatabaseConnexionException e) {
				// Gère les erreurs de connexion à la base de données
				ExceptionDialog ed = new ExceptionDialog(this.prStage, this.dailyBankState, e);
				ed.doExceptionDialog();
				this.prStage.close();
				prelevement = null;
			} catch (ApplicationException ae) {
				// Gère les erreurs d'application
				ExceptionDialog ed = new ExceptionDialog(this.prStage, this.dailyBankState, ae);
				ed.doExceptionDialog();
				prelevement = null;
			}
		}
		
		return prelevement;
	}

	/**
	 * Cherche la liste des prélèvements à travers la base de données
	 * @param _numPrelevement 
	 * @param _montant
	 * @param _beneficiaire
	 * @return la liste des prélèvements trouvés
	 */
	public ArrayList<PrelevementAutomatique> getlistePrelevements(int _numPrelevement, int _numCompte, String _beneficiaire, double _montant) {
		ArrayList<PrelevementAutomatique> listePre = new ArrayList<>();
		try {
			// Recherche des prélèvements en BD. cf. AccessPrélèvementAutomatique > getPrelevementsAutomatiques(.)
			// _numPrelevement != -1 => recherche sur numCompte
			// _numPrelevement == -1 et _montant non vide => recherche montant
			// _numPrelevement == -1 et _montant vide => recherche tous les prélèvements

			Access_BD_PrelevementAutomatique ac = new Access_BD_PrelevementAutomatique();
			
			listePre = ac.getPrelevements(_numPrelevement, _numCompte, _montant, _beneficiaire);

		} catch (DatabaseConnexionException e) {
			ExceptionDialog ed = new ExceptionDialog(this.prStage, this.dailyBankState, e);
			ed.doExceptionDialog();
			this.prStage.close();
			listePre = new ArrayList<>();
		} catch (ApplicationException ae) {
			ExceptionDialog ed = new ExceptionDialog(this.prStage, this.dailyBankState, ae);
			ed.doExceptionDialog();
			listePre = new ArrayList<>();
		}
		return listePre;
	}
}
