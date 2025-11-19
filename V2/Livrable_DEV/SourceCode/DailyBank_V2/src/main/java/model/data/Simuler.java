package model.data;

public class Simuler {
    
    // Attributs
    private double montant;
    private double tauxEmprunt;
    private double tauxAssurance;
    private int duree;
    private double capitalRem;
    private double mensu;
    public boolean isAssuranceIncludedOrNot;
    
    /**
     * Constructeur par défaut
     * 
     */
    public Simuler () {
        this.montant = 0;
        this.tauxEmprunt = 0;
        this.tauxAssurance = 0;
        this.duree = 0;
        this.capitalRem = 0;
        this.mensu = 0;
        this.isAssuranceIncludedOrNot = false;
    }

    /**
     * Constructeur avec paramètres
     * @param pfDuree la durée de la simulation
     * @param pfisAssuranceIncludedOrNot si l'assurance est incluse ou non
     * @param pfMontant le montant de la simulation
     * @param pfTauxEmprunt le taux d'emprunt
     * @param pfTauxAssurance le taux d'assurance
     */
    public Simuler(int pfDuree, boolean pfIsAssuranceIncludedOrNot, double pfMontant, double pfTauxEmprunt, double pfMensu, double pfCapitalRem, double pfTauxAssurance) {
        this.tauxEmprunt = pfTauxEmprunt / 100;
        this.montant = pfMontant;
        this.isAssuranceIncludedOrNot = pfIsAssuranceIncludedOrNot;
        this.duree = pfDuree;
        this.capitalRem = pfCapitalRem;
        mensu = pfMensu;
        this.tauxAssurance = pfTauxAssurance / 100;
    }

    /**
     * Constructeur avec paramètres
     * @param pfDuree la durée de la simulation
     * @param pfisAssuranceIncludedOrNot si l'assurance est incluse ou non
     * @param pfMontant le montant de la simulation
     * @param pfTauxEmprunt le taux d'emprunt
     * @param pfTauxAssurance le taux d'assurance
     */
    public Simuler(int pfDuree, double pfMontant, double pfTauxEmprunt, double pfMensu, double pfCapitalRem, double pfTauxAssurance) {
        this.tauxEmprunt = pfTauxEmprunt / 100;
        this.montant = pfMontant;
        this.isAssuranceIncludedOrNot = false;
        this.duree = pfDuree;
        this.capitalRem = pfCapitalRem;
        mensu = pfMensu;
        this.tauxAssurance = pfTauxAssurance / 100;
    }


    /**
     * Méthode qui retourne le montant
     * @return le montant
     */
    public double getMontant() {
        return this.montant;
    }

    /**
     * Méthode qui retourne le taux d'emprunt
     * @return le taux d'emprunt
     */
    public double getTauxEmprunt() {
        return this.tauxEmprunt;
    }

    /**
     * Méthode qui retourne le taux d'assurance
     * @return le taux d'assurance
     */
    public double getTauxAssurance() {
        return this.tauxAssurance;
    }

    /**
     * Méthode qui retourne la durée
     * @return la durée
     */
    public int getDuree() {
        return this.duree;
    }

    /**
     * Méthode qui retourne si l'assurance est incluse ou non
     * @return si l'assurance est incluse ou non
     */
    public boolean isAssuranceIncludedOrNot() {
        return this.isAssuranceIncludedOrNot;
    }

    /**
     * Méthode qui retourne le capital remboursé
     * @return le capital remboursé
     */
    public double getCapitalRem(){
        return capitalRem;
    }

    /**
     * Méthode qui retourne les mensualités
     * @return les mensualités
     */
    public double getMensu() {
        return mensu;
    }
}
