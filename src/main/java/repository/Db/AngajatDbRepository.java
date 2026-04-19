package repository.Db;

import model.Angajat;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import repository.AngajatRepository;
import utils.JdbcUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class AngajatDbRepository implements AngajatRepository {
    private JdbcUtils dbUtils;
    private static final Logger logger = LogManager.getLogger(AngajatDbRepository.class);

    public AngajatDbRepository(Properties props) {
        logger.info("Initializare AngajatDbRepository cu proprietatile: {}", props);
        dbUtils = new JdbcUtils(props);
    }

    @Override
    public Angajat findByUsernameAndPassword(String username, String password) {
        logger.info("Se cauta angajatul cu username: {}", username);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("SELECT * FROM Angajati WHERE username=? AND password=?")) {
            preStmt.setString(1, username);
            preStmt.setString(2, password);
            try (ResultSet result = preStmt.executeQuery()) {
                if (result.next()) {
                    Long id = result.getLong("id");
                    return new Angajat(id, username, password);
                }
            }
        } catch (SQLException e) {
            logger.error("Eroare la cautarea in DB: {}", e);
        }
        return null;
    }

    @Override
    public Angajat findOne(Long id) {
        logger.info("Se cauta angajatul cu id: {}", id);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("SELECT * FROM Angajati WHERE id=?")) {
            preStmt.setLong(1, id);
            try (ResultSet result = preStmt.executeQuery()) {
                if (result.next()) {
                    return new Angajat(result.getLong("id"), result.getString("username"), result.getString("password"));
                }
            }
        } catch (SQLException e) {
            logger.error("Eroare la findOne Angajat: {}", e);
        }
        return null;
    }

    @Override
    public Iterable<Angajat> findAll() {
        logger.info("Se preiau toti angajatii");
        List<Angajat> angajati = new ArrayList<>();
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("SELECT * FROM Angajati")) {
            try (ResultSet result = preStmt.executeQuery()) {
                while (result.next()) {
                    angajati.add(new Angajat(result.getLong("id"), result.getString("username"), result.getString("password")));
                }
            }
        } catch (SQLException e) {
            logger.error("Eroare la findAll Angajati: {}", e);
        }
        return angajati;
    }

    @Override
    public Angajat save(Angajat entity) {
        logger.info("Se salveaza angajatul: {}", entity.getUsername());
        Connection con = dbUtils.getConnection();

        try (PreparedStatement preStmt = con.prepareStatement(
                "INSERT INTO Angajati (username, password) VALUES (?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {

            preStmt.setString(1, entity.getUsername());
            preStmt.setString(2, entity.getPassword());
            preStmt.executeUpdate();


            try (ResultSet generatedKeys = preStmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    entity.setId(generatedKeys.getLong(1));
                    logger.info("Angajat salvat cu ID: {}", entity.getId());
                }
            }
        } catch (SQLException e) {
            logger.error("Eroare la salvare Angajat: {}", e);
        }
        return entity;
    }

    @Override
    public Angajat delete(Long id) {
        logger.info("Se sterge angajatul cu id: {}", id);
        Angajat angajat = findOne(id);
        if (angajat == null) return null;

        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("DELETE FROM Angajati WHERE id=?")) {
            preStmt.setLong(1, id);
            preStmt.executeUpdate();
            logger.info("Angajatul a fost sters.");
        } catch (SQLException e) {
            logger.error("Eroare la stergere Angajat: {}", e);
        }
        return angajat;
    }

    @Override
    public Angajat update(Angajat entity) {
        logger.info("Se actualizeaza angajatul: {}", entity.getId());
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("UPDATE Angajati SET username=?, password=? WHERE id=?")) {
            preStmt.setString(1, entity.getUsername());
            preStmt.setString(2, entity.getPassword());
            preStmt.setLong(3, entity.getId());
            preStmt.executeUpdate();
            logger.info("Angajat actualizat cu succes.");
        } catch (SQLException e) {
            logger.error("Eroare la actualizare Angajat: {}", e);
        }
        return entity;
    }
}