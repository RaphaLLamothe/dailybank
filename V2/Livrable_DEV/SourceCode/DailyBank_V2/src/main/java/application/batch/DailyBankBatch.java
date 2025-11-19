package application.batch;

import java.util.ArrayList;

import application.control.GestionPDF;
import model.data.CompteCourant;
import model.orm.Access_BD_PDF;
import model.orm.exception.DataAccessException;
import model.orm.exception.DatabaseConnexionException;

public class DailyBankBatch {

    private static GestionPDF pdf;
    private static Access_BD_PDF ac = new Access_BD_PDF();

    /** Main de la classe à lancer dans le batch
     * 
     * @param args arguments du main
     * @throws DataAccessException
     * @throws DatabaseConnexionException
     */
    public static void main(String[] args) throws DataAccessException, DatabaseConnexionException{
        genererPDF();
    }

    /** Genere l'ensemble des PDF des rapports mensuels lorsqu'exécuté
     * 
     * @throws DataAccessException
     * @throws DatabaseConnexionException
     */
    public static void genererPDF() throws DataAccessException, DatabaseConnexionException{
        ArrayList<CompteCourant> al = ac.getEnsembleComptesCourants();
        for (int i = 0; i < al.size() ; i++){
            pdf.setNumCompte(al.get(i).idNumCompte);
            pdf.creationPDF();
        }
    }

    /**Effectue les prélèvements auto. pour le batch
     * 
     */
    public static void execPrelevAuto(){

    }
}
