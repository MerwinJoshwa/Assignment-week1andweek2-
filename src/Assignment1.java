import java.util.*;

class ParkingManager {
    enum Status { EMPTY, OCCUPIED, DELETED }

    class Spot {
        String licensePlate;
        long entryTime;
        Status status = Status.EMPTY;

        Spot() {}
    }

    private final int CAPACITY = 500;
    private final double HOURLY_RATE = 5.0;
    private Spot[] lot = new Spot[CAPACITY];
    private int occupiedCount = 0;
    private int totalProbes = 0;
    private int totalParkings = 0;

    public ParkingManager() {
        for (int i = 0; i < CAPACITY; i++) lot[i] = new Spot();
    }

    private int hash(String licensePlate) {
        return Math.abs(licensePlate.hashCode()) % CAPACITY;
    }

    public String parkVehicle(String licensePlate) {
        if (occupiedCount >= CAPACITY) return "Lot Full";

        int preferredSpot = hash(licensePlate);
        int currentSpot = preferredSpot;
        int probes = 0;

        while (lot[currentSpot].status == Status.OCCUPIED) {
            currentSpot = (currentSpot + 1) % CAPACITY;
            probes++;
        }

        lot[currentSpot].licensePlate = licensePlate;
        lot[currentSpot].entryTime = System.currentTimeMillis();
        lot[currentSpot].status = Status.OCCUPIED;

        occupiedCount++;
        totalProbes += probes;
        totalParkings++;

        return "Assigned spot #" + currentSpot + " (" + probes + " probes)";
    }

    public String exitVehicle(String licensePlate) {
        int preferredSpot = hash(licensePlate);
        int currentSpot = preferredSpot;
        int startPos = currentSpot;

        while (lot[currentSpot].status != Status.EMPTY) {
            if (lot[currentSpot].status == Status.OCCUPIED && lot[currentSpot].licensePlate.equals(licensePlate)) {
                long durationMs = System.currentTimeMillis() - lot[currentSpot].entryTime;
                double hours = Math.max(1.0, durationMs / 3600000.0);
                double fee = hours * HOURLY_RATE;

                lot[currentSpot].status = Status.DELETED;
                lot[currentSpot].licensePlate = null;
                occupiedCount--;

                return String.format("Spot #%d freed, Fee: $%.2f", currentSpot, fee);
            }
            currentSpot = (currentSpot + 1) % CAPACITY;
            if (currentSpot == startPos) break;
        }
        return "Vehicle not found";
    }

    public void getStatistics() {
        double occupancy = (occupiedCount * 100.0) / CAPACITY;
        double avgProbes = totalParkings == 0 ? 0 : (double) totalProbes / totalParkings;
        System.out.println("\n--- Parking Stats ---");
        System.out.println("Occupancy: " + occupancy + "%");
        System.out.println("Avg Probes: " + String.format("%.2f", avgProbes));
    }
}

public class Assignment1 {
    public static void main(String[] args) {
        ParkingManager pm = new ParkingManager();

        System.out.println(pm.parkVehicle("ABC-1234"));
        System.out.println(pm.parkVehicle("ABC-1235"));
        System.out.println(pm.parkVehicle("XYZ-9999"));

        System.out.println(pm.exitVehicle("ABC-1234"));
        pm.getStatistics();
    }
}
