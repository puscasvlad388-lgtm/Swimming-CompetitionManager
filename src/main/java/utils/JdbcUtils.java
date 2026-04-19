package utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class JdbcUtils {

    private Properties jdbcProps;
    private static final Logger logger = LogManager.getLogger(JdbcUtils.class);

    public JdbcUtils(Properties props) {
        this.jdbcProps = props;
    }

    private Connection instance = null;


    private Connection getNewConnection() {
        logger.info("Se incearca stabilirea unei noi conexiuni...");
        String url = jdbcProps.getProperty("jdbc.url");
        String user = jdbcProps.getProperty("jdbc.user");
        String pass = jdbcProps.getProperty("jdbc.pass");

        Connection con = null;
        try {
            if (user != null && pass != null) {
                con = DriverManager.getConnection(url, user, pass);
            } else {
                con = DriverManager.getConnection(url);
            }
            logger.info("Conexiune stabilita cu succes la adresa: {}", url);
        } catch (SQLException e) {
            logger.error("Eroare la stabilirea conexiunii: {}", e.getMessage());
        }
        return con;
    }


    public Connection getConnection() {
        logger.info("Se cere conexiunea...");
        try {
            if (instance == null || instance.isClosed()) {
                instance = getNewConnection();
            }
        } catch (SQLException e) {
            logger.error("Eroare la verificarea conexiunii", e);
        }
        return instance;
    }
}