package vehicles.motorcycle;
import vehicles.Vehicle;

public class Motorcycle extends Vehicle {
    public Motorcycle(String plate, String model, String color) {
        super(plate, model, color);
    }

    @Override
    public double calculateValue(double baseValue) {
        return baseValue * 0.5; // Moto paga 50%
    }

    @Override
    public String getType() {
        return "Moto"; // Mantido em português para a interface do usuário
    }
}
