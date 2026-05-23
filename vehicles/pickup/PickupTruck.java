package vehicles.pickup;
import vehicles.Vehicle;

public class PickupTruck extends Vehicle {
    public PickupTruck(String plate, String model, String color) {
        super(plate, model, color);
    }

    @Override
    public double calculateValue(double baseValue) {
        return baseValue * 1.5; // Caminhonete paga 150%
    }

    @Override
    public String getType() {
        return "Caminhonete"; // Mantido em português para a interface do usuário
    }
}
