package service.db;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.SQLException;

public class DatabaseSetup {
    public static void initializeDatabase() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            String sqlVehicle = "CREATE TABLE IF NOT EXISTS vehicle (" +
                                "plate VARCHAR(20) PRIMARY KEY, " +
                                "model VARCHAR(100), " +
                                "color VARCHAR(50), " +
                                "type VARCHAR(20))";
            stmt.execute(sqlVehicle);

            String sqlSpot = "CREATE TABLE IF NOT EXISTS parking_spot (" +
                             "id SERIAL PRIMARY KEY, " +
                             "number INT UNIQUE NOT NULL, " +
                             "occupied BOOLEAN DEFAULT FALSE)";
            stmt.execute(sqlSpot);

            String sqlRecord = "CREATE TABLE IF NOT EXISTS parking_record (" +
                               "id SERIAL PRIMARY KEY, " +
                               "vehicle_plate VARCHAR(20) REFERENCES vehicle(plate), " +
                               "spot_number INT REFERENCES parking_spot(number), " +
                               "entry_time TIMESTAMP NOT NULL, " +
                               "exit_time TIMESTAMP, " +
                               "amount_paid DECIMAL(10, 2))";
            stmt.execute(sqlRecord);

            for (int i = 1; i <= 10; i++) {
                String checkSpot = "INSERT INTO parking_spot (number, occupied) " +
                                   "SELECT " + i + ", FALSE " +
                                   "WHERE NOT EXISTS (SELECT 1 FROM parking_spot WHERE number = " + i + ")";
                stmt.execute(checkSpot);
            }

        } catch (SQLException e) {
            System.err.println("Erro ao inicializar banco de dados: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
