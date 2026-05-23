import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

import parkinglot.ParkingLot;
import service.db.DatabaseSetup;
import vehicles.Vehicle;
import vehicles.cars.Car;
import vehicles.motorcycle.Motorcycle;
import vehicles.pickup.PickupTruck;

import java.util.NoSuchElementException;

public class Main {
    
    // Método simples para limpar a tela ou dar espaço, simulando fluidez
    private static void clearScreen() {
        System.out.print("\033[H\033[2J");  
        System.out.flush();
        // Fallback se não suportar ANSI (como IDE console)
        for (int i = 0; i < 3; i++) System.out.println();
    }
    
    public static void main(String[] args) {
        System.out.println("⏳ Inicializando banco de dados...");
        DatabaseSetup.initializeDatabase();
        System.out.println("✅ Banco de dados inicializado com sucesso.\n");
        
        Scanner scanner = new Scanner(System.in);
        ParkingLot parkingLot = new ParkingLot(); 
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        
        int option = 0;
        
        while (option != 6) {
            System.out.println("\n╔══════════════════════════════════════╗");
            System.out.println("║       SISTEMA DE ESTACIONAMENTO      ║");
            System.out.println("╠══════════════════════════════════════╣");
            System.out.println("║  1. Cadastrar Veículo                ║");
            System.out.println("║  2. Registrar Entrada                ║");
            System.out.println("║  3. Registrar Saída e Pagamento      ║");
            System.out.println("║  4. Listar Veículos Estacionados     ║");
            System.out.println("║  5. Histórico de Movimentações       ║");
            System.out.println("║  6. Sair do Sistema                  ║");
            System.out.println("╚══════════════════════════════════════╝");
            System.out.print("👉 Escolha uma opção: ");
            
            try {
                if (!scanner.hasNextLine()) {
                    // Evita o spam de exceções se a IDE perder a conexão com o scanner abruptamente
                    break;
                }
                
                String input = scanner.nextLine();
                if (input.trim().isEmpty()) continue;
                option = Integer.parseInt(input);
                clearScreen();
                
                switch (option) {
                    case 1:
                        System.out.println("\n[ CADASTRO DE VEÍCULO ]");
                        System.out.print("Placa: ");
                        String plate = scanner.nextLine();
                        System.out.print("Modelo: ");
                        String model = scanner.nextLine();
                        System.out.print("Cor: ");
                        String color = scanner.nextLine();
                        System.out.println("\nTipos permitidos:\n  [1] Carro\n  [2] Moto\n  [3] Caminhonete");
                        System.out.print("Tipo do Veículo: ");
                        int type = Integer.parseInt(scanner.nextLine());
                        
                        Vehicle v;
                        if (type == 1) {
                            v = new Car(plate, model, color);
                        } else if (type == 2) {
                            v = new Motorcycle(plate, model, color);
                        } else if (type == 3) {
                            v = new PickupTruck(plate, model, color);
                        } else {
                            System.out.println("❌ Tipo de veículo inválido. Operação cancelada.");
                            break;
                        }
                        
                        parkingLot.registerVehicle(v);
                        break;
                        
                    case 2:
                        System.out.println("\n[ REGISTRAR ENTRADA ]");
                        System.out.print("Placa do veículo cadastrado: ");
                        String entryPlate = scanner.nextLine();
                        System.out.print("Número da Vaga Desejada (1 a 10): ");
                        int spot = Integer.parseInt(scanner.nextLine());
                        System.out.print("Horário de Entrada (formato HH:mm, ex: 13:00) [Enter para horário ATUAL]: ");
                        String strEntryTime = scanner.nextLine();
                        
                        LocalDateTime entryTime;
                        if (strEntryTime.trim().isEmpty()) {
                            entryTime = LocalDateTime.now();
                        } else {
                            java.time.LocalTime parsedTime = java.time.LocalTime.parse(strEntryTime, formatter);
                            entryTime = LocalDateTime.of(java.time.LocalDate.now(), parsedTime);
                        }
                        
                        parkingLot.registerEntry(entryPlate, spot, entryTime);
                        break;
                        
                    case 3:
                        System.out.println("\n[ REGISTRAR SAÍDA ]");
                        System.out.print("Placa do veículo estacionado: ");
                        String exitPlate = scanner.nextLine();
                        System.out.print("Horário de Saída (formato HH:mm, ex: 14:44) [Enter para horário ATUAL]: ");
                        String strExitTime = scanner.nextLine();
                        
                        LocalDateTime exitTime;
                        if (strExitTime.trim().isEmpty()) {
                            exitTime = LocalDateTime.now();
                        } else {
                            java.time.LocalTime parsedTime = java.time.LocalTime.parse(strExitTime, formatter);
                            exitTime = LocalDateTime.of(java.time.LocalDate.now(), parsedTime);
                        }
                        
                        parkingLot.registerExit(exitPlate, exitTime);
                        break;
                        
                    case 4:
                        parkingLot.listParkedVehicles();
                        break;
                        
                    case 5:
                        parkingLot.showHistory();
                        break;
                        
                    case 6:
                        System.out.println("\n👋 Saindo do sistema. Até logo!");
                        break;
                        
                    default:
                        System.out.println("❌ Opção inválida! Escolha um número de 1 a 6.");
                }
                
                if (option != 6) {
                    System.out.print("\nPressione [ENTER] para continuar...");
                    if (scanner.hasNextLine()) scanner.nextLine();
                }
                
            } catch (NumberFormatException e) {
                System.out.println("\n❌ Erro: Por favor, insira um número válido.");
            } catch (DateTimeParseException e) {
                System.out.println("\n❌ Erro: Formato de hora inválido. Use HH:mm");
            } catch (IllegalArgumentException e) {
                System.out.println("\n❌ Erro de Regra de Negócio: " + e.getMessage());
            } catch (NoSuchElementException e) {
                break; // Console foi interrompido (ex: ctrl+c)
            } catch (Exception e) {
                System.out.println("\n❌ Erro inesperado: " + e.getMessage());
            }
        }
        
        scanner.close();
    }
}
