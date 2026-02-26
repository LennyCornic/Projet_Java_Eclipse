package app.db.daos;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.ResultSet; // Ajouté
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;
import javax.sql.DataSource;

public class DatabaseManager {
    private static final String SQL_FILE_PATH = "/sql/database-creation.sql";

    public static void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // 1. Charger et exécuter le script de création (CREATE TABLE IF NOT EXISTS)
            String sqlScript = readSqlFile(SQL_FILE_PATH);
            stmt.executeUpdate(sqlScript);
            System.out.println("Structure de la base de données vérifiée.");

            // 2. Vérifier si la table 'person' contient déjà des données
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) AS total FROM person")) {
                if (rs.next() && rs.getInt("total") == 0) {
                    // La table est vide, on insère les données de démonstration
                    System.out.println("Base vide, insertion des données de test...");
                    
                    stmt.executeUpdate("INSERT INTO person (lastname, firstname, nickname, phone_number, address, email_address, birth_date) VALUES " +
                            "('Gibert', 'Thomas', 'TOM92R', '000000000', '2 rue gambetta', 'Gibert.thomas@student.junia.com', '2005-09-10'), " +
                            "('Cornic', 'Lenny', 'L'Asiat','121212121', '3 rue gambetta', 'lenny.cornic@student.junia.com', '2004-09-04')");
                } else {
                    // La table contient déjà des données, on ne touche à rien !
                    System.out.println("Des données existent déjà. Chargement de la base actuelle.");
                }
            }

        } catch (SQLException | IOException e) {
            System.err.println("Erreur lors de l'initialisation : " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        DataSource dataSource = DataSourceFactory.getDataSource();
        return dataSource.getConnection();
    }

    private static String readSqlFile(String resourcePath) throws IOException {
        InputStream inputStream = DatabaseManager.class.getResourceAsStream(resourcePath);
        if (inputStream == null) {
            throw new IOException("Fichier SQL introuvable : " + resourcePath);
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            return reader.lines().collect(Collectors.joining("\n"));
        }
    }
}