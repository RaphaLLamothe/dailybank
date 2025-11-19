package application.control;

import org.junit.Test;
import model.data.CompteCourant;
import org.junit.Assert;

public class ComptesManagementTest {
    @Test
    public void testCréerNouveauCompte(){
        int idNumCompteTest, debitAutoriseTest, idNumCliTest;
        double soldeTest;
        String estClotureTest;
		
		CompteCourant c;
		
        idNumCompteTest = 0;
        debitAutoriseTest = 0;
        soldeTest = 0;
        estClotureTest = "N";
        idNumCliTest = -1000;
		
		c = new CompteCourant (); 

		Assert.assertEquals("Echec idNumCompte", idNumCompteTest, c.idNumCompte);   
		Assert.assertEquals("Echec debitAutorise", debitAutoriseTest, c.debitAutorise);  
        Assert.assertEquals("Echec solde", soldeTest, c.solde, 0.000000001);  
        Assert.assertEquals("Echec estCloture", estClotureTest, c.estCloture);  
        Assert.assertEquals("Echec idNumCli", idNumCliTest, c.idNumCli);  

    }
}
