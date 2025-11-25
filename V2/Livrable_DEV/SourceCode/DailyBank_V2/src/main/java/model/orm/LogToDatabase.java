package model.orm;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.SQLTimeoutException;
import model.orm.exception.DatabaseConnexionException;

public class LogToDatabase {

    // ----- Paramètres MySQL avec XAMPP -----
    private static final String user = "root";
    private static final String passwd = ""; // pas de mot de passe avec XAMPP

    // URL MySQL local
    private static final String urlMySQL = "jdbc:mysql://localhost:3306/saedailybank?useSSL=false&serverTimezone=UTC";

    // Connexion
    private static Connection currentConnexion = null;

    // Chargement du driver MySQL
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException cnfe) {
            System.err.println("Driver MySQL introuvable : " + cnfe.getMessage());
            System.exit(0);
        }
    }

    public static Connection getConnexion() throws DatabaseConnexionException {

        if (LogToDatabase.currentConnexion != null) {
            try {
                if (LogToDatabase.currentConnexion.isValid(0)) {
                    return LogToDatabase.currentConnexion;
                }
            } catch (SQLException e) {
                // on réessaie une nouvelle connexion
            }
            try {
                LogToDatabase.currentConnexion.close();
            } catch (SQLException e) {}
            LogToDatabase.currentConnexion = null;
        }

        try {
            LogToDatabase.currentConnexion =
                    DriverManager.getConnection(urlMySQL, user, passwd);
            LogToDatabase.currentConnexion.setAutoCommit(false);

        } catch (SQLTimeoutException e) {
            LogToDatabase.currentConnexion = null;
            throw new DatabaseConnexionException("Timeout de connexion MySQL", e);

        } catch (SQLException e) {
            LogToDatabase.currentConnexion = null;
            throw new DatabaseConnexionException("Connexion MySQL impossible", e);
        }

        return LogToDatabase.currentConnexion;
    }

    public static void closeConnexion() throws DatabaseConnexionException {
        if (LogToDatabase.currentConnexion != null) {
            try {
                LogToDatabase.currentConnexion.close();
                LogToDatabase.currentConnexion = null;
            } catch (SQLException e) {
                throw new DatabaseConnexionException("Erreur fermeture connexion", e);
            }
        }
    }
}
