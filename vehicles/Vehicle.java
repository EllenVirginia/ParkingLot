package vehicles;
public abstract class Vehicle {
    private String plate;
    private String model;
    private String color;
    
    public Vehicle(String plate, String model, String color) {
        this.plate = plate;
        this.model = model;
        this.color = color;
    }
    
    public String getPlate() { return plate; }
    public void setPlate(String plate) { this.plate = plate; }
    
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    
    public abstract double calculateValue(double baseValue);
    
    public abstract String getType();
}
