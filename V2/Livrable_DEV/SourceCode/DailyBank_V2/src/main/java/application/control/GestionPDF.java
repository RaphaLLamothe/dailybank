package application.control;

import java.io.File;
import java.io.FileOutputStream;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import model.data.CompteCourant;
import model.data.Operation;
import model.orm.Access_BD_PDF;
import model.orm.exception.DataAccessException;
import model.orm.exception.DatabaseConnexionException;
import model.orm.exception.RowNotFoundOrTooManyRowsException;

public class GestionPDF {

    private static Font titre = new Font(Font.FontFamily.TIMES_ROMAN, 18,
            Font.BOLD);
    private static Font sousTitre = new Font(Font.FontFamily.TIMES_ROMAN, 14,
            Font.BOLD);
    private static Font contenu = new Font(Font.FontFamily.COURIER, 12);


    private static Access_BD_PDF ac = new Access_BD_PDF();
    private static int numCompte = 0;

    private static Locale localFr = new Locale("fr","FR");
    private static DateFormat dfFR = DateFormat.getDateInstance(DateFormat.FULL, localFr);

    /** permet de créer le fichier pdf renvoyé
     * 
     * @return un document pdf contenant les informations de la classe
     */
    public static File creationPDF() {
        Calendar rightNow = Calendar.getInstance();
        int mois = rightNow.get(Calendar.MONTH) + 1;
        int annee = rightNow.get(Calendar.YEAR);
        try {
            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream("V2/Livrable_DEV/SourceCode/DailyBank_V2/Releves/RelevesMensuel_" + mois + "_" + annee + "_Compte" + numCompte + ".pdf"));
            document.open();
            addMetaData(document);
            page(document);
            document.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        File pdfReleves = new File("V2/Livrable_DEV/SourceCode/DailyBank_V2/Releves/RelevesMensuel_" + mois + "_" + annee + "_Compte" + numCompte + ".pdf");
        return pdfReleves;
    }

    /** Ajoute des données au document associé
     * 
     * @param document le document auquel on va modifier les données
     */
    private static void addMetaData(Document document) {
        document.addTitle("Relevé mensuel DailyBank");
        document.addSubject("A l'aide d'iText");
        document.addKeywords("Java, PDF, iText");
        document.addAuthor("DailyBank");
    }

    /** Récupère un numéro de compte extérieur afin de donner la valeur au numéro de compte de cette classe
     * 
     * @param pfNumCompte numéro de compte extérieur
     */
    public static void setNumCompte(int pfNumCompte){
        numCompte = pfNumCompte;
    }

    /** Crée le contenu du PDF à rendre
     * 
     * @param document
     * @throws DocumentException
     * @throws DataAccessException
     * @throws DatabaseConnexionException
     * @throws RowNotFoundOrTooManyRowsException
     */
    private static void page(Document document) throws DocumentException, DataAccessException, DatabaseConnexionException, RowNotFoundOrTooManyRowsException {
        Paragraph para = new Paragraph();
        Date date = new Date();
        Calendar rightNow = Calendar.getInstance();
        int hour = rightNow.get(Calendar.HOUR_OF_DAY);
        int min = rightNow.get(Calendar.MINUTE);
        String minAvecZero = "";
        int jour = rightNow.get(Calendar.DAY_OF_MONTH);
        int mois = rightNow.get(Calendar.MONTH) + 1;
        int annee = rightNow.get(Calendar.YEAR);
		CompteCourant compteClient = ac.getCompteCourant(numCompte);
        ArrayList<Operation> tableOp = ac.getOperations(numCompte, mois, annee);

        String jourAvecZero = "" + jour;
        String moisAvecZero = "" + mois;

        if (jour < 10){
            jourAvecZero = "0" + jour;
        }
        if (mois < 10){
            moisAvecZero = "0" + mois;
        }

        para.add(new Phrase("Relevé mensuel de votre compte                                          DailyBank", titre));
        if (min < 10){
            minAvecZero = "0" + min;
            para.add(new Paragraph("Effectué le " + dfFR.format(date) + " à " + hour + "h" +  minAvecZero, sousTitre));
        } else {
            para.add(new Paragraph("Effectué le " + dfFR.format(date) + " à " + hour + "h" +  min, sousTitre));
        }
        
        addEmptyLine(para, 1);
        para.add(new Phrase("Numéro de votre compte : " + numCompte, contenu));
        addEmptyLine(para, 3);
       
        double soldeInitial = compteClient.solde;
        double totalMois = 0;
        for (int i = 0; i < tableOp.size(); i++){
            totalMois += tableOp.get(i).montant;
        }
        soldeInitial -= totalMois;
        Phrase p = new Phrase("Solde de votre compte au début du mois : " + soldeInitial + "€", contenu);

        para.add(p);
        document.add(para);

        para = new Paragraph();
        addEmptyLine(para, 1);
        tableauOpérations(para);
        document.add(para);

        para = new Paragraph();
        p = new Phrase("Total des opérations : " + totalMois + "€", contenu);
        addEmptyLine(para, 1);
        para.add(p);
        document.add(para);

        para = new Paragraph();
        p = new Phrase("Solde au " + jourAvecZero + "/" + moisAvecZero + " : " + compteClient.solde + "€", contenu);
        addEmptyLine(para, 1);
        para.add(p);
        document.add(para);
    }

    /** Crée un tableau des opérations du compte voulu
     * 
     * @param paragraph paragraphe auquel on ajoute notre tableau
     * @throws DataAccessException problème d'accès à la base de données cherchée
     * @throws DatabaseConnexionException problème de connexion à la base de données cherchée
     */
    private static void tableauOpérations(Paragraph paragraph) throws DataAccessException, DatabaseConnexionException {

        Calendar rightNow = Calendar.getInstance();
        int mois = rightNow.get(Calendar.MONTH) + 1;
        int annee = rightNow.get(Calendar.YEAR);

        Access_BD_PDF ac = new Access_BD_PDF();
		ArrayList<Operation> tableOp = ac.getOperations(numCompte, mois, annee);
        PdfPTable table = new PdfPTable(5);

        table.setWidthPercentage(100);

        Phrase p = new Phrase("Type d'opération", contenu);
        p.setFont(contenu);
        PdfPCell c1 = new PdfPCell(p);
        c1.setMinimumHeight(20);
        table.addCell(c1);
        
        p = new Phrase("Débit", contenu);
        c1 = new PdfPCell(p);
        c1.setMinimumHeight(20);
        c1.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(c1);

        p = new Phrase("Crédit", contenu);
        p.setFont(contenu);
        c1 = new PdfPCell(p);
        c1.setMinimumHeight(20);
        c1.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(c1);

        p = new Phrase("Date", contenu);
        p.setFont(contenu);
        c1 = new PdfPCell(p);
        c1.setMinimumHeight(20);
        c1.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(c1);

        p = new Phrase("Date Valeur", contenu);
        p.setFont(contenu);
        c1 = new PdfPCell(p);
        c1.setMinimumHeight(20);
        c1.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(c1);

        table.setHeaderRows(1);

        for (int i = 0; i < tableOp.size(); i ++){
            p = new Phrase("" + tableOp.get(i).idTypeOp, contenu);
            table.addCell(p);
            double montant = tableOp.get(i).montant;
            int valeur = 0;
            if ((montant*10) % 1 == 0){
                valeur = (int)montant;
            }
            if (montant < 0 && valeur != 0){
                p = new Phrase("" + - valeur + "€", contenu);
                table.addCell(p);
                table.addCell("");
            }
            else if (montant < 0 && valeur == 0){
                p = new Phrase("" + - montant + "€", contenu);
                table.addCell(p);
                table.addCell("");
            }
            else if (montant > 0 && valeur != 0){
                table.addCell("");
                p = new Phrase("" + valeur + "€", contenu);
                table.addCell(p);
            }
            else{
                table.addCell("");
                p = new Phrase("" + montant + "€", contenu);
                table.addCell(p);
            }
            p = new Phrase("" + dfFR.format(tableOp.get(i).dateOp), contenu);
            table.addCell(p);
            p = new Phrase("" + dfFR.format(tableOp.get(i).dateValeur), contenu);
            table.addCell(p);
        }

        paragraph.add(table);

    }

    /**Permet d'ajouter une ligne vide facilement
     * 
     * @param paragraph paragraphe auquel on souhaite ajoute rune ligne vide
     * @param number nombre de lignes vides souhaitées
     */
    private static void addEmptyLine(Paragraph paragraph, int number) {
        for (int i = 0; i < number; i++) {
            paragraph.add(new Paragraph(" "));
        }
    }
}