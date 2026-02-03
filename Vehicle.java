import java.time.LocalDateTime;

public class Vehicle {
    private String licensePlate;
    private String type;
    private String paymentMethod;
    private double tollFee;
    private LocalDateTime arrivalTime;
    private boolean isProcessed;

    public Vehicle(String licensePlate, String type, String paymentMethod) {
        this.licensePlate = licensePlate;
        this.type = type;
        this.paymentMethod = paymentMethod;
        this.arrivalTime = LocalDateTime.now();
        this.tollFee = calculateTollFee(type);
        this.isProcessed = false;
    }

    private double calculateTollFee(String type) {
        switch(type.toLowerCase()) {
            case "car": return 50.0;
            case "truck": return 150.0;
            case "bus": return 100.0;
            case "motorcycle": return 30.0;
            default: return 50.0;
        }
    }

    public String getLicensePlate() { return licensePlate; }
    public String getType() { return type; }
    public String getPaymentMethod() { return paymentMethod; }
    public double getTollFee() { return tollFee; }
    public LocalDateTime getArrivalTime() { return arrivalTime; }
    public boolean isProcessed() { return isProcessed; }
    public void setProcessed(boolean processed) { this.isProcessed = processed; }

    @Override
    public String toString() {
        return String.format(
                licensePlate, type, paymentMethod, tollFee);
    }
}