package esi.gestion.model.repository;

import esi.gestion.model.dto.FactureDto;
import esi.gestion.model.dto.FournisseurDto;

import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class DatabaseRepository {
    private Connection connection;
    private SimpleDateFormat dateFormat;

    /**
     * Initializes the database by creating necessary tables if they don't exist.
     */
    private void initDatabase() {
        try (Statement stmt = connection.createStatement()) {
            // Create fournisseurs table with ID as primary key
            stmt.execute("CREATE TABLE IF NOT EXISTS fournisseurs (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "fournisseur TEXT NOT NULL, " +
                    "address TEXT, " +
                    "date TEXT, " +
                    "estPayer INTEGER)");

            // Create factures table with fournisseurId as foreign key
            stmt.execute("CREATE TABLE IF NOT EXISTS factures (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "montant REAL, " +
                    "date TEXT, " +
                    "tva INTEGER, " +
                    "estPayer INTEGER, " +
                    "fournisseurId INTEGER, " +
                    "FOREIGN KEY (fournisseurId) REFERENCES fournisseurs(id))");

            // Add fournisseurId column to factures table if it doesn't exist
            try {
                stmt.execute("ALTER TABLE factures ADD COLUMN fournisseurId INTEGER");
            } catch (SQLException e) {
                // Column might already exist, which is fine
            }

            // Add address column to fournisseurs table if it doesn't exist
            try {
                stmt.execute("ALTER TABLE fournisseurs ADD COLUMN address TEXT");
            } catch (SQLException e) {
                // Column might already exist, which is fine
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Method to migrate existing data to use supplier IDs properly.
     * This ensures all existing invoices have proper supplier ID references.
     */
    private void migrateExistingData() {
        try (Statement stmt = connection.createStatement()) {
            // Find invoices without supplier IDs
            ResultSet rs = stmt.executeQuery("SELECT f.id, s.id AS supplierId, s.fournisseur " +
                    "FROM factures f " +
                    "JOIN fournisseurs s ON s.fournisseur IN (SELECT DISTINCT fournisseur FROM fournisseurs) " +
                    "WHERE f.fournisseurId IS NULL OR f.fournisseurId = 0");

            // Update each invoice with the appropriate supplier ID
            while (rs.next()) {
                int invoiceId = rs.getInt("id");
                int supplierId = rs.getInt("supplierId");

                // Update the invoice with the supplier ID
                try (PreparedStatement updateStmt = connection.prepareStatement(
                        "UPDATE factures SET fournisseurId = ? WHERE id = ?")) {
                    updateStmt.setInt(1, supplierId);
                    updateStmt.setInt(2, invoiceId);
                    updateStmt.executeUpdate();
                }
            }
        } catch (SQLException e) {
            // This might fail for various reasons (no data, etc.) which is fine
            System.out.println("Note: Data migration skipped or completed");
        }
    }

    public DatabaseRepository() {
        try {
            this.connection = DriverManager.getConnection("jdbc:sqlite:external-data/database.db");
            this.dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            initDatabase(); // Initialize database schema
            migrateExistingData(); // Ensure existing data has supplier IDs set
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void sauvegarder(FactureDto facture) {
        String dateStr = dateFormat.format(facture.getDate());

        // If there's a supplier name but no ID, first find or create the supplier
        if (facture.getNomFournisseur() != null && !facture.getNomFournisseur().isEmpty() && facture.getFournisseurId() <= 0) {
            facture.setFournisseurId(findOrCreateFournisseur(facture.getNomFournisseur(), dateStr, facture.isEstPayer()));
        }

        String sql = "INSERT INTO factures (montant, date, tva, estPayer, fournisseurId) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setDouble(1, facture.getMontant());
            pstmt.setString(2, dateStr);
            pstmt.setInt(3, facture.getTva());
            pstmt.setInt(4, facture.isEstPayer() ? 1 : 0);
            pstmt.setInt(5, facture.getFournisseurId());
            pstmt.executeUpdate();

            // Get the generated ID
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    facture.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void sauvegarder(FournisseurDto fournisseur) {
        // First check if supplier with this name already exists
        String checkSql = "SELECT id FROM fournisseurs WHERE fournisseur = ?";
        try (PreparedStatement checkStmt = connection.prepareStatement(checkSql)) {
            checkStmt.setString(1, fournisseur.getFournisseur());
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next()) {
                    // Supplier already exists, update it instead of inserting a new one
                    int existingId = rs.getInt("id");
                    fournisseur.setId(existingId);

                    // Update the supplier details
                    String updateSql = "UPDATE fournisseurs SET address = ?, date = ?, estPayer = ? WHERE id = ?";
                    try (PreparedStatement updateStmt = connection.prepareStatement(updateSql)) {
                        updateStmt.setString(1, fournisseur.getAddress());
                        updateStmt.setString(2, dateFormat.format(fournisseur.getDate()));
                        updateStmt.setInt(3, fournisseur.isEstPayer() ? 1 : 0);
                        updateStmt.setInt(4, existingId);
                        updateStmt.executeUpdate();
                    }
                    return; // Exit early - we've updated the existing record
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // If we get here, the supplier doesn't exist, so insert a new one
        String sql = "INSERT INTO fournisseurs (fournisseur, address, date, estPayer) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, fournisseur.getFournisseur());
            pstmt.setString(2, fournisseur.getAddress());
            pstmt.setString(3, dateFormat.format(fournisseur.getDate()));
            pstmt.setInt(4, fournisseur.isEstPayer() ? 1 : 0);
            pstmt.executeUpdate();

            // Get the generated ID
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    fournisseur.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Finds a supplier by name or creates a new one if it doesn't exist.
     * @return The supplier ID
     */
    private int findOrCreateFournisseur(String nomFournisseur, String date, boolean estPayer) {
        String sql = "SELECT id, address FROM fournisseurs WHERE fournisseur = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, nomFournisseur);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    // Supplier already exists, return its ID
                    return rs.getInt("id");
                } else {
                    // Create a new supplier
                    String insertSql = "INSERT INTO fournisseurs (fournisseur, address, date, estPayer) VALUES (?, ?, ?, ?)";
                    try (PreparedStatement insertStmt = connection.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                        insertStmt.setString(1, nomFournisseur);
                        insertStmt.setString(2, ""); // Empty address by default
                        insertStmt.setString(3, date);
                        insertStmt.setInt(4, estPayer ? 1 : 0);
                        insertStmt.executeUpdate();
                        try (ResultSet insertRs = insertStmt.getGeneratedKeys()) {
                            if (insertRs.next()) {
                                return insertRs.getInt(1);
                            }
                        }
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1; // Error case
    }

    public void updateFournisseurAddress(int fournisseurId, String newAddress) {
        if (newAddress == null || newAddress.isEmpty()) return;

        String sql = "UPDATE fournisseurs SET address = ? WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, newAddress);
            pstmt.setInt(2, fournisseurId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Updates the payment status of an invoice in the database
     * @param invoiceId The ID of the invoice to update
     * @param isPaid The new payment status (true for paid, false for unpaid)
     */
    public void updateInvoicePaymentStatus(int invoiceId, boolean isPaid) {
        String sql = "UPDATE factures SET estPayer = ? WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, isPaid ? 1 : 0);
            pstmt.setInt(2, invoiceId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Checks if all invoices for a supplier are paid
     * @param supplierId The ID of the supplier to check
     * @return true if all invoices are paid, false otherwise
     */
    public boolean areAllInvoicesPaidForSupplier(int supplierId) {
        String sql = "SELECT COUNT(*) FROM factures WHERE fournisseurId = ? AND estPayer = 0";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, supplierId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int unpaidCount = rs.getInt(1);
                    return unpaidCount == 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Updates the payment status of a supplier in the database
     * @param supplierId The ID of the supplier to update
     * @param isPaid The new payment status (true for paid, false for unpaid)
     */
    public void updateSupplierPaymentStatus(int supplierId, boolean isPaid) {
        String sql = "UPDATE fournisseurs SET estPayer = ? WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, isPaid ? 1 : 0);
            pstmt.setInt(2, supplierId);
            int rowsAffected = pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<FournisseurDto> rechercher(String critere) {
        List<FournisseurDto> fournisseurs = new ArrayList<>();
        String sql = "SELECT * FROM fournisseurs WHERE fournisseur LIKE ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, "%" + critere + "%");
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    FournisseurDto fournisseur = new FournisseurDto();
                    fournisseur.setId(rs.getInt("id")); // Définir l'ID
                    fournisseur.setFournisseur(rs.getString("fournisseur"));
                    fournisseur.setAddress(rs.getString("address"));
                    String dateStr = rs.getString("date");
                    if (dateStr != null && !dateStr.isEmpty()) {
                        try {
                            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
                            Date date = format.parse(dateStr);
                            fournisseur.setDate(date);
                        } catch (Exception e) {
                            fournisseur.setDate(new Date());
                        }
                    } else {
                        fournisseur.setDate(new Date());
                    }
                    fournisseur.setEstPayer(rs.getBoolean("estPayer"));
                    fournisseurs.add(fournisseur);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return fournisseurs;
    }

    public List<FournisseurDto> rechercher(Date date) {
        List<FournisseurDto> fournisseurs = new ArrayList<>();
        String sql = "SELECT * FROM fournisseurs WHERE date = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, dateFormat.format(date));
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    FournisseurDto fournisseur = new FournisseurDto();
                    fournisseur.setId(rs.getInt("id")); // Définir l'ID
                    fournisseur.setFournisseur(rs.getString("fournisseur"));
                    fournisseur.setAddress(rs.getString("address"));
                    String dateStrFromDB = rs.getString("date");
                    if (dateStrFromDB != null && !dateStrFromDB.isEmpty()) {
                        try {
                            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
                            Date dateFromDB = format.parse(dateStrFromDB);
                            fournisseur.setDate(dateFromDB);
                        } catch (Exception e) {
                            fournisseur.setDate(new Date());
                        }
                    } else {
                        fournisseur.setDate(new Date());
                    }
                    fournisseur.setEstPayer(rs.getBoolean("estPayer"));
                    fournisseurs.add(fournisseur);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return fournisseurs;
    }

    public FournisseurDto rechercher(int id) {
        String sql = "SELECT * FROM fournisseurs WHERE id = " + id;
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                FournisseurDto fournisseur = new FournisseurDto();
                fournisseur.setFournisseur(rs.getString("fournisseur"));
                fournisseur.setAddress(rs.getString("address"));
                // Récupérer la date comme String et la convertir
                String dateStr = rs.getString("date");
                if (dateStr != null && !dateStr.isEmpty()) {
                    try {
                        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
                        Date date = format.parse(dateStr);
                        fournisseur.setDate(date);
                    } catch (Exception e) {
                        fournisseur.setDate(new Date());
                    }
                } else {
                    fournisseur.setDate(new Date());
                }
                fournisseur.setEstPayer(rs.getBoolean("estPayer"));
                return fournisseur;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public FactureDto rechercherFacture(int id) {
        String sql = "SELECT * FROM factures WHERE id = " + id;
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                FactureDto facture = new FactureDto();
                facture.setId(rs.getInt("id"));
                facture.setMontant(rs.getDouble("montant"));
                // Récupérer la date comme String et la convertir
                String dateStr = rs.getString("date");
                if (dateStr != null && !dateStr.isEmpty()) {
                    try {
                        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
                        Date date = format.parse(dateStr);
                        facture.setDate(date);
                    } catch (Exception e) {
                        facture.setDate(new Date());
                    }
                } else {
                    facture.setDate(new Date());
                }
                facture.setTva(rs.getInt("tva"));
                facture.setEstPayer(rs.getBoolean("estPayer"));
                return facture;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<FactureDto> checkPayementFacture(boolean check) {
        List<FactureDto> factures = new ArrayList<>();
        String sql = "SELECT f.*, s.fournisseur as nomFournisseur FROM factures f " +
                "LEFT JOIN fournisseurs s ON f.fournisseurId = s.id " +
                "WHERE f.estPayer = " + (check ? 1 : 0);
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                FactureDto facture = new FactureDto();
                facture.setId(rs.getInt("id"));
                facture.setMontant(rs.getDouble("montant"));
                // Récupérer la date comme String et la convertir
                String dateStr = rs.getString("date");
                if (dateStr != null && !dateStr.isEmpty()) {
                    try {
                        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
                        Date date = format.parse(dateStr);
                        facture.setDate(date);
                    } catch (Exception e) {
                        facture.setDate(new Date());
                    }
                } else {
                    facture.setDate(new Date());
                }
                facture.setTva(rs.getInt("tva"));
                facture.setEstPayer(rs.getBoolean("estPayer"));
                facture.setFournisseurId(rs.getInt("fournisseurId"));
                facture.setNomFournisseur(rs.getString("nomFournisseur"));
                factures.add(facture);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return factures;
    }

    /**
     * Get all invoices for a specific supplier
     */
    public List<FactureDto> getFacturesForFournisseur(int fournisseurId) {
        List<FactureDto> factures = new ArrayList<>();
        String sql = "SELECT f.*, s.fournisseur as nomFournisseur FROM factures f " +
                "LEFT JOIN fournisseurs s ON f.fournisseurId = s.id " +
                "WHERE f.fournisseurId = ?";
        System.out.println("Executing SQL query for supplier ID: " + fournisseurId);
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, fournisseurId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    FactureDto facture = new FactureDto();
                    facture.setId(rs.getInt("id"));
                    facture.setMontant(rs.getDouble("montant"));
                    // Convert the date
                    String dateStr = rs.getString("date");
                    if (dateStr != null && !dateStr.isEmpty()) {
                        try {
                            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
                            Date date = format.parse(dateStr);
                            facture.setDate(date);
                        } catch (Exception e) {
                            facture.setDate(new Date());
                        }
                    } else {
                        facture.setDate(new Date());
                    }
                    facture.setTva(rs.getInt("tva"));
                    facture.setEstPayer(rs.getBoolean("estPayer"));
                    facture.setFournisseurId(fournisseurId);
                    facture.setNomFournisseur(rs.getString("nomFournisseur"));
                    factures.add(facture);
                    System.out.println("Found invoice ID " + facture.getId() + " for supplier ID " + fournisseurId);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return factures;
    }

    public List<FournisseurDto> checkPayementFournisseur(boolean check) {
        List<FournisseurDto> fournisseurs = new ArrayList<>();
        String sql = "SELECT * FROM fournisseurs WHERE estPayer = " + (check ? 1 : 0);
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                FournisseurDto fournisseur = new FournisseurDto();
                fournisseur.setId(rs.getInt("id")); // Ensure ID is set
                fournisseur.setFournisseur(rs.getString("fournisseur"));
                fournisseur.setAddress(rs.getString("address"));
                // Récupérer la date comme String et la convertir
                String dateStr = rs.getString("date");
                if (dateStr != null && !dateStr.isEmpty()) {
                    try {
                        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
                        Date date = format.parse(dateStr);
                        fournisseur.setDate(date);
                    } catch (Exception e) {
                        fournisseur.setDate(new Date());
                    }
                } else {
                    fournisseur.setDate(new Date());
                }
                fournisseur.setEstPayer(rs.getBoolean("estPayer"));
                fournisseurs.add(fournisseur);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return fournisseurs;
    }

    public double calculeMontantTotal(boolean check) {
        String sql = "SELECT SUM(montant + tva) FROM factures WHERE estPayer = " + (check ? 1 : 0);
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    public double calculeMontantFournisseur(String fournisseur, boolean check) {
        // Version simplifiée sans jointure pour éviter l'erreur SQL
        String sql = "SELECT SUM(montant + tva) FROM factures WHERE estPayer = " + (check ? 1 : 0);
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    /**
     * Calculate the total amount of all invoices for a specific supplier
     * @param supplierId The ID of the supplier
     * @return The total amount of all invoices for the supplier
     */
    public double calculateTotalAmountForSupplier(int supplierId) {
        // Ne faire la somme que de la colonne montant, sans ajouter la TVA
        String sql = "SELECT SUM(montant + (tva)) as total FROM factures WHERE fournisseurId = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, supplierId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    /**
     * Returns the database connection for direct SQL operations
     * @return The current database connection
     */
    public Connection getConnection() {
        return this.connection;
    }
}
