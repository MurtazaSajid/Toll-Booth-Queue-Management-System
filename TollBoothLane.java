import java.util.LinkedList;
import java.util.Queue;
import java.time.LocalDateTime;

public class TollBoothLane {
    private int laneNumber;
    private String laneType;
    private Queue<Vehicle> vehicleQueue;
    private int processedCount;
    private double totalRevenue;
    private double totalWaitingTime;

    public TollBoothLane(int laneNumber, String laneType) {
        this.laneNumber = laneNumber;
        this.laneType = laneType;
        this.vehicleQueue = new LinkedList<>();
        this.processedCount = 0;
        this.totalRevenue = 0.0;
        this.totalWaitingTime = 0.0;
    }

    public void addVehicle(Vehicle vehicle) {
        vehicleQueue.offer(vehicle);
    }

    public Vehicle processVehicle() {
        Vehicle vehicle = vehicleQueue.poll();
        if (vehicle != null) {
            vehicle.setProcessed(true);
            processedCount++;
            totalRevenue += vehicle.getTollFee();

            LocalDateTime now = LocalDateTime.now();
            long waitSeconds = java.time.Duration.between(
                    vehicle.getArrivalTime(), now).getSeconds();
            totalWaitingTime += waitSeconds;
        }
        return vehicle;
    }

    public double getWaitTime(Vehicle vehicle) {
        LocalDateTime now = LocalDateTime.now();
        return java.time.Duration.between(vehicle.getArrivalTime(), now).getSeconds();
    }

    public int getLaneNumber() { return laneNumber; }
    public String getLaneType() { return laneType; }
    public int getQueueSize() { return vehicleQueue.size(); }
    public int getProcessedCount() { return processedCount; }
    public double getTotalRevenue() { return totalRevenue; }

    public double getAverageWaitingTime() {
        return processedCount > 0 ? totalWaitingTime / processedCount : 0.0;
    }

    public Queue<Vehicle> getVehicleQueue() { return vehicleQueue; }
}