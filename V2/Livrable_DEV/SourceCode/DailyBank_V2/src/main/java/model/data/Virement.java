package model.data;

import java.sql.Date;

public class Virement extends Operation {

	// attributs mis en public car cette classe ne fait que bouger des données
	public int idCompteCible;

	/**
	 * Constructeur de Virement
	 * 
	 * @param idOperation identifiant de l'opération
	 * @param montant montant de l'opération
	 * @param dateOp date de l'opération
	 * @param dateValeur date de valeur de l'opération
	 * @param idNumCompte identifiant du compte
	 * @param idTypeOp type d'opération
	 * @param idCompteCible identifiant du compte cible
	 */
	public Virement(int idOperation, double montant, Date dateOp, Date dateValeur, int idNumCompte, String idTypeOp, int idCompteCible) {
		super(idOperation, montant, dateOp, dateValeur, idNumCompte, idTypeOp);
		this.idCompteCible = idCompteCible;
	}

	public Virement() {
		super(9999999, 0, null, null, 9999999, null);
		this.idCompteCible = 9999999;
	}
}