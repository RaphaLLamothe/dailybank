package application.view;

import java.util.Locale;

import application.DailyBankState;
import application.tools.AlertUtilities;
import application.tools.CategorieOperation;
import application.tools.ConstantesIHM;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.GridPane;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import model.data.CompteCourant;
import model.data.Operation;
import model.data.Virement;
import model.orm.Access_BD_CompteCourant;
import model.orm.exception.DataAccessException;
import model.orm.exception.DatabaseConnexionException;
import model.orm.exception.RowNotFoundOrTooManyRowsException;
import model.data.Operation;

public class OperationEditorPaneViewController {

	// Etat courant de l'application
	private DailyBankState dailyBankState;

	// Fenêtre physique ou est la scène contenant le fichier xml contrôlé par this
	private Stage containingStage;

	// Données de la fenêtre
	private CategorieOperation categorieOperation;
	private CompteCourant compteEdite;
	private Operation operationResultat;
	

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
	 * 
	 * @param cpte : compte à afficher
	 * @param mode : mode d'édition
	 * @return l'opération effectuée
	 */
	public Operation displayDialog(CompteCourant cpte, CategorieOperation mode) {
		this.categorieOperation = mode;
		this.compteEdite = cpte;

		switch (mode) {
		case DEBIT:

			String info = "Cpt. : " + this.compteEdite.idNumCompte + "  "
					+ String.format(Locale.ENGLISH, "%12.02f", this.compteEdite.solde) + "  /  "
					+ String.format(Locale.ENGLISH, "%8d", this.compteEdite.debitAutorise);
			this.lblMessage.setText(info);

			this.btnOk.setText("Effectuer Débit");
			this.btnCancel.setText("Annuler débit");

			ObservableList<String> listTypesOpesPossibles = FXCollections.observableArrayList();
			listTypesOpesPossibles.addAll(ConstantesIHM.OPERATIONS_DEBIT_GUICHET);

			this.cbTypeOpe.setItems(listTypesOpesPossibles);
			this.cbTypeOpe.getSelectionModel().select(0);
			break;
		case CREDIT:
			String infoC = "Cpt. : " + this.compteEdite.idNumCompte + "  "
					+ String.format(Locale.ENGLISH, "%12.02f", this.compteEdite.solde) + "  /  "
					+ String.format(Locale.ENGLISH, "%8d", this.compteEdite.debitAutorise);
			this.lblMessage.setText(infoC);

			this.btnOk.setText("Effectuer Crédit");
			this.btnCancel.setText("Annuler crédit");

			ObservableList<String> listTypesOpesPossiblesC = FXCollections.observableArrayList();
			listTypesOpesPossiblesC.addAll(ConstantesIHM.OPERATIONS_CREDIT_GUICHET);

			this.cbTypeOpe.setItems(listTypesOpesPossiblesC);
			this.cbTypeOpe.getSelectionModel().select(0);	
			break;
		
		case VIREMENT:


			String infoV = "Cpt. : " + this.compteEdite.idNumCompte + "  "
					+ String.format(Locale.ENGLISH, "%12.02f", this.compteEdite.solde) + "  /  "
					+ String.format(Locale.ENGLISH, "%8d", this.compteEdite.debitAutorise);

			
			this.lblMessage.setText(infoV);

			// on set le label à la troisième ligne de la grille pour indiquer qu'il faut saisir l'ID du compte cible
			// j'ai essayé de mettre le montant et le compte cible sur la même ligne mais il n'y a pas assez de place au niveau de x
			this.chooseOptionGP.addRow(2, compteCibleLabel);

			// on positionne le label du comtpe cible à droite sinon il y a un espace vide à droite avant le textfield
			// j'arrive pas à le mettre à droite
			compteCibleLabel.setAlignment(Pos.TOP_RIGHT);

			// donc idem on ajoute un textfield pour saisir l'ID compte cible
			this.chooseOptionGP.addRow(2, new TextField());

			// les boutons de validation et d'annulation
			this.btnOk.setText("Effectuer Virement");
			this.btnCancel.setText("Annuler Virement");

			ObservableList<String> listTypesOpesPossiblesV = FXCollections.observableArrayList();
			listTypesOpesPossiblesV.addAll(ConstantesIHM.OPERATIONS_VIREMENT_GUICHET);

			this.cbTypeOpe.setItems(listTypesOpesPossiblesV);
			this.cbTypeOpe.getSelectionModel().select(0);	

			break;

			case DEBITEX:

			String infoD = "Cpt. : " + this.compteEdite.idNumCompte + "  "
					+ String.format(Locale.ENGLISH, "%12.02f", this.compteEdite.solde) + "  /  "
					+ String.format(Locale.ENGLISH, "%8d", this.compteEdite.debitAutorise);
			this.lblMessage.setText(infoD);

			this.btnOk.setText("Effectuer Débit Exceptionnel");
			this.btnCancel.setText("Annuler débit");

			ObservableList<String> listTypesOpesPossiblesD = FXCollections.observableArrayList();
			listTypesOpesPossiblesD.addAll(ConstantesIHM.OPERATIONS_DEBITEX_CHEF);

			this.cbTypeOpe.setItems(listTypesOpesPossiblesD);
			this.cbTypeOpe.getSelectionModel().select(0);
			break;
		}

		// Paramétrages spécifiques pour les chefs d'agences
		if (ConstantesIHM.isAdmin(this.dailyBankState.getEmployeActuel())) {
		}

		this.operationResultat = null;
		this.cbTypeOpe.requestFocus();

		this.containingStage.showAndWait();
		return this.operationResultat;
	}

	// Gestion du stage
	private Object closeWindow(WindowEvent e) {
		this.doCancel();
		e.consume();
		return null;
	}

	// Attributs de la scene
	Label compteCibleLabel = new Label("ID Compte Cible"); // on crée un label pour le compte cible

	// Attributs de la scene + actions

	@FXML
	private Label lblMessage;
	@FXML
	private Label lblMontant;
	@FXML
	private ComboBox<String> cbTypeOpe;
	@FXML
	private TextField txtMontant;
	@FXML
	private GridPane chooseOptionGP; // ID du GridPane
	@FXML
	private Button btnOk;
	@FXML
	private Button btnCancel;

	@FXML
	private void doCancel() {
		this.operationResultat = null;
		this.containingStage.close();
	}

	@FXML
	private void doAjouter() {
		switch (this.categorieOperation) {
		case DEBIT:
			// règles de validation d'un débit :
			// - le montant doit être un nombre valide
			// - et si l'utilisateur n'est pas chef d'agence,
			// - le débit ne doit pas amener le compte en dessous de son découvert autorisé
			double montant;

			this.txtMontant.getStyleClass().remove("borderred");
			this.lblMontant.getStyleClass().remove("borderred");
			this.lblMessage.getStyleClass().remove("borderred");
			String info = "Cpt. : " + this.compteEdite.idNumCompte + "  "
					+ String.format(Locale.ENGLISH, "%12.02f", this.compteEdite.solde) + "  /  "
					+ String.format(Locale.ENGLISH, "%8d", this.compteEdite.debitAutorise);
			this.lblMessage.setText(info);

			try {
				montant = Double.parseDouble(this.txtMontant.getText().trim());
				if (montant <= 0)
					throw new NumberFormatException();
			} catch (NumberFormatException nfe) {
				this.txtMontant.getStyleClass().add("borderred");
				this.lblMontant.getStyleClass().add("borderred");
				this.txtMontant.requestFocus();
				return;
			}
			if (this.compteEdite.solde - montant < 0) {
				info = "Le solde ne doit pas être négatif ! - Cpt. : " + this.compteEdite.idNumCompte + "  "
						+ String.format(Locale.ENGLISH, "%12.02f", this.compteEdite.solde) + "  /  "
						+ String.format(Locale.ENGLISH, "%8d", this.compteEdite.debitAutorise);
				this.lblMessage.setText(info);
				this.txtMontant.getStyleClass().add("borderred");
				this.lblMontant.getStyleClass().add("borderred");
				this.lblMessage.getStyleClass().add("borderred");
				this.txtMontant.requestFocus();
				return;
			}
			String typeOp = this.cbTypeOpe.getValue();
			this.operationResultat = new Operation(-1, montant, null, null, this.compteEdite.idNumCli, typeOp);
			this.containingStage.close();
			break;
		case CREDIT:
			// règles de validation d'un crédit :
			// - le montant doit être un nombre valide
			double montantC;

			this.txtMontant.getStyleClass().remove("borderred");
			this.lblMontant.getStyleClass().remove("borderred");
			this.lblMessage.getStyleClass().remove("borderred");
			String infoC = "Cpt. : " + this.compteEdite.idNumCompte + "  "
					+ String.format(Locale.ENGLISH, "%12.02f", this.compteEdite.solde) + "  /  "
					+ String.format(Locale.ENGLISH, "%8d", this.compteEdite.debitAutorise);
			this.lblMessage.setText(infoC);

			try {
				montant = Double.parseDouble(this.txtMontant.getText().trim());
				if (montant <= 0)
					throw new NumberFormatException();
			} catch (NumberFormatException nfe) {
				this.txtMontant.getStyleClass().add("borderred");
				this.lblMontant.getStyleClass().add("borderred");
				this.txtMontant.requestFocus();
				return;
			}
			String typeOpC = this.cbTypeOpe.getValue();
			this.operationResultat = new Operation(-1, montant, null, null, this.compteEdite.idNumCli, typeOpC);
			this.containingStage.close();
			break;

		case VIREMENT:



				// règles de validation d'un virement :
				// - le montant doit être un nombre valide
				// - le compte destinataire doit être un compte found
				// - le compte destinataire ne doit pas être un compte clôture
				// - le compte destinataire ne doit pas être 
				double montantV;

				this.txtMontant.getStyleClass().remove("borderred");
				this.lblMontant.getStyleClass().remove("borderred");
				this.lblMessage.getStyleClass().remove("borderred");
				compteCibleLabel.getStyleClass().remove("borderred");


				TextField compteCibleTexF = (TextField) this.chooseOptionGP.getChildren().get(5); // on récupère le textfield du compte cible
				compteCibleTexF.getStyleClass().remove("borderred");



				String infoV = "Cpt. : " + this.compteEdite.idNumCompte + "  "
				+ String.format(Locale.ENGLISH, "%12.02f", this.compteEdite.solde) + "  /  "
				+ String.format(Locale.ENGLISH, "%8d", this.compteEdite.debitAutorise);

				this.lblMessage.setText(infoV);

				try {
					montant = Double.parseDouble(this.txtMontant.getText().trim());
					if (montant <= 0)
						throw new NumberFormatException(); // si le montant est inférieur ou égal à 0 alors throw NumberFormatException
				} catch (NumberFormatException nfe) {
					this.txtMontant.getStyleClass().add("borderred");
					this.lblMontant.getStyleClass().add("borderred");
					this.txtMontant.requestFocus();
					return;
				}

				int targetID = 999999999; // on initialise à une valeur impossible pour le compte cible
				try {

					// if le compte cible n'est pas un nombre valide ou le compte cible est le compte source alors throw NumberFormatException
					// on second thought je pourrais mettre les deux conditions dans le même if mais je sais pas quelle est la meilleure pour l'optimisation
					// ask Raph
					targetID = Integer.parseInt(compteCibleTexF.getText().trim());
					if (targetID == this.compteEdite.idNumCompte) throw new NumberFormatException();
					else if (targetID <= 0) { throw new NumberFormatException();
					}

				} catch (NumberFormatException e) {
					compteCibleTexF.getStyleClass().add("borderred");
					compteCibleLabel.getStyleClass().add("borderred");
					compteCibleTexF.requestFocus();
					return;
				}

				Access_BD_CompteCourant Access_BD_CompteCourant = new Access_BD_CompteCourant();

				try {

					CompteCourant targetV = Access_BD_CompteCourant.getCompteCourant(targetID);

					// if le compte cible n'est pas trouvé ou le compte cible est clôturé alors throw exception
					boolean foundID = (targetV != null && !targetV.estCloture.equalsIgnoreCase("O"));
					
					if (!foundID) {
						// si le compte cible n'est pas trouvé alors focus sur l'ID du compte cible
						compteCibleTexF.getStyleClass().add("borderred");
						compteCibleLabel.getStyleClass().add("borderred");
						compteCibleTexF.requestFocus();
						return;
					}

				} catch (DataAccessException e) {
					compteCibleTexF.getStyleClass().add("borderred");
					compteCibleLabel.getStyleClass().add("borderred");
					compteCibleTexF.requestFocus();
					return;

				} catch (DatabaseConnexionException e) {
					compteCibleTexF.getStyleClass().add("borderred");
					compteCibleLabel.getStyleClass().add("borderred");
					compteCibleTexF.requestFocus();
					return;
					
				} catch (RowNotFoundOrTooManyRowsException e) {
					compteCibleTexF.getStyleClass().add("borderred");
					compteCibleLabel.getStyleClass().add("borderred");
					compteCibleTexF.requestFocus();
					return;
				}
				

				String typeOpV = this.cbTypeOpe.getValue();
				this.operationResultat = new Virement(-1, montant, null, null, this.compteEdite.idNumCli, typeOpV, targetID);
				this.containingStage.close();
				break;

				case DEBITEX:
			// règles de validation d'un débit :
			// - le montant doit être un nombre valide
			// - et si l'utilisateur n'est pas chef d'agence,
			// - le débit ne doit pas amener le compte en dessous de son découvert autorisé
			double montantD;

			this.txtMontant.getStyleClass().remove("borderred");
			this.lblMontant.getStyleClass().remove("borderred");
			this.lblMessage.getStyleClass().remove("borderred");
			String infoD = "Cpt. : " + this.compteEdite.idNumCompte + "  "
					+ String.format(Locale.ENGLISH, "%12.02f", this.compteEdite.solde) + "  /  "
					+ String.format(Locale.ENGLISH, "%8d", this.compteEdite.debitAutorise);
			this.lblMessage.setText(infoD);

			try {
				montantD = Double.parseDouble(this.txtMontant.getText().trim());
				if (montantD <= 0)
					throw new NumberFormatException();
			} catch (NumberFormatException nfe) {
				this.txtMontant.getStyleClass().add("borderred");
				this.lblMontant.getStyleClass().add("borderred");
				this.txtMontant.requestFocus();
				return;
			}
			if (this.compteEdite.solde - montantD < this.compteEdite.debitAutorise) {
				infoD = "Dépassement du découvert ! - Cpt. : " + this.compteEdite.idNumCompte + "  "
						+ String.format(Locale.ENGLISH, "%12.02f", this.compteEdite.solde) + "  /  "
						+ String.format(Locale.ENGLISH, "%8d", this.compteEdite.debitAutorise);
				this.lblMessage.setText(infoD);
				this.txtMontant.getStyleClass().add("borderred");
				this.lblMontant.getStyleClass().add("borderred");
				this.lblMessage.getStyleClass().add("borderred");
				this.txtMontant.requestFocus();
				return;
			}
			String typeOpD = this.cbTypeOpe.getValue();
			this.operationResultat = new Operation(-1, montantD, null, null, this.compteEdite.idNumCli, typeOpD);
			this.containingStage.close();
			break;
		}
	}
}
