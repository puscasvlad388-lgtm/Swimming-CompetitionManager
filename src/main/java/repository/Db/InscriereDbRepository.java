package repository.Db;

import model.Inscriere;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import repository.InscriereRepository;
import utils.JdbcUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class InscriereDbRepository implements InscriereRepository {
    private JdbcUtils dbUtils;
    private static final Logger logger = LogManager.getLogger(InscriereDbRepository.class);

    public InscriereDbRepository(Properties props) {
        logger.info("Initializare InscriereDbRepository");
        dbUtils = new JdbcUtils(props);
    }

    @Override
    public Inscriere save(Inscriere entity) {
        logger.info("Salvare inscriere pentru Participant ID: {} la Proba ID: {}",
                entity.getIdParticipant(), entity.getIdProba());
        Connection con = dbUtils.getConnection();


        try (PreparedStatement preStmt = con.prepareStatement(
                "INSERT INTO Inscrieri (idParticipant, idProba) VALUES (?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {


            if (entity.getIdParticipant() == null) preStmt.setNull(1, Types.BIGINT);
            else preStmt.setLong(1, entity.getIdParticipant());

            if (entity.getIdProba() == null) preStmt.setNull(2, Types.BIGINT);
            else preStmt.setLong(2, entity.getIdProba());

            int result = preStmt.executeUpdate();


            try (ResultSet generatedKeys = preStmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    entity.setId(generatedKeys.getLong(1));
                    logger.info("Inscriere salvata cu succes, ID generat: {}", entity.getId());
                }
            }
        } catch (SQLException e) {
            logger.error("Eroare la save Inscriere: {}", e);
        }
        return entity;
    }

    @Override
    public Inscriere findOne(Long id) {
        logger.info("Se cauta inscrierea cu id: {}", id);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("SELECT * FROM Inscrieri WHERE id=?")) {
            preStmt.setLong(1, id);
            try (ResultSet result = preStmt.executeQuery()) {
                if (result.next()) {
                    return new Inscriere(
                            result.getLong("id"),
                            result.getLong("idParticipant"),
                            result.getLong("idProba")
                    );
                }
            }
        } catch (SQLException e) {
            logger.error("Eroare la findOne Inscriere: {}", e);
        }
        return null;
    }

    @Override
    public Iterable<Inscriere> findAll() {
        logger.info("Se preiau toate inscrierile");
        List<Inscriere> inscrieri = new ArrayList<>();
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("SELECT * FROM Inscrieri")) {
            try (ResultSet result = preStmt.executeQuery()) {
                while (result.next()) {
                    inscrieri.add(new Inscriere(
                            result.getLong("id"),
                            result.getLong("idParticipant"),
                            result.getLong("idProba")
                    ));
                }
            }
        } catch (SQLException e) {
            logger.error("Eroare la findAll Inscrieri: {}", e);
        }
        return inscrieri;
    }

    @Override
    public Inscriere delete(Long id) {
        logger.info("Se sterge inscrierea cu id: {}", id);
        Inscriere inscriere = findOne(id);
        if (inscriere == null) return null;

        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("DELETE FROM Inscrieri WHERE id=?")) {
            preStmt.setLong(1, id);
            preStmt.executeUpdate();
            logger.info("Inscriere stearsa cu succes.");
        } catch (SQLException e) {
            logger.error("Eroare la delete Inscriere: {}", e);
        }
        return inscriere;
    }

    @Override
    public Inscriere update(Inscriere entity) {
        logger.info("Se actualizeaza inscrierea cu id: {}", entity.getId());
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("UPDATE Inscrieri SET idParticipant=?, idProba=? WHERE id=?")) {
            preStmt.setLong(1, entity.getIdParticipant());
            preStmt.setLong(2, entity.getIdProba());
            preStmt.setLong(3, entity.getId());
            preStmt.executeUpdate();
            logger.info("Inscriere actualizata cu succes.");
        } catch (SQLException e) {
            logger.error("Eroare la update Inscriere: {}", e);
        }
        return entity;
    }

    @Override
    public Iterable<Inscriere> findByParticipant(Long idParticipant) {
        logger.info("Se cauta inscrierile pentru participantul cu id: {}", idParticipant);
        List<Inscriere> inscrieri = new ArrayList<>();
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("SELECT * FROM Inscrieri WHERE idParticipant=?")) {
            preStmt.setLong(1, idParticipant);
            try (ResultSet result = preStmt.executeQuery()) {
                while (result.next()) {
                    inscrieri.add(new Inscriere(
                            result.getLong("id"),
                            result.getLong("idParticipant"),
                            result.getLong("idProba")
                    ));
                }
            }
        } catch (SQLException e) {
            logger.error("Eroare la findByParticipant: {}", e);
        }
        return inscrieri;
    }
}