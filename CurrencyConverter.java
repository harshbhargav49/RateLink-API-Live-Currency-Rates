import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * RateLink API: Live Currency Rates with its own REST API and landing page, all in Java.
 *
 * Run:  javac *.java
 *       java CurrencyConverter
 * Then open http://localhost:8080   (needs Java 15 or later, no external libraries)
 * Other port:  java CurrencyConverter 9000
 */
public class CurrencyConverter {

    static void handle(HttpExchange ex) throws IOException {
        if (ex.getRequestMethod().equals("OPTIONS")) {      // browser pre-check for other websites
            addCors(ex);
            ex.sendResponseHeaders(204, -1);
            ex.close();
            return;
        }
        if (ex.getRequestURI().getPath().equals("/") && ex.getRequestMethod().equals("GET")) {
            send(ex, 200, "text/html; charset=utf-8", Page.HTML);
            return;
        }
        int status = 200;
        String body;
        try {
            RateService.refreshIfOld();
            String method = ex.getRequestMethod();
            String path = ex.getRequestURI().getPath();
            Map<String, String> p = params(ex.getRequestURI().getRawQuery());

            if (path.equals("/currencies") && method.equals("GET")) {
                StringJoiner json = new StringJoiner(",", "[", "]");
                for (String code : RateService.names.keySet())
                    if (RateService.rates.containsKey(code))
                        json.add("{\"code\":\"" + code + "\",\"name\":" + quote(RateService.names.get(code)) + "}");
                body = json.toString();

            } else if (path.equals("/rates") && method.equals("GET")) {
                String base = p.getOrDefault("base", "USD").toUpperCase();
                double baseRate = RateService.rate(base);
                StringJoiner json = new StringJoiner(",", "{", "}");
                for (String code : new TreeSet<>(RateService.rates.keySet()))
                    json.add("\"" + code + "\":" + RateService.round(RateService.rates.get(code) / baseRate, 6));
                body = "{\"base\":\"" + base + "\",\"source\":\"" + RateService.source + "\",\"updated\":\""
                        + RateService.updatedAt + "\",\"rates\":" + json + "}";

            } else if (path.equals("/convert") && method.equals("GET")) {
                String from = code(p, "from"), to = code(p, "to");
                double amount = amount(p);
                double result = RateService.convert(amount, from, to);
                body = "{\"from\":\"" + from + "\",\"to\":\"" + to + "\",\"amount\":" + amount
                        + ",\"result\":" + RateService.round(result, 2)
                        + ",\"rate\":" + RateService.round(RateService.convert(1, from, to), 6)
                        + ",\"source\":\"" + RateService.source + "\",\"updated\":\"" + RateService.updatedAt + "\"}";

            } else if (path.equals("/compare") && method.equals("GET")) {
                // one amount in every currency, largest value first
                String from = code(p, "from");
                double amount = amount(p);
                List<Map.Entry<String, Double>> list = new ArrayList<>();
                for (String c : RateService.names.keySet())
                    if (RateService.rates.containsKey(c) && !c.equals(from))
                        list.add(Map.entry(c, RateService.convert(amount, from, c)));
                list.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
                StringJoiner json = new StringJoiner(",", "[", "]");
                for (Map.Entry<String, Double> e : list)
                    json.add("{\"code\":\"" + e.getKey() + "\",\"value\":" + RateService.round(e.getValue(), 2) + "}");
                body = "{\"from\":\"" + from + "\",\"amount\":" + amount + ",\"source\":\""
                        + RateService.source + "\",\"results\":" + json + "}";

            } else {
                throw new ApiException(404, "Unknown route");
            }
        } catch (ApiException e) {
            status = e.status;
            body = "{\"error\":" + quote(e.getMessage()) + "}";
        } catch (RateService.UnknownCurrencyException e) {
            status = 404;
            body = "{\"error\":" + quote(e.getMessage()) + "}";
        } catch (IllegalArgumentException e) {
            status = 400;
            body = "{\"error\":\"Badly formed request\"}";
        }
        send(ex, status, "application/json; charset=utf-8", body);
    }

    // ---------- Helpers ----------

    /** CORS: lets JavaScript on any other website call this API. */
    static void addCors(HttpExchange ex) {
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, OPTIONS");
        ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
    }

    static void send(HttpExchange ex, int status, String type, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        addCors(ex);
        ex.getResponseHeaders().set("Content-Type", type);
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(bytes);
        }
    }

    static Map<String, String> params(String query) {
        Map<String, String> map = new HashMap<>();
        if (query == null || query.isEmpty()) return map;
        for (String pair : query.split("&")) {
            String[] kv = pair.split("=", 2);
            map.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                    kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "");
        }
        return map;
    }

    static String code(Map<String, String> p, String key) {
        String v = p.get(key);
        if (v == null || v.isBlank()) throw new ApiException(400, "Missing parameter: " + key);
        return v.trim().toUpperCase();
    }

    static double amount(Map<String, String> p) {
        String v = p.get("amount");
        if (v == null || v.isBlank()) throw new ApiException(400, "Missing parameter: amount");
        double a;
        try {
            a = Double.parseDouble(v.trim());
        } catch (NumberFormatException e) {
            throw new ApiException(400, "Amount must be a number");
        }
        if (a < 0 || Double.isNaN(a) || Double.isInfinite(a) || a > 1e12)
            throw new ApiException(400, "Amount must be between 0 and 1000000000000");
        return a;
    }

    static String quote(String s) {
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;   // java CurrencyConverter 9000
        RateService.refreshIfOld();
        System.out.println("Rates source: " + RateService.source);
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/", CurrencyConverter::handle);
        server.start();
        System.out.println("Server running at http://localhost:" + port);
    }
}
