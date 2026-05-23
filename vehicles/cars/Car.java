

package vehicles.cars;

import vehicles.Vehicle;

public class Car extends Vehicle {
    public Car(String plate, String model, String color) {
        super(plate, model, color);
    }

    @Override
    public double calculateValue(double baseValue) {
        return baseValue; // Carro paga 100%
    }

    @Override
    public String getType() {
        return "Carro"; // Mantido em português para a interface do usuário
    }
}
