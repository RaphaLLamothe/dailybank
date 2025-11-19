package model.orm;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import model.data.PrelevementAutomatique;
import model.orm.exception.DataAccessException;
import model.orm.exception.DatabaseConnexionException;
import model.orm.exception.Order;
import model.orm.exception.RowNotFoundOrTooManyRowsException;
import model.orm.exception.Table;

/**
 * Classe d'accès aux Prélèvements automatiques en BD Oracle.
 */
public class Access_BD_PrelevementAutomatique {

    public ArrayList<PrelevementAutomatique> getPrelevements(int idPrelev, int idNumCompte, double montant, String debutNomBeneficiaire)
            throws DataAccessException, DatabaseConnexionException {

        ArrayList<PrelevementAutomatique> alResult = new ArrayList<>();

        try {
            Connection con = LogToDatabase.getConnexion();

            StringBuilder query = new StringBuilder("SELECT * FROM PrelevementAutomatique WHERE 1=1");
            ArrayList<Object> params = new ArrayList<>();

            if (idPrelev != -1) {
                query.append(" AND idPrelev = ?");
                params.add(idPrelev);
            }
            if (idNumCompte != -1) {
                query.append(" AND idNumCompte = ?");
                params.add(idNumCompte);
            }
            if (montant > 0) {
                query.append(" AND montant = ?");
                params.add(montant);
            }
            if (debutNomBeneficiaire != null && !debutNomBeneficiaire.isEmpty()) {
                query.append(" AND UPPER(beneficiaire) LIKE ?");
                params.add(debutNomBeneficiaire.toUpperCase() + "%");
            }

            query.append(" ORDER BY beneficiaire");

            PreparedStatement pst = con.prepareStatement(query.toString());
            for (int i = 0; i < params.size(); i++) {
                pst.setObject(i + 1, params.get(i));
            }

            System.err.println(query.toString() + " beneficiaire : " + debutNomBeneficiaire + " montant : " + montant + "#");

            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                int idPrelevTR = rs.getInt("idPrelev");
                double montantTR = rs.getDouble("montant");
                String beneficiaire = rs.getString("beneficiaire");
                int dateRecurrente = rs.getInt("dateRecurrente");
                int idNumCompteTR = rs.getInt("idNumCompte");

                alResult.add(new PrelevementAutomatique(idPrelevTR, montantTR, dateRecurrente, beneficiaire, idNumCompteTR));
            }
            rs.close();
            pst.close();
        } catch (SQLException e) {
            throw new DataAccessException(Table.PrelevementAutomatique, Order.SELECT, "Erreur accès", e);
        }

        return alResult;
    }


    /**
     * Insertion d'un prélèvement.
     *
     * @param prelevement IN/OUT Tous les attributs IN sauf idPrelev en OUT
     * @throws RowNotFoundOrTooManyRowsException La requête insère 0 ou plus de 1
     *                                           ligne
     * @throws DataAccessException               Erreur d'accès aux données (requête
     *                                           mal formée ou autre)
     * @throws DatabaseConnexionException        Erreur de connexion
     */
    public void insertPrelevement(PrelevementAutomatique prelevement)
            throws RowNotFoundOrTooManyRowsException, DataAccessException, DatabaseConnexionException {
        String query = "INSERT INTO PRELEVEMENTAUTOMATIQUE VALUES (seq_id_prelevauto.NEXTVAL, ?, ?, ?, ?)";
        try (Connection con = LogToDatabase.getConnexion();
             PreparedStatement pst = con.prepareStatement(query)) {
            pst.setDouble(1, prelevement.montant);
            pst.setInt(2, prelevement.dateRecurrente);
            pst.setString(3, prelevement.beneficiaire);
            pst.setInt(4, prelevement.idNumCompte);

            int result = pst.executeUpdate();
            if (result != 1) {
                con.rollback();
                throw new RowNotFoundOrTooManyRowsException(Table.PrelevementAutomatique, Order.INSERT,
                        "Insert anormal (insert de moins ou plus d'une ligne)", null, result);
            }

            query = "SELECT seq_id_prelevauto.CURRVAL FROM DUAL";
            try (PreparedStatement pst2 = con.prepareStatement(query);
                 ResultSet rs = pst2.executeQuery()) {
                if (rs.next()) {
                    prelevement.idPrelev = rs.getInt(1);
                }
            }

            con.commit();
        } catch (SQLException e) {
            throw new DataAccessException(Table.PrelevementAutomatique, Order.INSERT, "Erreur accès", e);
        }
    }


    /**
     * Mise à jour d'un prélèvement.
     *
     * @param prelevement IN prelevement.idPrelev(clé primaire) doit exister
     * @throws RowNotFoundOrTooManyRowsException La requête modifie 0 ou plus de 1
     *                                           ligne
     * @throws DataAccessException               Erreur d'accès aux données (requête
     *                                           mal formée ou autre)
     * @throws DatabaseConnexionException        Erreur de connexion
     */
    public void updatePrelevement(PrelevementAutomatique prelevement)
            throws RowNotFoundOrTooManyRowsException, DataAccessException, DatabaseConnexionException {
        try (Connection con = LogToDatabase.getConnexion()) {

            String query = "UPDATE PRELEVEMENTAUTOMATIQUE SET montant = ?, dateRecurrente = ?, idNumCompte = ? WHERE idPrelev = ?";
            try (PreparedStatement pst = con.prepareStatement(query)) {
                pst.setDouble(1, prelevement.montant);
                pst.setInt(2, prelevement.dateRecurrente);
                pst.setInt(3, prelevement.idNumCompte);
                pst.setInt(4, prelevement.idPrelev);

                System.err.println(query);

                int result = pst.executeUpdate();
                if (result != 1) {
                    con.rollback();
                    throw new RowNotFoundOrTooManyRowsException(Table.PrelevementAutomatique, Order.UPDATE,
                            "Update anormal (update de moins ou plus d'une ligne)", null, result);
                }
            }

            con.commit();
        } catch (SQLException e) {
            throw new DataAccessException(Table.PrelevementAutomatique, Order.UPDATE, "Erreur accès", e);
        }
    }

    /**
     * Suppression d'un prélèvement.
     *
     * @param prelevement IN/OUT Tous les attributs IN sauf idPrelev en OUT
     * @throws RowNotFoundOrTooManyRowsException La requête insère 0 ou plus de 1
     *                                           ligne
     * @throws DataAccessException               Erreur d'accès aux données (requête
     *                                           mal formée ou autre)
     * @throws DatabaseConnexionException        Erreur de connexion
     */
    public void deletePrelevement(PrelevementAutomatique prelevement)
            throws RowNotFoundOrTooManyRowsException, DataAccessException, DatabaseConnexionException {
        try {
            Connection con = LogToDatabase.getConnexion();

            String query = "DELETE FROM PRELEVEMENTAUTOMATIQUE WHERE " + "idPrelev = ?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setInt(1, prelevement.idPrelev);

            System.err.println(query);

            int result = pst.executeUpdate();
            pst.close();

            if (result != 1) {
                con.rollback();
                throw new RowNotFoundOrTooManyRowsException(Table.PrelevementAutomatique, Order.DELETE,
                        "DELETE anormal (delete de moins ou plus d'une ligne)", null, result);
            }

            con.commit();
        } catch (SQLException e) {
            throw new DataAccessException(Table.PrelevementAutomatique, Order.DELETE, "Erreur accès", e);
        }
    }
}