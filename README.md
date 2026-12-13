# Mudra: Currency Converter (Java)

A complete Java project: its own REST API plus a landing page, all served by Java.
It gets live exchange rates from the public open.er-api.com service. If the internet or
that service is down, it uses backup rates and tells the user.

Needs Java 15 or later. No external libraries, no other files.

## Files

| File | Job |
|---|---|
| CurrencyConverter.java | Starts the server, handles the API routes |
| RateService.java | Live and backup rates (HashMap), conversion |
| Page.java | The landing page (HTML, CSS, JavaScript kept inside Java) |
| ApiException.java | Error with a status code (400, 404) |

## Run

    javac *.java
    java CurrencyConverter

Open http://localhost:8080

## API (all GET)

| Route | Example | Action |
|---|---|---|
| /convert | /convert?amount=1000&from=INR&to=USD | Convert an amount |
| /rates | /rates?base=INR | All rates for a base currency |
| /compare | /compare?amount=1000&from=INR | One amount in every currency, largest first |
| /currencies | /currencies | Supported currencies |

Errors come back as JSON: 400 for bad or missing input, 404 for unknown currency or route.

## Java used
HttpServer (own API), HttpClient (calls the live rate API), HashMap (rates, O(1) lookup),
TreeMap (sorted currency list), List.sort with a comparator, regex (reads the rates),
custom exception, try-catch, text block (page inside Java), synchronized (safe refresh).
