package application.view;
import java.util.ArrayList;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import model.data.PrelevementAutomatique;
import application.control.PrelevementManagement;
import application.DailyBankState;

public class PrelevementManagementViewController {

    private DailyBankState dailyBankState;
    private PrelevementManagement prDialogController;
    private Stage containingStage;
    private ObservableList<PrelevementAutomatique> oListPrelevementsAutomatiques;

    public void initContext(Stage containingStage, PrelevementManagement pr, DailyBankState dbState) {
        this.prDialogController = pr;
        this.containingStage = containingStage;
        this.dailyBankState = dbState;
        this.configure();
    }

    private void configure() {
        this.containingStage.setOnCloseRequest(e -> this.closeWindow(e));

        this.oListPrelevementsAutomatiques = FXCollections.observableArrayList();
        this.lvPrelevementsAutomatiques.setItems(this.oListPrelevementsAutomatiques);
        this.lvPrelevementsAutomatiques.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        this.lvPrelevementsAutomatiques.getFocusModel().focus(-1);
        this.lvPrelevementsAutomatiques.getSelectionModel().selectedItemProperty().addListener(e -> this.validateComponentState());
        this.validateComponentState();
    }

    public void displayDialog() {
        this.containingStage.showAndWait();
    }

    private void closeWindow(WindowEvent e) {
        this.doCancel();
        e.consume();
    }

    @FXML
    private TextField txtIDPrelev;
    @FXML
    private TextField txtIDNumCompte;
    @FXML
    private TextField txtMontant;
    @FXML
    private TextField txtBeneficiaire;
    @FXML
    private Button btnDesactPrelevement;
    @FXML
    private Button btnModifPrelevement;
    @FXML
    private ListView<PrelevementAutomatique> lvPrelevementsAutomatiques;

    @FXML
    private void doCancel() {
        this.containingStage.close();
    }

    @FXML
    private void doRechercher() {
        int numPrelevement;
        try {
            numPrelevement = Integer.parseInt(this.txtIDPrelev.getText());
        } catch (NumberFormatException e) {
            numPrelevement = -1;
        }

        int numCompte;
        try {
            numCompte = Integer.parseInt(this.txtIDNumCompte.getText());
        } catch (NumberFormatException e) {
            numCompte = -1;
        }

        String beneficiaire = this.txtBeneficiaire.getText();
        double montant;
        try {
            montant = Double.parseDouble(this.txtMontant.getText());
        } catch (NumberFormatException e) {
            montant = 0.0;
        }

        ArrayList<PrelevementAutomatique> listePre = this.prDialogController.getlistePrelevements(numPrelevement, numCompte, beneficiaire, montant);

        this.oListPrelevementsAutomatiques.clear();
        this.oListPrelevementsAutomatiques.addAll(listePre);
        this.validateComponentState();
    }

    @FXML
    private void doModifierPrelevement() {
        int selectedIndice = this.lvPrelevementsAutomatiques.getSelectionModel().getSelectedIndex();
        if (selectedIndice >= 0) {
            PrelevementAutomatique preMod = this.oListPrelevementsAutomatiques.get(selectedIndice);
            PrelevementAutomatique result = this.prDialogController.modifierPrelevement(preMod);
            if (result != null) {
                this.oListPrelevementsAutomatiques.set(selectedIndice, result);
            }
        }
    }

    @FXML
    private void doDesactiverPrelevement() {
        int selectedIndice = this.lvPrelevementsAutomatiques.getSelectionModel().getSelectedIndex();
        if (selectedIndice >= 0) {
            PrelevementAutomatique preMod = this.oListPrelevementsAutomatiques.get(selectedIndice);
            PrelevementAutomatique result = this.prDialogController.supprimerPrelevement(preMod);
            if (result != null) {
                this.oListPrelevementsAutomatiques.remove(result);
            }
        }
    }

    @FXML
    private void doNouveauPrelevement() {
        PrelevementAutomatique prelevement = this.prDialogController.nouveauPrelevement();
        if (prelevement != null) {
            this.oListPrelevementsAutomatiques.add(prelevement);
        }
    }

	private void validateComponentState() {
		int selectedIndice = this.lvPrelevementsAutomatiques.getSelectionModel().getSelectedIndex();
		if (selectedIndice >= 0) {
			this.btnModifPrelevement.setDisable(false);
			this.btnDesactPrelevement.setDisable(false);
		} else {
			this.btnModifPrelevement.setDisable(true);
			this.btnDesactPrelevement.setDisable(true);
		}
	}
}
