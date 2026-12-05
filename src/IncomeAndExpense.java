import java.io.File;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

public class IncomeAndExpense {

    public static void main(String[] args) throws Exception {
        String inputFile = "tests_all.txt";
        String outputFile = "output_1.txt";

        ArrayList<String> lines = readLinesFromFile(inputFile);
        String report = buildFullReport(lines);

        System.out.println(report);
        writeReportToFile(outputFile, report);
    }

    public static ArrayList<String> readLinesFromFile(String fileName) throws Exception {
        ArrayList<String> lines = new ArrayList<>();
        File file = new File(fileName);

        if (!file.exists()) {
            System.out.println("File not found: " + fileName);
            return lines;
        }

        Scanner scanner = new Scanner(file);
        while (scanner.hasNextLine()) {
            lines.add(scanner.nextLine());
        }
        scanner.close();
        return lines;
    }

    public static void writeReportToFile(String fileName, String content) throws Exception {
        PrintWriter writer = new PrintWriter(fileName);
        writer.print(content);
        writer.close();
    }

    public static String detectType(String line) {
        String lower = line.toLowerCase();
        String[] words = lower.split(" +");

        for (int i = 0; i < words.length; i++) {
            String w = words[i];
            if (w.startsWith("+") || w.equals("received") || w.equals("salary")
                    || w.equals("bonus") || w.equals("income")) {
                return "INCOME";
            }
            if (w.startsWith("-") || w.equals("paid") || w.equals("spent")
                    || w.equals("bought") || w.equals("expense")) {
                return "EXPENSE";
            }
        }
        return "UNKNOWN";
    }

    public static double extractAmount(String line) {
        String[] words = line.split(" +");

        for (int i = 0; i < words.length; i++) {
            String w = words[i];
            StringBuilder numStr = new StringBuilder();
            boolean hasDot = false;

            for (int j = 0; j < w.length(); j++) {
                char c = w.charAt(j);
                if (Character.isDigit(c)) {
                    numStr.append(c);
                } else if ((c == '.' || c == ',') && !hasDot && numStr.length() > 0) {
                    numStr.append('.');
                    hasDot = true;
                }
            }

            if (numStr.length() > 0) {
                return Double.parseDouble(numStr.toString());
            }
        }
        return -1.0;
    }

    public static String detectCurrency(String line) {
        String lower = line.toLowerCase();

        if (lower.contains("$") || lower.contains("usd")) {
            return "USD";
        }
        if (lower.contains("€") || lower.contains("eur")) {
            return "EUR";
        }
        if (lower.contains("₽") || lower.contains("rub")) {
            return "RUB";
        }
        if (lower.contains("kgs") || lower.contains("som") || lower.contains("сом")
                || lower.contains("c.") || lower.contains("с.")) {
            return "KGS";
        }
        return "NONE";
    }

    public static double convertToKGS(double amount, String currency) {
        if (currency.equals("USD")) {
            return amount * 87.0;
        } else if (currency.equals("EUR")) {
            return amount * 95.0;
        } else if (currency.equals("RUB")) {
            return amount * 0.95;
        } else {
            return amount;
        }
    }

    public static String extractNote(String line) {
        String[] words = line.split(" +");
        StringBuilder note = new StringBuilder();

        for (int i = 0; i < words.length; i++) {
            String w = words[i];
            String lower = w.toLowerCase();

            if (containsDigit(w)) {
                continue;
            }
            if (lower.equals("received") || lower.equals("salary") || lower.equals("bonus")
                    || lower.equals("income") || lower.equals("paid") || lower.equals("spent")
                    || lower.equals("bought") || lower.equals("expense")
                    || w.equals("+") || w.equals("-")) {
                continue;
            }
            if (lower.equals("usd") || lower.equals("eur") || lower.equals("rub")
                    || lower.equals("kgs") || lower.equals("som") || lower.equals("сом")
                    || lower.equals("c.") || lower.equals("с.")
                    || w.equals("$") || w.equals("€") || w.equals("₽")) {
                continue;
            }

            if (note.length() > 0) {
                note.append(" ");
            }
            note.append(w);
        }

        if (note.length() == 0) {
            return "Uncategorized";
        }
        return note.toString();
    }

    public static boolean containsDigit(String word) {
        for (int i = 0; i < word.length(); i++) {
            if (Character.isDigit(word.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    public static String formatTransactionLine(int number, String type, double amount,
                                               String currency, String note) {
        StringBuilder sb = new StringBuilder();
        sb.append(number).append(". [").append(type).append("] | Amount: ");

        if (amount >= 0 && !currency.equals("NONE")) {
            double inKgs = convertToKGS(amount, currency);
            sb.append(String.format("%.2f %s (%.2f KGS)", amount, currency, inKgs));
        } else if (amount >= 0) {
            sb.append(String.format("%.2f ??? (INVALID)", amount));
        } else {
            sb.append("N/A (INVALID)");
        }

        sb.append(" | Note: ").append(note);

        ArrayList<String> warnings = new ArrayList<>();
        if (type.equals("UNKNOWN")) {
            warnings.add("Missing direction");
        }
        if (amount < 0) {
            warnings.add("Missing amount");
        }
        if (currency.equals("NONE")) {
            warnings.add("Missing currency");
        }

        if (!warnings.isEmpty()) {
            sb.append(" [Warning: ").append(String.join("; ", warnings)).append("]");
        }

        return sb.toString();
    }

    public static String buildFullReport(ArrayList<String> lines) {
        StringBuilder report = new StringBuilder();
        report.append("=== PARSED TRANSACTIONS ===\n");

        double totalIncome = 0.0;
        double totalOutcome = 0.0;
        int flaggedCount = 0;
        int txNumber = 0;

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty() || line.startsWith("===") || line.startsWith("#")) {
                continue;
            }

            txNumber++;
            String type = detectType(line);
            double amount = extractAmount(line);
            String currency = detectCurrency(line);
            String note = extractNote(line);

            String formatted = formatTransactionLine(txNumber, type, amount, currency, note);
            report.append(formatted).append("\n");

            if (type.equals("UNKNOWN") || amount < 0 || currency.equals("NONE")) {
                flaggedCount++;
            } else {
                double inKgs = convertToKGS(amount, currency);
                if (type.equals("INCOME")) {
                    totalIncome += inKgs;
                } else if (type.equals("EXPENSE")) {
                    totalOutcome += inKgs;
                }
            }
        }

        double netBalance = totalIncome - totalOutcome;
        String sign = netBalance >= 0 ? "+" : "-";

        report.append("\n=== FINANCIAL SUMMARY (Base: KGS) ===\n");
        report.append(String.format("Total Income: %.2f KGS\n", totalIncome));
        report.append(String.format("Total Outcome: %.2f KGS\n", totalOutcome));
        report.append(String.format("Net Balance: %s%.2f KGS\n", sign, Math.abs(netBalance)));
        report.append("Skipped/Flagged Entries: ").append(flaggedCount).append("\n");

        return report.toString();
    }
}