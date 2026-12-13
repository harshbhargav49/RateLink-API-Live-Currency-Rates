# RateLink API: Live Currency Rates

[![Java](https://img.shields.io/badge/Java-15%2B-orange)](#requirements)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)
[![No dependencies](https://img.shields.io/badge/dependencies-none-brightgreen)](#how-it-works)

A free currency converter written in plain Java. It gives you **live exchange rates for 160+ currencies**
and can be used in three ways:

| Use it as | What you do |
|---|---|
| **A Java library** | Copy one file, `RateService.java`, into your project |
| **A REST API** | Run the server and call it from any language or website |
| **A web page** | Run the server and open it in a browser |

No API key, no Maven or Gradle, no external libraries. Only the JDK.

## Table of contents

- [Features](#features)
- [Requirements](#requirements)
- [Quick start](#quick-start)
- [Use it as a Java library](#use-it-as-a-java-library)
- [Use it as a REST API](#use-it-as-a-rest-api)
- [Web page](#web-page)
- [How it works](#how-it-works)
- [Project structure](#project-structure)
- [Configuration](#configuration)
- [Troubleshooting](#troubleshooting)
- [Limitations](#limitations)
- [Contributing](#contributing)
- [Rate data and license](#rate-data-and-license)

## Features

- Live exchange rates, cached for one hour
- Backup rates for 12 main currencies, used automatically if the internet or rate service is down
- Four REST routes: convert, rates, compare, currencies
- CORS enabled, so JavaScript on any website can call it
- Landing page with flags, currency search, a rate ticker, and copy buttons for the API link and code
- Usable as a single-file Java library
- Responses always say where the rate came from (`"source": "live"` or `"backup"`)
- Clear JSON errors with proper status codes

## Requirements

| What | Version |
|---|---|
| Whole project (server and web page) | Java 15 or later (the page is a text block in `Page.java`) |
| Only `RateService.java` as a library | Java 11 or later |

Check your version with `java -version`.

## Quick start

```bash
git clone https://github.com/harshbhargav49/RateLink-API-Live-Currency-Rates.git
cd RateLink-API-Live-Currency-Rates
javac *.java
java CurrencyConverter
```

You should see:

```
Rates source: live
Server running at http://localhost:8080
```

Open <http://localhost:8080> in your browser, or try the API:

```bash
curl "http://localhost:8080/convert?amount=1000&from=INR&to=USD"
```

Stop the server with `Ctrl + C`.

## Use it as a Java library

Copy `RateService.java` next to your code. It does not depend on any other file.

```java
double usd = RateService.convert(1000, "INR", "USD");   // 11.98
String source = RateService.getSource();                // "live" or "backup"
Map<String, Double> rates = RateService.getRates();     // 1 USD = value, all currencies
```

| Method | Returns |
|---|---|
| `RateService.convert(amount, from, to)` | The converted amount as a `double` |
| `RateService.rate(code)` | How much of that currency equals 1 USD |
| `RateService.getRates()` | Read-only map of all rates, sorted by code |
| `RateService.getSource()` | `"live"` or `"backup"` |
| `RateService.round(value, places)` | Helper to round a number |
| `RateService.refreshIfOld()` | Reloads rates if they are older than one hour (called for you) |

Currency codes are not case sensitive. An unknown code throws
`RateService.UnknownCurrencyException`. Rates are cached for one hour, so it is fine to call
`convert` often. A complete example is in [`Example.java`](Example.java):

```bash
javac RateService.java Example.java
java Example
```

## Use it as a REST API

Start the server (`java CurrencyConverter`), then call it from anywhere.

| Method | Route | Example | Action |
|---|---|---|---|
| GET | `/convert` | `/convert?amount=1000&from=INR&to=USD` | Convert an amount |
| GET | `/rates` | `/rates?base=INR` | All rates for a base currency |
| GET | `/compare` | `/compare?amount=1000&from=INR` | One amount in every currency, largest first |
| GET | `/currencies` | `/currencies` | Supported currencies with names |

Example response of `/convert`:

```json
{
  "from": "INR",
  "to": "USD",
  "amount": 1000.0,
  "result": 11.98,
  "rate": 0.011976,
  "source": "live",
  "updated": "2026-12-13T09:50:40Z"
}
```

The full reference, with every parameter, response field and error, is in **[API.md](API.md)**.

### Call it from your code

**JavaScript**

```js
const res = await fetch("http://localhost:8080/convert?amount=1000&from=INR&to=USD");
const data = await res.json();
console.log(data.result);   // 11.98
```

**Python**

```python
import requests

r = requests.get("http://localhost:8080/convert",
                 params={"amount": 1000, "from": "INR", "to": "USD"})
print(r.json()["result"])
```

**Java 11+**

```java
var client = java.net.http.HttpClient.newHttpClient();
var req = java.net.http.HttpRequest.newBuilder(
        java.net.URI.create("http://localhost:8080/convert?amount=1000&from=INR&to=USD")).build();
System.out.println(client.send(req, java.net.http.HttpResponse.BodyHandlers.ofString()).body());
```

**curl**

```bash
curl "http://localhost:8080/convert?amount=1000&from=INR&to=USD"
```

The web page also has **Copy** buttons that give you these snippets with your own server address.

## Web page

Open <http://localhost:8080> after starting the server. It has:

- A converter with flags, a search box for 160+ currencies, a swap button and quick pairs
- **Copy API link** and **Copy as cURL** buttons for the conversion you chose
- A ticker of live rates in rupees
- "One amount, every currency": an amount shown in all currencies, largest first
- An API section with Try and Copy buttons and code tabs (cURL, JavaScript, Python, Java)

Flags come from flagcdn.com and fonts from Google Fonts, so the page looks best with internet.
Without internet it still works, but the flags are hidden.

## How it works

```
Browser / your app ──HTTP──▶ CurrencyConverter (HttpServer) ──▶ RateService
                                                                    │
                                          live rates (once an hour) ▼
                                           open.er-api.com   or   backup table
```

1. `RateService` asks the public rate API for rates against US dollars and keeps them in a `HashMap`
   (O(1) lookup for any currency).
2. A conversion goes through USD: `amount / rate(from) * rate(to)`. One table is enough for any pair.
3. The server checks the rates are less than one hour old whenever a request comes in. If they are older,
   it fetches again. This happens on the next request, not on a timer.
4. If the live service cannot be reached, the server uses the backup table and says
   `"source": "backup"`. It tries live again after 60 seconds.
5. Rates are swapped in as a whole new map, so a request never sees a half-updated list.

Concepts used: `HttpServer`, `HttpClient`, `HashMap`, `TreeMap`, `List.sort` with a comparator, regex,
custom exceptions, `synchronized`, `volatile`, text blocks, CORS headers.

## Project structure

```
.
├── CurrencyConverter.java   Starts the server and handles the four API routes
├── RateService.java         The library: live and backup rates, conversion (copy this one)
├── Page.java                The landing page (HTML, CSS and JavaScript inside a Java text block)
├── ApiException.java        An error with an HTTP status code, used by the server
├── Example.java             How to use RateService in your own code
├── API.md                   Full API reference
├── LICENSE                  MIT license
└── README.md                This file
```

## Configuration

| Setting | How | Default |
|---|---|---|
| Port | `java CurrencyConverter 9000` | 8080 |
| Rate source URL | `java -Drates.url=http://localhost:9099/ CurrencyConverter` | open.er-api.com |
| Refresh time | `REFRESH_SECONDS` in `RateService.java` | 3600 (one hour) |
| Backup rates | the table in the static block of `RateService.java` | 12 currencies |

The server listens on `127.0.0.1` (your own computer) only.

## Troubleshooting

| Problem | What to do |
|---|---|
| `javac` is not recognized | Install a JDK (version 15 or later) and add it to your PATH. Check with `java -version`. |
| `error: file not found` | Java names are case sensitive. Type `CurrencyConverter.java` exactly, or use `javac *.java`. |
| `Address already in use` | Another program uses the port. Stop the old server with `Ctrl + C`, or run `java CurrencyConverter 9000`. |
| Page shows "Backup rates (offline)" and only 12 currencies | The live service was not reachable. Check you have internet. Open `https://open.er-api.com/v6/latest/USD` in a browser. Some college or office networks block it, so try a mobile hotspot. |
| Flags are missing | The page loads flags from the internet. Check your connection. |
| Codespaces: page does not open from Postman | In the Ports tab, right-click port 8080 and set **Port Visibility** to **Public**. Set it back to Private when you are done. |

## Limitations

- The free rate service updates **once a day**, so these are daily market rates, not tick-by-tick prices.
  Checking every hour does not give newer numbers within the same day.
- The free service limits how often one address may ask. The one-hour cache keeps you well below it.
- Rates are kept in memory. They are reloaded when the server starts.
- There is no login, API key or rate limiting on this server. Do not expose it to the internet as it is.
- The server listens only on your own computer. To reach it from other devices, change the address in
  `CurrencyConverter.main` and add the protection you need.
- Rates are for information only. Do not use them for trading or payments.

## Contributing

Ideas and fixes are welcome.

1. Fork the repository and create a branch.
2. Keep the project free of external libraries.
3. Check it compiles with `javac -Xlint:all *.java` and that the four routes still work.
4. Open a pull request that explains what you changed and why.

Ideas for later: historical rates, a Docker file, more backup currencies, tests.

## Rate data and license

Exchange rates come from the free [Exchange Rate API](https://www.exchangerate-api.com)
(open access endpoint, `open.er-api.com`). Please keep this credit if you use the data.

This project is released under the [MIT License](LICENSE). You may copy, change and use it freely.

Made by Harsh Mithilesh Ajay, MCA Batch-A.
