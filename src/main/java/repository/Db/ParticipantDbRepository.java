package repository.Db;

import model.Participant;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import utils.JdbcUtils;
import repository.ParticipantRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class ParticipantDbRepository implements ParticipantRepository {
    private JdbcUtils dbUtils;
    private static final Logger logger = LogManager.getLogger(ParticipantDbRepository.class);

    public ParticipantDbRepository(Properties props) {
        logger.info("Initializare ParticipantDbRepository");
        dbUtils = new JdbcUtils(props);
    }

    @Override
    public Participant save(Participant entity) {
        logger.info("Salvare participant: {}", entity.getNume());
        Connection con = dbUtils.getConnection();


        try (PreparedStatement preStmt = con.prepareStatement(
                "INSERT INTO Participanti (nume, varsta) VALUES (?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {

            preStmt.setString(1, entity.getNume());
            preStmt.setInt(2, entity.getVarsta());
            preStmt.executeUpdate();


            try (ResultSet generatedKeys = preStmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    entity.setId(generatedKeys.getLong(1));
                    logger.info("Participant salvat cu succes, ID generat: {}", entity.getId());
                }
            }
        } catch (SQLException e) {
            logger.error("Eroare la save Participant: {}", e);
        }
        return entity;
    }

    @Override
    public Iterable<Participant> findByProba(Long idProba) {
        logger.info("Cautare participanti pentru proba cu id-ul: {}", idProba);
        List<Participant> participanti = new ArrayList<>();
        Connection con = dbUtils.getConnection();

        String query = "SELECT p.* FROM Participanti p " +
                "JOIN Inscrieri i ON p.id = i.idParticipant " +
                "WHERE i.idProba = ?";

        try (PreparedStatement preStmt = con.prepareStatement(query)) {
            preStmt.setLong(1, idProba);
            try (ResultSet result = preStmt.executeQuery()) {
                while (result.next()) {
                    participanti.add(new Participant(
                            result.getLong("id"),
                            result.getString("nume"),
                            result.getInt("varsta")
                    ));
                }
            }
        } catch (SQLException e) {
            logger.error("Eroare la findByProba: {}", e);
        }
        return participanti;
    }

    @Override
    public Participant findOne(Long id) {
        logger.info("Cautare participant cu id: {}", id);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("SELECT * FROM Participanti WHERE id=?")) {
            preStmt.setLong(1, id);
            try (ResultSet result = preStmt.executeQuery()) {
                if (result.next()) {
                    return new Participant(
                            result.getLong("id"),
                            result.getString("nume"),
                            result.getInt("varsta")
                    );
                }
            }
        } catch (SQLException e) {
            logger.error("Eroare la findOne Participant: {}", e);
        }
        return null;
    }

    @Override
    public Iterable<Participant> findAll() {
        logger.info("Se preiau toti participantii din baza de date");
        List<Participant> participanti = new ArrayList<>();
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("SELECT * FROM Participanti")) {
            try (ResultSet result = preStmt.executeQuery()) {
                while (result.next()) {
                    participanti.add(new Participant(
                            result.getLong("id"),
                            result.getString("nume"),
                            result.getInt("varsta")
                    ));
                }
            }
        } catch (SQLException e) {
            logger.error("Eroare la findAll Participanti: {}", e);
        }
        return participanti;
    }

    @Override
    public Participant delete(Long id) {
        logger.info("Stergere participant cu id: {}", id);
        Participant p = findOne(id);
        if (p == null) return null;

        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("DELETE FROM Participanti WHERE id=?")) {
            preStmt.setLong(1, id);
            preStmt.executeUpdate();
            logger.info("Participant sters cu succes.");
        } catch (SQLException e) {
            logger.error("Eroare la delete Participant: {}", e);
        }
        return p;
    }

    @Override
    public Participant update(Participant entity) {
        logger.info("Actualizare participant cu id: {}", entity.getId());
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("UPDATE Participanti SET nume=?, varsta=? WHERE id=?")) {
            preStmt.setString(1, entity.getNume());
            preStmt.setInt(2, entity.getVarsta());
            preStmt.setLong(3, entity.getId());
            preStmt.executeUpdate();
            logger.info("Participant actualizat cu succes.");
        } catch (SQLException e) {
            logger.error("Eroare la update Participant: {}", e);
        }
        return entity;
    }
}