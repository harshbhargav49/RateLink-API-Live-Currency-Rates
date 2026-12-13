import java.util.Map;

/**
 * Shows how to use RateService inside your own Java project.
 * Copy RateService.java next to your code, then:
 *
 *     javac RateService.java Example.java
 *     java Example
 */
public class Example {
    public static void main(String[] args) {
        // 1. Convert an amount (currency codes are not case sensitive)
        double usd = RateService.convert(1000, "INR", "USD");
        System.out.println("1000 INR = " + RateService.round(usd, 2) + " USD");

        // 2. Where did the rate come from? "live" or "backup"
        System.out.println("Source: " + RateService.getSource());

        // 3. All rates (1 USD = value)
        Map<String, Double> rates = RateService.getRates();
        System.out.println(rates.size() + " currencies, 1 USD = " + rates.get("INR") + " INR");

        // 4. Unknown codes throw an exception you can catch
        try {
            RateService.convert(5, "INR", "XXX");
        } catch (RateService.UnknownCurrencyException e) {
            System.out.println("Caught: " + e.getMessage());
        }
    }
}
