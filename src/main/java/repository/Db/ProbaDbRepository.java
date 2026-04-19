package repository.Db;

import model.Proba;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import utils.JdbcUtils;
import repository.ProbaRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class ProbaDbRepository implements ProbaRepository {
    private JdbcUtils dbUtils;
    private static final Logger logger = LogManager.getLogger(ProbaDbRepository.class);

    public ProbaDbRepository(Properties props) {
        logger.info("Initializare ProbaDbRepository cu proprietatile: {}", props);
        dbUtils = new JdbcUtils(props);
    }

    @Override
    public Proba findOne(Long id) {
        logger.info("Se cauta proba cu id-ul: {}", id);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("SELECT * FROM Probe WHERE id = ?")) {
            preStmt.setLong(1, id);
            try (ResultSet result = preStmt.executeQuery()) {
                if (result.next()) {
                    return new Proba(
                            result.getLong("id"),
                            result.getInt("distanta"),
                            result.getString("stil")
                    );
                }
            }
        } catch (SQLException e) {
            logger.error("Eroare la findOne Probe: {}", e);
        }
        return null;
    }

    @Override
    public Iterable<Proba> findAll() {
        logger.info("Se preiau toate probele din baza de date");
        List<Proba> probe = new ArrayList<>();
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("SELECT * FROM Probe")) {
            try (ResultSet result = preStmt.executeQuery()) {
                while (result.next()) {
                    probe.add(new Proba(
                            result.getLong("id"),
                            result.getInt("distanta"),
                            result.getString("stil")
                    ));
                }
            }
        } catch (SQLException e) {
            logger.error("Eroare la findAll Probe: {}", e);
        }
        return probe;
    }

    @Override
    public Proba save(Proba entity) {
        logger.info("Se salveaza proba: {}", entity);
        Connection con = dbUtils.getConnection();

        try (PreparedStatement preStmt = con.prepareStatement(
                "INSERT INTO Probe (distanta, stil) VALUES (?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {


            if (entity.getDistanta() == null) preStmt.setNull(1, Types.INTEGER);
            else preStmt.setInt(1, entity.getDistanta());

            preStmt.setString(2, entity.getStil());
            preStmt.executeUpdate();


            try (ResultSet generatedKeys = preStmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    entity.setId(generatedKeys.getLong(1));
                    logger.info("Proba salvata cu ID: {}", entity.getId());
                }
            }
        } catch (SQLException e) {
            logger.error("Eroare la save Probe: {}", e);
        }
        return entity;
    }

    @Override
    public Proba delete(Long id) {
        logger.info("Se sterge proba cu id-ul: {}", id);
        Proba probaDeSters = findOne(id);
        if (probaDeSters == null) return null;

        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("DELETE FROM Probe WHERE id = ?")) {
            preStmt.setLong(1, id);
            preStmt.executeUpdate();
            logger.info("Proba stearsa cu succes.");
        } catch (SQLException e) {
            logger.error("Eroare la delete Probe: {}", e);
        }
        return probaDeSters;
    }

    @Override
    public Proba update(Proba entity) {
        logger.info("Se actualizeaza proba cu id-ul: {}", entity.getId());
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("UPDATE Probe SET distanta = ?, stil = ? WHERE id = ?")) {
            preStmt.setInt(1, entity.getDistanta());
            preStmt.setString(2, entity.getStil());
            preStmt.setLong(3, entity.getId());
            preStmt.executeUpdate();
            logger.info("Proba actualizata cu succes.");
        } catch (SQLException e) {
            logger.error("Eroare la update Probe: {}", e);
        }
        return entity;
    }
}