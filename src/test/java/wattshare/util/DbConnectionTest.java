package wattshare.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.jupiter.api.Test;

class DbConnectionTest {

    @Test
    void connectsToOracle() throws SQLException {
        try (Connection connection = DbConnection.open();
                Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery("SELECT 1 FROM dual")) {
            assertTrue(result.next());
            assertEquals(1, result.getInt(1));
        }
    }
}
