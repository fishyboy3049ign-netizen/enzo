package moneyhud;

import java.util.Locale;
import java.util.OptionalDouble;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reading and writing amounts such as $1,250 or 3.4M. */
public final class Money {
    private static final Pattern AMOUNT = Pattern.compile("([0-9][0-9,]*(?:\\.[0-9]+)?)\\s*([KMBT](?![A-Z]))?");

    private Money() {}

    /** Returns the amount on a scoreboard line, if it is the money line. */
    public static OptionalDouble read(String line) {
        String clean = line.replaceAll("\u00a7.", "").trim();
        String upper = clean.toUpperCase(Locale.ROOT);
        if (!upper.contains("MONEY") && !upper.startsWith("$")) return OptionalDouble.empty();
        Matcher m = AMOUNT.matcher(upper);
        if (!m.find()) return OptionalDouble.empty();
        double value = Double.parseDouble(m.group(1).replace(",", ""));
        if (m.group(2) != null) {
            value *= Math.pow(1000, "KMBT".indexOf(m.group(2)) + 1);
        }
        return OptionalDouble.of(value);
    }

    private static final Pattern PAYMENT = Pattern.compile(
            "^\\s*\\.?([A-Za-z0-9_]{1,16}) (?:has )?paid you \\$\\s*([0-9][0-9,]*(?:\\.[0-9]+)?)\\s*([KMBT]?)\\s*[.!]?\\s*$",
            Pattern.CASE_INSENSITIVE);

    public record Payment(String from, double amount) {}

    /** Matches only a whole "Name paid you $X" line, so chat that merely quotes it is ignored. */
    public static Payment payment(String line) {
        Matcher m = PAYMENT.matcher(line.replaceAll("\u00a7.", ""));
        if (!m.matches()) return null;
        double value = Double.parseDouble(m.group(2).replace(",", ""));
        String unit = m.group(3).toUpperCase(Locale.ROOT);
        if (!unit.isEmpty()) value *= Math.pow(1000, "KMBT".indexOf(unit) + 1);
        return new Payment(m.group(1), value);
    }

    public static String write(double value) {
        double size = Math.abs(value);
        String sign = value < 0 ? "-$" : "$";
        String[] units = {"", "K", "M", "B", "T"};
        int unit = 0;
        while (size >= 1000 && unit < units.length - 1) {
            size /= 1000;
            unit++;
        }
        String number = String.format(Locale.ROOT, "%.2f", size).replaceAll("\\.?0+$", "");
        return sign + number + units[unit];
    }
}
