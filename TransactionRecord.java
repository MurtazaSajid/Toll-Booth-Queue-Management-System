import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TransactionRecord {
    private String licensePlate;
    private String vehicleType;
    private String paymentMethod;
    private double tollFee;
    private int laneNumber;
    private String laneType;
    private LocalDateTime processedTime;
    private double waitTime;

    public TransactionRecord(Vehicle vehicle, int laneNumber, String laneType, double waitTime) {
        this.licensePlate = vehicle.getLicensePlate();
        this.vehicleType = vehicle.getType();
        this.paymentMethod = vehicle.getPaymentMethod();
        this.tollFee = vehicle.getTollFee();
        this.laneNumber = laneNumber;
        this.laneType = laneType;
        this.processedTime = LocalDateTime.now();
        this.waitTime = waitTime;
    }

    public String getLicensePlate() { return licensePlate; }
    public String getVehicleType() { return vehicleType; }
    public String getPaymentMethod() { return paymentMethod; }
    public double getTollFee() { return tollFee; }
    public int getLaneNumber() { return laneNumber; }
    public String getLaneType() { return laneType; }
    public LocalDateTime getProcessedTime() { return processedTime; }
    public double getWaitTime() { return waitTime; }

    public String getFormattedTime() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return processedTime.format(formatter);
    }
}