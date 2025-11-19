package application.view;

import org.junit.Test;
import model.data.CompteCourant;
import org.junit.Assert;

public class ComptesManagementViewControllerTest {

    @Test
    public void testConstructeurSansParamètres(){
        int idNumCompteTest, debitAutoriseTest, idNumCliTest;
        double soldeTest;
        String estClotureTest;
		
		CompteCourant c;
		
		// Given (Initialisation)
		// ----------------------
		
        idNumCompteTest = 0;
        debitAutoriseTest = 0;
        soldeTest = 0;
        estClotureTest = "N";
        idNumCliTest = -1000;
		
		// When (Quand on fait ...)
		// ------------------------
		
		c = new CompteCourant ();  
		    // autres instructions �ventuelles
		
		// Then (alors ...)
		// ----------------

		// Calcul des r�sultats attendus
		// Les autres variables ne changent pas


		// Assertions : les "vrais tests" - toute la m�thode forme un seul test (arr�t premi�re assertion fausse)

		Assert.assertEquals("Echec idNumCompte", idNumCompteTest, c.idNumCompte);   
		Assert.assertEquals("Echec debitAutorise", debitAutoriseTest, c.debitAutorise);  
        Assert.assertEquals("Echec solde", soldeTest, c.solde, 0.000000001);  
        Assert.assertEquals("Echec estCloture", estClotureTest, c.estCloture);  
        Assert.assertEquals("Echec idNumCli", idNumCliTest, c.idNumCli);  

    }
}
