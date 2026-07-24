import java.time.*;
import java.util.*;
// Fawry task 
// Name: George Mohsen Fawzy 
enum CarType {
    PRIVATE,
    TRUCK,
    BUS
}

class Observation {
    private String plateNumber;
    private LocalDateTime dateTime;
    private CarType carType;
    private int speed;
    private boolean seatbeltFastened;

    public Observation(String plateNumber, LocalDateTime dateTime, CarType carType, int speed, boolean seatbeltFastened) {
        this.plateNumber = plateNumber;
        this.dateTime = dateTime;
        this.carType = carType;
        this.speed = speed;
        this.seatbeltFastened = seatbeltFastened;
    }

    public String getPlateNumber() {
        return plateNumber;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public CarType getCarType() {
        return carType;
    }

    public int getSpeed() {
        return speed;
    }

    public boolean isSeatbeltFastened() {
        return seatbeltFastened;
    }
}

class Violation {
    private String ruleName;
    private String description;
    private double fee;

    public Violation(String ruleName, String description, double fee) {
        this.ruleName = ruleName;
        this.description = description;
        this.fee = fee;
    }

    public String getRuleName() {
        return ruleName;
    }

    public String getDescription() {
        return description;
    }

    public double getFee() {
        return fee;
    }
}

class Fine {
    private String plateNumber;
    private Violation[] violations;
    private int violationCount;
    private double totalAmount;

    public Fine(String plateNumber, Violation[] violations, int violationCount) {
        this.plateNumber = plateNumber;
        this.violations = violations;
        this.violationCount = violationCount;

        double sum = 0;
        for (int i = 0; i < violationCount; i++) {
            sum = sum + violations[i].getFee();
        }
        this.totalAmount = sum;
    }

    public String getPlateNumber() {
        return plateNumber;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void printFine() {
        System.out.println("Traffic fine for car " + plateNumber);
        System.out.println("Total amount: " + (int) totalAmount + " EGP");
        System.out.println("Violations:");
        for (int i = 0; i < violationCount; i++) {
            Violation v = violations[i];
            System.out.println("  " + v.getDescription() + " : " + (int) v.getFee() + " EGP");
        }
        System.out.println();
    }
}

interface TrafficRule {
    String getRuleName();
    Violation evaluate(Observation observation);
}

class SeatbeltRule implements TrafficRule {
    private static final double FEE = 100.0;

    public String getRuleName() {
        return "Seatbelt Rule";
    }

    public Violation evaluate(Observation observation) {
        if (!observation.isSeatbeltFastened()) {
            return new Violation(getRuleName(), "Seatbelt not fastened", FEE);
        }
        return null;
    }
}

class SpeedLimitRule implements TrafficRule {
    private double fee;

    public SpeedLimitRule(double fee) {
        this.fee = fee;
    }

    public String getRuleName() {
        return "Speed Limit Rule";
    }

    private int getMaxAllowed(CarType type) {
        if (type == CarType.TRUCK) {
            return 60;
        } else if (type == CarType.PRIVATE) {
            return 80;
        } else if (type == CarType.BUS) {
            return 80;
        }
        return 999;
    }

    public Violation evaluate(Observation observation) {
        int maxAllowed = getMaxAllowed(observation.getCarType());
        if (observation.getSpeed() > maxAllowed) {
            String desc = "speed of " + observation.getSpeed() + " exceeded max allowed " + maxAllowed;
            return new Violation(getRuleName(), desc, fee);
        }
        return null;
    }
}

class Radar {
    private TrafficRule[] rules = new TrafficRule[10];
    private int ruleCount = 0;

    private Fine[] issuedFines = new Fine[100];
    private int fineCount = 0;

    private String[] ruleNames = new String[10];
    private int[] ruleCounts = new int[10];
    private int distinctRuleCount = 0;

    public void addRule(TrafficRule rule) {
        rules[ruleCount] = rule;
        ruleCount = ruleCount + 1;
    }

    private void increaseRuleCount(String ruleName) {
        for (int i = 0; i < distinctRuleCount; i++) {
            if (ruleNames[i].equals(ruleName)) {
                ruleCounts[i] = ruleCounts[i] + 1;
                return;
            }
        }
        ruleNames[distinctRuleCount] = ruleName;
        ruleCounts[distinctRuleCount] = 1;
        distinctRuleCount = distinctRuleCount + 1;
    }

    public void processObservation(Observation observation) {
        Violation[] detectedViolations = new Violation[10];
        int detectedCount = 0;

        for (int i = 0; i < ruleCount; i++) {
            TrafficRule rule = rules[i];
            Violation violation = rule.evaluate(observation);
            if (violation != null) {
                detectedViolations[detectedCount] = violation;
                detectedCount = detectedCount + 1;
                increaseRuleCount(rule.getRuleName());
            }
        }

        if (detectedCount > 0) {
            Fine fine = new Fine(observation.getPlateNumber(), detectedViolations, detectedCount);
            issuedFines[fineCount] = fine;
            fineCount = fineCount + 1;
            fine.printFine();
        }
    }

    public void printAllFinesSummary() {
        System.out.println("=== ALL ISSUED FINES ===");
        for (int i = 0; i < fineCount; i++) {
            Fine fine = issuedFines[i];
            System.out.println("Plate: " + fine.getPlateNumber() + " | Total Amount: " + (int) fine.getTotalAmount() + " EGP");
        }
        System.out.println();
    }

    public void printRuleViolationStats() {
        System.out.println("=== VIOLATED RULES STATS ===");
        for (int i = 0; i < distinctRuleCount; i++) {
            System.out.println("Rule: " + ruleNames[i] + " | Violations Count: " + ruleCounts[i]);
        }
        System.out.println();
    }
}

public class App {
    public static void main(String[] args) {
        Radar radar = new Radar();
        radar.addRule(new SeatbeltRule());
        radar.addRule(new SpeedLimitRule(300.0));

        Observation obs1 = new Observation("ABC1234", LocalDateTime.now(), CarType.PRIVATE, 94, false);
        Observation obs2 = new Observation("TRK5678", LocalDateTime.now(), CarType.TRUCK, 75, true);
        Observation obs3 = new Observation("OK1111", LocalDateTime.now(), CarType.PRIVATE, 70, true);

        System.out.println("--- Processing Observations ---");
        radar.processObservation(obs1);
        radar.processObservation(obs2);
        radar.processObservation(obs3);

        radar.printAllFinesSummary();
        radar.printRuleViolationStats();
    }
}