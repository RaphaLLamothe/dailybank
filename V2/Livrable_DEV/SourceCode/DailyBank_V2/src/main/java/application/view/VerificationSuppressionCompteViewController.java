package application.view;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

import com.itextpdf.text.xml.xmp.XmpMMProperties;

import application.control.ComptesManagement;
import application.tools.AlertUtilities;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.stage.Stage;
import model.data.CompteCourant;
import model.data.Operation;

public class VerificationSuppressionCompteViewController {

    private ComptesManagement compteManagement;
    private Stage stageOne;
    private CompteCourant compte;

    @FXML
    private Label confirmationLabel;

    @FXML
    private Button validateButton;

    @FXML
    private Button cancelButton;

    @FXML
    private void handleValidate() {
        if (compte.estCloture.equals("O")) {
            ArrayList<Operation> arrayList = this.compteManagement.suppressionCompte(compte);
            if (arrayList.size() > 0) {
                Date a = arrayList.get(arrayList.size() - 1).dateOp;
                Locale localFr = new Locale("fr", "FR");
                DateFormat dfFR = DateFormat.getDateInstance(DateFormat.FULL, localFr);
                AlertUtilities.showAlert(this.stageOne, "Dernière opération effectuée", "La dernière opération a été effectuée le jour ci-dessous : ",
                        "" + dfFR.format(a), AlertType.ERROR);
            } else {
                AlertUtilities.showAlert(this.stageOne, "Manque d'opération", "Il est impossible d'afficher une opération, aucune n'ayant eu lieu",
                        "Le compte a cependant bien été supprimé", AlertType.ERROR);
            }
        } else {
            AlertUtilities.showAlert(this.stageOne, "Erreur suppression compte", null, "Le compte doit être clôturé pour être supprimé",
                    AlertType.WARNING);
        }
        Stage stage = (Stage) validateButton.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void handleCancel() {
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        stage.close();
    }

    public void setComptesManagement(ComptesManagement cManagement){
        this.compteManagement = cManagement;
    }

    public void setStage(Stage stage){
        this.stageOne = stage;
    }

    public void setCompteCourant(CompteCourant Compte){
        this.compte = Compte;
    }
}
