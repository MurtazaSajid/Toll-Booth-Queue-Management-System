import java.util.LinkedList;

public class TransactionHistory {
    private LinkedList<TransactionRecord> records;

    public TransactionHistory() {
        records = new LinkedList<>();
    }

    public void addRecord(TransactionRecord record) {
        records.add(record);
    }

    public LinkedList<TransactionRecord> getAllRecords() {
        return records;
    }

    public LinkedList<TransactionRecord> getRecordsByLane(int laneNumber) {
        LinkedList<TransactionRecord> filtered = new LinkedList<>();
        for (TransactionRecord record : records) {
            if (record.getLaneNumber() == laneNumber) {
                filtered.add(record);
            }
        }
        return filtered;
    }

    public LinkedList<TransactionRecord> getRecordsByPaymentMethod(String method) {
        LinkedList<TransactionRecord> filtered = new LinkedList<>();
        for (TransactionRecord record : records) {
            if (record.getPaymentMethod().equals(method)) {
                filtered.add(record);
            }
        }
        return filtered;
    }

    public double getTotalRevenue() {
        double total = 0;
        for (TransactionRecord record : records) {
            total += record.getTollFee();
        }
        return total;
    }

    public int getTotalTransactions() {
        return records.size();
    }
}