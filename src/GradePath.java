import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.NavigableMap;
import java.util.TreeMap;

/** Calculates current grades, projected grades, and scores needed for a target grade. */
public class GradePath {
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    // A null score means the component hasn't been graded yet.
    record Component(String name, BigDecimal weight, BigDecimal score) {}

    public static void main(String[] args) {
        // Decimal arithmetic lets syllabus weights like 33.3 + 33.3 + 33.4 add up exactly.
        BigDecimal remaining = HUNDRED;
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

                components.add(new Component(name, weight, null));
                remaining = remaining.subtract(weight);
            }

            for (int i = 0; i < components.size(); i++) {
                Component component = components.get(i);
                System.out.println("Score for " + component.name()
                        + " (0-100, or press Enter for ungraded):");

                while (true) {
                    if (!input.hasNextLine()) {
                        System.out.println("Score entry incomplete.");
                        return;
                    }

                    String entry = input.nextLine().trim();
                    if (entry.isEmpty()) {
                        break;
                    }

                    BigDecimal score = parsePercentage(entry);
                    if (score != null && score.compareTo(HUNDRED) <= 0) {
                        components.set(i, new Component(component.name(), component.weight(), score));
                        break;
                    }

                    System.out.println("Enter a score from 0 to 100, or press Enter for ungraded.");
                }
            }

            printBreakdown(components);
            runMenu(input, components);
        }
    }

    private static void printBreakdown(ArrayList<Component> components) {
        System.out.println("Course breakdown:");
        for (Component component : components) {
            String scoreText = component.score() == null
                    ? "ungraded"
                    : component.score().toPlainString() + "%";
            System.out.println(component.name() + ": weight " + component.weight().toPlainString()
                    + "%, score " + scoreText);
        }
        System.out.println("Total weight: 100%");
    }

    private static void runMenu(Scanner input, ArrayList<Component> components) {
        NavigableMap<BigDecimal, String> cutoffs = new TreeMap<>();
        printCurrentGrade(components, cutoffs);
        while (true) {
            System.out.println("1. Current grade   2. Project final grade   3. Target grade   4. Exit   5. Set letter cutoffs");
            if (!input.hasNextLine()) {
                return;
            }
            switch (input.nextLine().trim()) {
                case "1" -> printCurrentGrade(components, cutoffs);
                case "2" -> projectGrade(input, components, cutoffs);
                case "3" -> targetGrade(input, components);
                case "4" -> { return; }
                case "5" -> setCutoffs(input, cutoffs);
                default -> System.out.println("Choose one of the listed options.");
            }
        }
    }

    private static void projectGrade(Scanner input, ArrayList<Component> components,
                                     NavigableMap<BigDecimal, String> cutoffs) {
        BigDecimal weightedSum = BigDecimal.ZERO;
        for (Component component : components) {
            // Keep guesses local so another scenario starts with the original grades.
            BigDecimal score = component.score();
            if (score == null) {
                score = readScore(input, "Hypothetical score for " + component.name() + " (0-100):");
                if (score == null) {
                    return;
                }
            }
            weightedSum = weightedSum.add(score.multiply(component.weight()));
        }
        printGrade("Projected final grade", weightedSum, HUNDRED, cutoffs);
    }

    private static void targetGrade(Scanner input, ArrayList<Component> components) {
        BigDecimal target = readScore(input, "Desired final grade (0-100):");
        if (target == null) {
            return;
        }

        BigDecimal needed = target.multiply(HUNDRED);
        BigDecimal remainingWeight = BigDecimal.ZERO;
        for (Component component : components) {
            if (component.score() == null) {
                remainingWeight = remainingWeight.add(component.weight());
            } else {
                needed = needed.subtract(component.score().multiply(component.weight()));
            }
        }

        if (needed.signum() <= 0) {
            System.out.println("Target already secured.");
        } else if (needed.compareTo(remainingWeight.multiply(HUNDRED)) > 0) {
            System.out.println("Target is unreachable.");
        } else {
            // Round upward so the displayed minimum is enough to reach the target.
            BigDecimal average = needed.divide(remainingWeight, 2, RoundingMode.CEILING);
            System.out.println("Required average on remaining work: " + average.toPlainString() + "%");
        }
    }

    private static BigDecimal readScore(Scanner input, String prompt) {
        System.out.println(prompt);
        while (input.hasNextLine()) {
            BigDecimal score = parsePercentage(input.nextLine().trim());
            if (score != null && score.compareTo(HUNDRED) <= 0) {
                return score;
            }
            System.out.println("Enter a percentage from 0 to 100.");
        }
        return null;
    }

    private static void printCurrentGrade(ArrayList<Component> components,
                                          NavigableMap<BigDecimal, String> cutoffs) {
        BigDecimal weightedSum = BigDecimal.ZERO;
        BigDecimal gradedWeight = BigDecimal.ZERO;

        // Ungraded work is excluded from both sums. An earned zero still counts.
        for (Component component : components) {
            if (component.score() != null) {
                weightedSum = weightedSum.add(component.score().multiply(component.weight()));
                gradedWeight = gradedWeight.add(component.weight());
            }
        }

        if (gradedWeight.signum() == 0) {
            System.out.println("Current grade: no scores entered yet.");
            return;
        }

        printGrade("Current grade", weightedSum, gradedWeight, cutoffs);
    }

    private static void setCutoffs(Scanner input, NavigableMap<BigDecimal, String> cutoffs) {
        System.out.println("Enter each letter and its minimum percentage. Blank letter finishes.");
        NavigableMap<BigDecimal, String> entries = new TreeMap<>();
        while (true) {
            System.out.println("Letter (for example A, B+, or C):");
            if (!input.hasNextLine()) {
                return;
            }
            String letter = input.nextLine().trim().toUpperCase(java.util.Locale.ROOT);
            if (letter.isEmpty()) {
                cutoffs.clear();
                cutoffs.putAll(entries);
                System.out.println("Letter cutoffs updated.");
                return;
            }
            if (!letter.matches("[A-F][+-]?") || entries.containsValue(letter)) {
                System.out.println("Enter a letter from A to F with an optional + or -, once per letter.");
                continue;
            }
            BigDecimal minimum = readScore(input, "Minimum percentage for " + letter + ":");
            if (minimum == null) {
                return;
            }
            if (entries.containsKey(minimum)) {
                System.out.println("That minimum is already in use. Re-enter the letter and minimum.");
            } else {
                entries.put(minimum, letter);
            }
        }
    }

    private static void printGrade(String label, BigDecimal sum, BigDecimal weight,
                                   NavigableMap<BigDecimal, String> cutoffs) {
        String result = sum.divide(weight, 2, RoundingMode.HALF_UP).toPlainString() + "%";
        if (!cutoffs.isEmpty()) {
            String letter = "below lowest cutoff";
            // Compare before rounding: a displayed 90.00 can still be just below the A cutoff.
            for (var entry : cutoffs.descendingMap().entrySet()) {
                if (sum.compareTo(entry.getKey().multiply(weight)) >= 0) {
                    letter = entry.getValue();
                    break;
                }
            }
            result += " (" + letter + ")";
        }
        System.out.println(label + ": " + result);
    }

    private static BigDecimal readWeight(Scanner input, BigDecimal remaining) {
        while (true) {
            System.out.println("Weight in percent:");
            if (!input.hasNextLine()) {
                return null;
            }

            BigDecimal weight = parsePercentage(input.nextLine().trim());
            if (weight != null && weight.signum() > 0 && weight.compareTo(remaining) <= 0) {
                return weight;
            }

            System.out.println("Enter a weight above 0 and at most " + remaining.toPlainString() + ".");
        }
    }

    private static BigDecimal parsePercentage(String entry) {
        if (!entry.matches("[0-9]*[.]?[0-9]+")) {
            return null;
        }
        return new BigDecimal(entry);
    }
}
