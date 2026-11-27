import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Scanner;

/** Collects the grading components and weights for one course. */
public class GradePath {
    record Component(String name, BigDecimal weight) {}

    public static void main(String[] args) {
        // Decimal arithmetic lets syllabus weights like 33.3 + 33.3 + 33.4 add up exactly.
        BigDecimal remaining = new BigDecimal("100");
        ArrayList<Component> components = new ArrayList<>();
        System.out.println("GradePath - enter your course breakdown.");

        try (Scanner input = new Scanner(System.in)) {
            while (remaining.signum() > 0) {
                System.out.println("Component name (" + remaining.toPlainString() + "% left):");
                if (!input.hasNextLine()) {
                    System.out.println("Course setup incomplete.");
                    return;
                }
                String name = input.nextLine().trim();
                if (name.isEmpty()) {
                    System.out.println("Enter a component name.");
                    continue;
                }

                BigDecimal weight = readWeight(input, remaining);
                if (weight == null) {
                    System.out.println("Course setup incomplete.");
                    return;
                }
                components.add(new Component(name, weight));
                remaining = remaining.subtract(weight);
            }
        }

        System.out.println("Course breakdown:");
        for (Component component : components) {
            System.out.println(component.name() + ": " + component.weight().toPlainString() + "%");
        }
        System.out.println("Total: 100%");
    }

    private static BigDecimal readWeight(Scanner input, BigDecimal remaining) {
        while (true) {
            System.out.println("Weight in percent:");
            if (!input.hasNextLine()) {
                return null;
            }
            String entry = input.nextLine().trim();
            if (entry.matches("[0-9]*[.]?[0-9]+")) {
                BigDecimal weight = new BigDecimal(entry);
                if (weight.signum() > 0 && weight.compareTo(remaining) <= 0) {
                    return weight;
                }
            }
            System.out.println("Enter a weight above 0 and at most " + remaining.toPlainString() + ".");
        }
    }
}
