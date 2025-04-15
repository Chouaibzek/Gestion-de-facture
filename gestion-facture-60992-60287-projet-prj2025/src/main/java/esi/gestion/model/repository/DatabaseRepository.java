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

    public DatabaseRepository() {
        try {
            this.connection = DriverManager.getConnection("jdbc:sqlite:external-data/database.db");
            this.dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void sauvegarder(FactureDto facture) {
        String dateStr = dateFormat.format(facture.getDate());
        String sql = "INSERT INTO factures (montant, date, tva, estPayer) VALUES (" +
                facture.getMontant() + ", '" +
                dateStr + "', " +
                facture.getTva() + ", " +
                (facture.isEstPayer() ? 1 : 0) + ")";

        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void sauvegarder(FournisseurDto fournisseur) {
        String sql = "INSERT INTO fournisseurs (fournisseur, date, estPayer) VALUES (?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, fournisseur.getFournisseur());
            pstmt.setString(2, dateFormat.format(fournisseur.getDate()));
            pstmt.setInt(3, fournisseur.isEstPayer() ? 1 : 0);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    public List<FournisseurDto> rechercher(String critere) {
        List<FournisseurDto> fournisseurs = new ArrayList<>();
        String sql = "SELECT * FROM fournisseurs WHERE fournisseur LIKE '%" + critere + "%'";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                FournisseurDto fournisseur = new FournisseurDto();
                fournisseur.setId(rs.getInt("id"));
                fournisseur.setFournisseur(rs.getString("fournisseur"));
                fournisseur.setDate(rs.getDate("date"));
                fournisseur.setEstPayer(rs.getBoolean("estPayer"));
                fournisseurs.add(fournisseur);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return fournisseurs;
    }

    public List<FournisseurDto> rechercher(Date date) {
        List<FournisseurDto> fournisseurs = new ArrayList<>();
        String dateStr = dateFormat.format(date);
        String sql = "SELECT * FROM fournisseurs WHERE date = '" + dateStr + "'";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                FournisseurDto fournisseur = new FournisseurDto();
                fournisseur.setId(rs.getInt("id"));
                fournisseur.setFournisseur(rs.getString("fournisseur"));
                fournisseur.setDate(rs.getDate("date"));
                fournisseur.setEstPayer(rs.getBoolean("estPayer"));
                fournisseurs.add(fournisseur);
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
                fournisseur.setId(rs.getInt("id"));
                fournisseur.setFournisseur(rs.getString("fournisseur"));
                fournisseur.setDate(rs.getDate("date"));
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
                facture.setDate(rs.getDate("date"));
                facture.setTva(rs.getInt("tva"));
                facture.setEstPayer(rs.getBoolean("estPayer"));
                return facture;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<FournisseurDto> checkPayementFournisseur(boolean check) {
        List<FournisseurDto> fournisseurs = new ArrayList<>();
        String sql = "SELECT * FROM fournisseurs WHERE estPayer = " + (check ? 1 : 0);

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                FournisseurDto fournisseur = new FournisseurDto();
                fournisseur.setId(rs.getInt("id"));
                fournisseur.setFournisseur(rs.getString("fournisseur"));
                fournisseur.setDate(rs.getDate("date"));
                fournisseur.setEstPayer(rs.getBoolean("estPayer"));
                fournisseurs.add(fournisseur);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return fournisseurs;
    }

    public List<FactureDto> checkPayementFacture(boolean check) {
        List<FactureDto> factures = new ArrayList<>();
        String sql = "SELECT * FROM factures WHERE estPayer = " + (check ? 1 : 0);

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                FactureDto facture = new FactureDto();
                facture.setId(rs.getInt("id"));
                facture.setMontant(rs.getDouble("montant"));
                facture.setDate(rs.getDate("date"));
                facture.setTva(rs.getInt("tva"));
                facture.setEstPayer(rs.getBoolean("estPayer"));
                factures.add(facture);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return factures;
    }

    public double calculeMontantTotal(boolean check) {
        String sql = "SELECT SUM(montant) FROM factures WHERE estPayer = " + (check ? 1 : 0);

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
        String sql = "SELECT SUM(f.montant) FROM factures f JOIN fournisseurs fr ON f.fournisseur_id = fr.id WHERE fr.fournisseur = '" +
                fournisseur + "' AND f.estPayer = " + (check ? 1 : 0);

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
}
