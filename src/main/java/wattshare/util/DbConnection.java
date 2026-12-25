package wattshare.util;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Opens Oracle connections using db.properties in the project root. */
public final class DbConnection {

    private static final Path CONFIG = Path.of("db.properties");

    private DbConnection() {
    }

    public static Connection open() throws SQLException {
        Properties config = new Properties();
        try (Reader reader = Files.newBufferedReader(CONFIG)) {
            config.load(reader);
        } catch (IOException e) {
            throw new SQLException("Cannot read " + CONFIG.toAbsolutePath()
                    + ". Copy db.properties.example to db.properties.", e);
        }
        return DriverManager.getConnection(
                config.getProperty("db.url"),
                config.getProperty("db.user"),
                config.getProperty("db.password"));
    }
}
