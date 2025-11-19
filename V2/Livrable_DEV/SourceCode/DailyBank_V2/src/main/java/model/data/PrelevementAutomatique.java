package model.data;

/*
 * Attributs mis en public car cette classe ne fait que "véhiculer" des données.
 */

public class PrelevementAutomatique {

	public int idPrelev, dateRecurrente, idNumCompte;
	public double montant;
	public String beneficiaire;
	

	public PrelevementAutomatique(int idPrelev, double montant, int dateRecurrente, String beneficiaire, int idNumCompte) {
		super();
		this.idPrelev = idPrelev;
		this.montant = montant;
		this.dateRecurrente = dateRecurrente;
		this.beneficiaire = beneficiaire;
		this.idNumCompte = idNumCompte;
	}

	public PrelevementAutomatique(PrelevementAutomatique p) {
		this(p.idPrelev, p.montant, p.dateRecurrente, p.beneficiaire, p.idNumCompte);
	}

	public PrelevementAutomatique() {
		this(-1, 0, 0, null, -1);
	}

	@Override
	public String toString() {
		return "PrelevementAutomatique [idPrelev=" + this.idPrelev + ", montant=" + this.montant + ", dateRecurrente=" + this.dateRecurrente
        + ", beneficiaire=" + this.beneficiaire + ", idNumCompte=" + this.idNumCompte + "]";

//		return "Operation [idOperation=" + idOperation + ", montant=" + montant + ", dateOp=" + dateOp + ", dateValeur="
//				+ dateValeur + ", idNumCompte=" + idNumCompte + ", idTypeOp=" + idTypeOp + "]";
	}
}
