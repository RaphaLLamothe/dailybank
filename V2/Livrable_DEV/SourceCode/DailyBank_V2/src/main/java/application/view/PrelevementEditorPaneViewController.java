package application.view;

import application.DailyBankState;
import application.control.ExceptionDialog;
import application.tools.AlertUtilities;
import application.tools.EditionMode;
import javafx.fxml.FXML;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import model.data.PrelevementAutomatique;
import model.orm.exception.ApplicationException;
import model.orm.exception.Order;
import model.orm.exception.Table;

public class PrelevementEditorPaneViewController {

    // Etat courant de l'application
    private DailyBankState dailyBankState;

    // Fenêtre physique ou est la scène contenant le fichier xml contrôlé par this
    private Stage containingStage;

    // Données de la fenêtre
    private PrelevementAutomatique prelevementEdite;
    private EditionMode editionMode;
    private PrelevementAutomatique prelevementResultat;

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
     * @param prelevement : prélèvement à afficher
     * @param mode : mode d'édition
     * @return le prélèvement édité
     */
    public PrelevementAutomatique displayDialog(PrelevementAutomatique prelevement, EditionMode mode) {

        this.editionMode = mode;
        if (prelevement == null) {
            this.prelevementEdite = new PrelevementAutomatique(0, 0.0, 0, "", 0);
        } else {
            this.prelevementEdite = new PrelevementAutomatique(prelevement);
        }
        this.prelevementResultat = null;

        switch (mode) {
            case CREATION:
                this.txtIdPrelev.setDisable(true);
                this.txtMontant.setDisable(false);
                this.txtBeneficiaire.setDisable(false);
                this.txtDateR.setDisable(false);
                this.txtNumCompte.setDisable(false);
                this.lblMessage.setText("Informations sur le nouveau prélèvement");
                this.butOk.setText("Ajouter");
                this.butCancel.setText("Annuler");
                break;

            case MODIFICATION:
                this.txtIdPrelev.setDisable(true);
                this.txtMontant.setDisable(false);
                this.txtBeneficiaire.setDisable(false);
                this.txtDateR.setDisable(false);
                this.txtNumCompte.setDisable(true);

                this.lblMessage.setText("Informations prélèvement");
                this.butOk.setText("Modifier");
                this.butCancel.setText("Annuler");
                break;

            case SUPPRESSION:
                // ce mode n'est pas utilisé pour les PrélèvementsAutomatiques :
                // la suppression d'un prélèvement n'existe pas il faut que le chef d'agence
                // bascule son état "Actif" à "Inactif"
                ApplicationException ae = new ApplicationException(Table.NONE, Order.OTHER, "SUPPRESSION PRELEVEMENT AUTOMATIQUE NON PREVUE",
                        null);
                ExceptionDialog ed = new ExceptionDialog(this.containingStage, this.dailyBankState, ae);
                ed.doExceptionDialog();
                break;
        }

        // initialisation du contenu des champs
        this.txtIdPrelev.setText("" + this.prelevementEdite.idPrelev);
        this.txtMontant.setText("" + this.prelevementEdite.montant);
        this.txtBeneficiaire.setText(this.prelevementEdite.beneficiaire);
        this.txtDateR.setText("" + this.prelevementEdite.dateRecurrente);
        this.txtNumCompte.setText("" + this.prelevementEdite.idNumCompte);

        this.prelevementResultat = null;

        this.containingStage.showAndWait();
        return this.prelevementResultat;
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
    private TextField txtIdPrelev;
    @FXML
    private TextField txtNumCompte;
    @FXML
    private TextField txtMontant;
    @FXML
    private TextField txtBeneficiaire;
    @FXML
    private TextField txtDateR;
    @FXML
    private Button butOk;
    @FXML
    private Button butCancel;

    @FXML
    private void doCancel() {
        this.prelevementResultat = null;
        this.containingStage.close();
    }

    @FXML
    private void doAjouter() {
        switch (this.editionMode) {
            case CREATION:
            case MODIFICATION:
                if (this.isSaisieValide()) {
                    this.prelevementResultat = this.prelevementEdite;
                    this.containingStage.close();
                }
                break;
            case SUPPRESSION:
                this.prelevementResultat = this.prelevementEdite;
                this.containingStage.close();
                break;
        }
    }

    /*
     * Vérification de la validité des données saisies
     */
    private boolean isSaisieValide() {
        try {
            this.prelevementEdite.idNumCompte = Integer.parseInt(this.txtNumCompte.getText());
        } catch (NumberFormatException e) {
            AlertUtilities.showAlert(this.containingStage, "Erreur de saisie", null, "Veuillez rentrer un idNumCompte valide",
                    AlertType.WARNING);
            this.txtNumCompte.requestFocus();
            return false;
        }

        try {
            this.prelevementEdite.montant = Double.parseDouble(this.txtMontant.getText());
        } catch (NumberFormatException e) {
            AlertUtilities.showAlert(this.containingStage, "Erreur de saisie", null, "Veuillez rentrer un montant valide",
                    AlertType.WARNING);
            this.txtMontant.requestFocus();
            return false;
        }

        this.prelevementEdite.beneficiaire = this.txtBeneficiaire.getText().trim();

        try {
            this.prelevementEdite.dateRecurrente = Integer.parseInt(this.txtDateR.getText());
        } catch (NumberFormatException e) {
            AlertUtilities.showAlert(this.containingStage, "Erreur de saisie", null, "Veuillez rentrer une date récurrente valide",
                    AlertType.WARNING);
            this.txtDateR.requestFocus();
            return false;
        }

        if (this.prelevementEdite.idNumCompte <= 0) {
            AlertUtilities.showAlert(this.containingStage, "Erreur de saisie", null, "Veuillez rentrer un idNumCompte valide",
                    AlertType.WARNING);
            this.txtNumCompte.requestFocus();
            return false;
        }

        if (this.prelevementEdite.montant <= 0) {
            AlertUtilities.showAlert(this.containingStage, "Erreur de saisie", null, "Veuillez rentrer un montant supérieur à 0",
                    AlertType.WARNING);
            this.txtMontant.requestFocus();
            return false;
        }

        if (this.prelevementEdite.dateRecurrente <= 0) {
            AlertUtilities.showAlert(this.containingStage, "Erreur de saisie", null, "Veuillez rentrer une date récurrente supérieure à 0 (comme 10, 15, ...)",
                    AlertType.WARNING);
            this.txtDateR.requestFocus();
            return false;
        }

        if (this.prelevementEdite.beneficiaire.isEmpty()) {
            AlertUtilities.showAlert(this.containingStage, "Erreur de saisie", null, "Veuillez rentrer un bénéficiaire",
                    AlertType.WARNING);
            this.txtBeneficiaire.requestFocus();
            return false;
        }

        if (this.prelevementEdite.montant / this.prelevementEdite.dateRecurrente < 0.01) {
            AlertUtilities.showAlert(this.containingStage, "Erreur de saisie", null, "Veuillez changer la date récurrente ou le montant pour obtenir des prélèvements mensuels supérieurs ou égaux à 0.01 (1 centime)",
                    AlertType.WARNING);
            return false;
        }

        return true;
    }
}