import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Currency conversion with live exchange rates. Works on its own: copy just this one file
 * into any Java 11+ project, no libraries needed.
 *
 *   double usd = RateService.convert(1000, "INR", "USD");
 *
 * Live rates come from the free open.er-api.com service and are cached for one hour.
 * If it cannot be reached, built-in backup rates are used (check getSource()).
 */
public class RateService {

    /** Thrown when a currency code is not known. */
    public static class UnknownCurrencyException extends RuntimeException {
        private static final long serialVersionUID = 1L;
        public UnknownCurrencyException(String code) { super("Unknown currency: " + code); }
    }

    // Rates are stored against USD: 1 USD = rate units of that currency.
    // HashMap gives O(1) lookup for any currency code.
    // The maps are never changed after they are built. A refresh builds new maps and swaps them in,
    // so another thread never sees a half-filled list.
    static volatile Map<String, Double> rates = new HashMap<>();
    // TreeMap keeps the currency codes sorted
    static volatile Map<String, String> names = new TreeMap<>();
    static final Map<String, Double> backup = new HashMap<>();

    static String source = "backup";
    // EPOCH means "never tried yet", so the very first call always tries the live API
    static Instant updatedAt = Instant.EPOCH;
    static final long REFRESH_SECONDS = 3600;
    static final String RATES_URL = System.getProperty("rates.url", "https://open.er-api.com/v6/latest/USD");

    static {
        String[][] data = {
            {"USD", "US Dollar", "1"}, {"INR", "Indian Rupee", "83.5"}, {"EUR", "Euro", "0.92"},
            {"GBP", "British Pound", "0.79"}, {"JPY", "Japanese Yen", "150"},
            {"AED", "UAE Dirham", "3.67"}, {"AUD", "Australian Dollar", "1.52"},
            {"CAD", "Canadian Dollar", "1.36"}, {"CHF", "Swiss Franc", "0.88"},
            {"CNY", "Chinese Yuan", "7.2"}, {"SGD", "Singapore Dollar", "1.34"},
            {"SAR", "Saudi Riyal", "3.75"}
        };
        Map<String, String> n = new TreeMap<>();
        for (String[] d : data) {
            n.put(d[0], d[1]);
            backup.put(d[0], Double.parseDouble(d[2]));
        }
        names = n;
        rates = new HashMap<>(backup);
    }

    /** Gets fresh live rates if the old ones are more than an hour old. */
    public static synchronized void refreshIfOld() {
        if (source.equals("live") && Instant.now().isBefore(updatedAt.plusSeconds(REFRESH_SECONDS))) return;
        // after a failed try, wait 60 seconds before trying again
        if (source.equals("backup") && Instant.now().isBefore(updatedAt.plusSeconds(60))) return;
        try {
            HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build();
            HttpRequest req = HttpRequest.newBuilder(URI.create(RATES_URL))
                    .timeout(Duration.ofSeconds(5)).GET().build();
            HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() != 200) throw new IOException("Status " + res.statusCode());

            String json = res.body();
            int start = json.indexOf("\"rates\"");
            if (start < 0) throw new IOException("No rates in response");
            Matcher m = Pattern.compile("\"([A-Z]{3})\"\\s*:\\s*([0-9.eE+-]+)").matcher(json.substring(start));
            Map<String, Double> fresh = new HashMap<>();
            while (m.find()) {
                double value = Double.parseDouble(m.group(2));
                if (value > 0) fresh.put(m.group(1), value);   // ignore zero or bad rates
            }
            if (!fresh.containsKey("INR") || !fresh.containsKey("USD")) throw new IOException("Incomplete rates");

            Map<String, String> freshNames = new TreeMap<>(names);
            for (String code : fresh.keySet()) freshNames.putIfAbsent(code, code);
            names = freshNames;
            rates = fresh;
            source = "live";
        } catch (Exception e) {
            if (e instanceof InterruptedException) Thread.currentThread().interrupt();
            // keep the last live rates if we had them, otherwise use the backup table
            if (!source.equals("live")) {
                rates = new HashMap<>(backup);
                source = "backup";
            }
        }
        updatedAt = Instant.now();
    }

    /** Converts through USD: amount / rateFrom * rateTo. Codes are not case sensitive. */
    public static double convert(double amount, String from, String to) {
        refreshIfOld();
        return amount / rate(from) * rate(to);
    }

    /** 1 USD in the given currency. */
    public static double rate(String code) {
        Double r = rates.get(code.trim().toUpperCase());
        if (r == null) throw new UnknownCurrencyException(code);
        return r;
    }

    /** "live" or "backup": where the current rates came from. */
    public static String getSource() { return source; }

    /** Copy of all rates (1 USD = value), sorted by currency code. */
    public static Map<String, Double> getRates() {
        refreshIfOld();
        return java.util.Collections.unmodifiableMap(new TreeMap<>(rates));
    }

    public static double round(double v, int places) {
        double p = Math.pow(10, places);
        return Math.round(v * p) / p;
    }
}
