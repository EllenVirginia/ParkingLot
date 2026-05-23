package parkinglot;
import java.sql.*;
import java.time.LocalDateTime;

import service.db.DatabaseConnection;
import vehicles.Vehicle;
import vehicles.cars.Car;
import vehicles.motorcycle.Motorcycle;
import vehicles.pickup.PickupTruck;

import java.time.Duration;

public class ParkingLot {
    
    public ParkingLot() {
    }
    
    public void registerVehicle(Vehicle vehicle) {
        String sql = "INSERT INTO vehicle (plate, model, color, type) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, vehicle.getPlate());
            stmt.setString(2, vehicle.getModel());
            stmt.setString(3, vehicle.getColor());
            stmt.setString(4, vehicle.getType());
            
            stmt.executeUpdate();
            System.out.println("✅ Veículo cadastrado com sucesso!");
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new IllegalArgumentException("Placa já cadastrada no sistema.");
            }
            throw new RuntimeException("Erro ao cadastrar veículo: " + e.getMessage(), e);
        }
    }
    
    private Vehicle findVehicle(String plate) {
        String sql = "SELECT * FROM vehicle WHERE plate = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, plate);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String model = rs.getString("model");
                String color = rs.getString("color");
                String type = rs.getString("type");
                
                if (type.equalsIgnoreCase("Carro")) {
                    return new Car(plate, model, color);
                } else if (type.equalsIgnoreCase("Moto")) {
                    return new Motorcycle(plate, model, color);
                } else if (type.equalsIgnoreCase("Caminhonete")) {
                    return new PickupTruck(plate, model, color);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar veículo: " + e.getMessage(), e);
        }
    }
    
    public void registerEntry(String plate, int spotNumber, LocalDateTime entryTime) {
        Vehicle vehicle = findVehicle(plate);
        if (vehicle == null) {
            throw new IllegalArgumentException("Veículo não cadastrado. Cadastre o veículo primeiro.");
        }
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            String checkParked = "SELECT 1 FROM parking_record WHERE vehicle_plate = ? AND exit_time IS NULL";
            try (PreparedStatement stmt = conn.prepareStatement(checkParked)) {
                stmt.setString(1, plate);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    throw new IllegalArgumentException("Este veículo já está estacionado no momento.");
                }
            }
            
            String checkSpot = "SELECT occupied FROM parking_spot WHERE number = ?";
            try (PreparedStatement stmt = conn.prepareStatement(checkSpot)) {
                stmt.setInt(1, spotNumber);
                ResultSet rs = stmt.executeQuery();
                if (!rs.next()) {
                    throw new IllegalArgumentException("A vaga informada não existe.");
                }
                if (rs.getBoolean("occupied")) {
                    throw new IllegalArgumentException("Esta vaga já está ocupada por outro veículo.");
                }
            }
            
            conn.setAutoCommit(false);
            try {
                String updateSpot = "UPDATE parking_spot SET occupied = TRUE WHERE number = ?";
                try (PreparedStatement stmt = conn.prepareStatement(updateSpot)) {
                    stmt.setInt(1, spotNumber);
                    stmt.executeUpdate();
                }
                
                String insertRecord = "INSERT INTO parking_record (vehicle_plate, spot_number, entry_time) VALUES (?, ?, ?)";
                try (PreparedStatement stmt = conn.prepareStatement(insertRecord)) {
                    stmt.setString(1, plate);
                    stmt.setInt(2, spotNumber);
                    stmt.setTimestamp(3, Timestamp.valueOf(entryTime));
                    stmt.executeUpdate();
                }
                
                conn.commit();
                System.out.println("✅ Entrada registrada com sucesso na vaga " + spotNumber + ".");
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao registrar entrada: " + e.getMessage(), e);
        }
    }
    
    public void registerExit(String plate, LocalDateTime exitTime) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sqlRecord = "SELECT id, spot_number, entry_time FROM parking_record WHERE vehicle_plate = ? AND exit_time IS NULL";
            int recordId = 0;
            int spotNumber = 0;
            LocalDateTime entryTime = null;
            
            try (PreparedStatement stmt = conn.prepareStatement(sqlRecord)) {
                stmt.setString(1, plate);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    recordId = rs.getInt("id");
                    spotNumber = rs.getInt("spot_number");
                    entryTime = rs.getTimestamp("entry_time").toLocalDateTime();
                } else {
                    throw new IllegalArgumentException("Veículo não está estacionado ou não possui registro de entrada em aberto.");
                }
            }
            
            if (exitTime.isBefore(entryTime)) {
                throw new IllegalArgumentException("A data de saída não pode ser anterior à data de entrada.");
            }
            
            long minutesParked = Duration.between(entryTime, exitTime).toMinutes();
            long hours = (long) Math.ceil(minutesParked / 60.0);
            if (hours <= 0) hours = 1; 
            
            double baseValue = 5.00;
            if (hours > 1) {
                baseValue += (hours - 1) * 3.00;
            }
            
            Vehicle vehicle = findVehicle(plate);
            double finalValue = vehicle.calculateValue(baseValue);
            
            conn.setAutoCommit(false);
            try {
                String updateRecord = "UPDATE parking_record SET exit_time = ?, amount_paid = ? WHERE id = ?";
                try (PreparedStatement stmt = conn.prepareStatement(updateRecord)) {
                    stmt.setTimestamp(1, Timestamp.valueOf(exitTime));
                    stmt.setDouble(2, finalValue);
                    stmt.setInt(3, recordId);
                    stmt.executeUpdate();
                }
                
                String updateSpot = "UPDATE parking_spot SET occupied = FALSE WHERE number = ?";
                try (PreparedStatement stmt = conn.prepareStatement(updateSpot)) {
                    stmt.setInt(1, spotNumber);
                    stmt.executeUpdate();
                }
                
                conn.commit();
                
                System.out.println("\n----------------------------------------");
                System.out.println("          COMPROVANTE DE SAÍDA          ");
                System.out.println("----------------------------------------");
                System.out.println("Placa: " + plate);
                System.out.println("Tempo estacionado: " + hours + " hora(s)");
                System.out.printf("Valor base: R$ %.2f\n", baseValue);
                System.out.println("Tipo do veículo: " + vehicle.getType());
                System.out.println("----------------------------------------");
                System.out.printf("VALOR FINAL DEVIDO: R$ %.2f\n", finalValue);
                System.out.println("----------------------------------------\n");
                
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao registrar saída: " + e.getMessage(), e);
        }
    }
    
    public void listParkedVehicles() {
        System.out.println("\n╔════════════════════════════════════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                                    VEÍCULOS ESTACIONADOS ATUALMENTE                                ║");
        System.out.println("╠══════╦════════════╦════════════════════╦═════════════╦═════════════════════════════════════════════╣");
        System.out.println("║ VAGA ║ PLACA      ║ MODELO             ║ TIPO        ║ ENTRADA                                     ║");
        System.out.println("╠══════╬════════════╬════════════════════╬═════════════╬═════════════════════════════════════════════╣");
                     
        String sql = "SELECT m.spot_number, v.plate, v.model, v.type, m.entry_time " +
                     "FROM parking_record m " +
                     "JOIN vehicle v ON m.vehicle_plate = v.plate " +
                     "WHERE m.exit_time IS NULL " +
                     "ORDER BY m.spot_number";
                     
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            boolean found = false;
            while (rs.next()) {
                System.out.printf("║ %-4d ║ %-10s ║ %-18s ║ %-11s ║ %-43s ║\n",
                    rs.getInt("spot_number"),
                    rs.getString("plate"),
                    rs.getString("model"),
                    rs.getString("type"),
                    rs.getTimestamp("entry_time").toLocalDateTime().toString()
                );
                found = true;
            }
            if (!found) {
                System.out.println("║ NENHUM VEÍCULO ESTACIONADO NO MOMENTO                                                              ║");
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar veículos: " + e.getMessage());
        }
        System.out.println("╚══════╩════════════╩════════════════════╩═════════════╩═════════════════════════════════════════════╝");
    }
    
    public void showHistory() {
        System.out.println("\n╔═══════════════════════════════════════════════════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                                         HISTÓRICO GERAL DE MOVIMENTAÇÕES                                          ║");
        System.out.println("╠════╦════════════╦══════╦═════════════════════╦═════════════════════╦══════════════════════════════════════════════╣");
        System.out.println("║ ID ║ PLACA      ║ VAGA ║ ENTRADA             ║ SAÍDA               ║ VALOR PAGO                                   ║");
        System.out.println("╠════╬════════════╬══════╬═════════════════════╬═════════════════════╬══════════════════════════════════════════════╣");
                     
        String sql = "SELECT id, vehicle_plate, spot_number, entry_time, exit_time, amount_paid " +
                     "FROM parking_record ORDER BY entry_time DESC";
                     
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            boolean hasRecords = false;
            while (rs.next()) {
                hasRecords = true;
                Timestamp exitTs = rs.getTimestamp("exit_time");
                String exitTimeStr = (exitTs != null) ? exitTs.toLocalDateTime().toString() : "Ainda Estacionado";
                double amountPaid = rs.getDouble("amount_paid");
                String amountStr = (exitTs != null) ? String.format("R$ %.2f", amountPaid) : "Pendente";
                
                System.out.printf("║ %-2d ║ %-10s ║ %02d   ║ %-19s ║ %-19s ║ %-44s ║\n",
                    rs.getInt("id"),
                    rs.getString("vehicle_plate"),
                    rs.getInt("spot_number"),
                    rs.getTimestamp("entry_time").toLocalDateTime().toString(),
                    exitTimeStr,
                    amountStr
                );
            }
            if (!hasRecords) {
                System.out.println("║ NENHUMA MOVIMENTAÇÃO FOI REGISTRADA AINDA                                                                         ║");
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar histórico: " + e.getMessage());
        }
        System.out.println("╚════╩════════════╩══════╩═════════════════════╩═════════════════════╩══════════════════════════════════════════════╝");
    }
}
