# API reference

Base URL when you run the server on your own computer: `http://localhost:8080`
(or the port you chose, for example `java CurrencyConverter 9000`).

- All routes use **GET**.
- All answers are **JSON** (`Content-Type: application/json; charset=utf-8`), except `/`, which is the web page.
- **CORS is on** (`Access-Control-Allow-Origin: *`), so JavaScript on any website can call it.
- Currency codes are three letters and **not case sensitive**: `inr`, `INR` and `Inr` are the same.
- No API key and no login.

Every successful answer has two fields that tell you where the numbers came from:

| Field | Meaning |
|---|---|
| `source` | `"live"` (fresh from the rate service) or `"backup"` (built-in table, the service was not reachable) |
| `updated` | When the server last tried to refresh the rates (UTC, ISO 8601) |

The values in the examples are illustrative. Real numbers change every day.

---

## GET /convert

Convert an amount from one currency to another.

**Parameters**

| Name | Required | Description |
|---|---|---|
| `amount` | yes | A number from 0 to 1000000000000 |
| `from` | yes | Currency code to convert from |
| `to` | yes | Currency code to convert to |

**Example**

```
GET /convert?amount=1000&from=INR&to=USD
```

```json
{
  "from": "INR",
  "to": "USD",
  "amount": 1000.0,
  "result": 11.98,
  "rate": 0.011976,
  "source": "live",
  "updated": "2026-12-13T09:50:40.258150428Z"
}
```

| Field | Meaning |
|---|---|
| `result` | The converted amount, rounded to 2 decimal places |
| `rate` | What 1 unit of `from` is worth in `to`, rounded to 6 decimal places |

---

## GET /rates

All rates for one base currency: how much of each currency equals 1 unit of the base.

**Parameters**

| Name | Required | Description |
|---|---|---|
| `base` | no | Base currency code. Default `USD` |

**Example**

```
GET /rates?base=INR
```

```json
{
  "base": "INR",
  "source": "live",
  "updated": "2026-12-13T09:50:40.258150428Z",
  "rates": {
    "AED": 0.043952,
    "EUR": 0.011018,
    "INR": 1.0,
    "USD": 0.011976
  }
}
```

The `rates` object is sorted by currency code and has all 160+ currencies when the source is live
(shortened here).

---

## GET /compare

One amount shown in every other currency, **largest value first**.

**Parameters**

| Name | Required | Description |
|---|---|---|
| `amount` | yes | A number from 0 to 1000000000000 |
| `from` | yes | Currency code of the amount |

**Example**

```
GET /compare?amount=100&from=USD
```

```json
{
  "from": "USD",
  "amount": 100.0,
  "source": "live",
  "results": [
    { "code": "JPY", "value": 15000.0 },
    { "code": "INR", "value": 8350.0 },
    { "code": "EUR", "value": 92.0 }
  ]
}
```

`results` leaves out the `from` currency itself. Values are rounded to 2 decimal places.

---

## GET /currencies

The list of supported currencies with their names, sorted by code.

**Example**

```
GET /currencies
```

```json
[
  { "code": "AED", "name": "UAE Dirham" },
  { "code": "AUD", "name": "Australian Dollar" },
  { "code": "EUR", "name": "Euro" }
]
```

With live rates the list has 160+ entries. Rates that come back as zero or bad numbers are skipped.
When the source is `backup`, the list has the 12 backup currencies: USD, INR, EUR, GBP, JPY, AED, AUD,
CAD, CHF, CNY, SGD, SAR.

---

## Errors

Errors are JSON with an `error` message and a matching HTTP status code.

```json
{ "error": "Unknown currency: XXX" }
```

| Status | `error` message | Cause |
|---|---|---|
| 400 | `Missing parameter: amount` (or `from`, `to`) | A required parameter is not in the URL |
| 400 | `Amount must be a number` | `amount` is not a number, for example `abc` |
| 400 | `Amount must be between 0 and 1000000000000` | `amount` is negative or too large |
| 404 | `Unknown currency: XXX` | The code is not in the rate table |
| 404 | `Unknown route` | The path does not exist, or the method is not GET |

A URL with broken percent-encoding (for example `%ZZ`) is refused by the Java server itself with a plain
`400 Bad Request` page, before the API sees it.

`OPTIONS` requests (the check a browser makes before a cross-site call) get `204 No Content` with the CORS headers.

---

## Caching and rate limits

- The server keeps rates for **one hour**. The next request after that triggers a refresh.
- The free rate service itself only updates **once a day**, so a refresh often returns the same numbers.
- If a refresh fails and the server already has live rates, it keeps using them. If it never got live rates,
  it uses the backup table and tries again after 60 seconds.
- This server has no limit of its own on how often you call it.

---

## Examples in other languages

**curl**

```bash
curl "http://localhost:8080/convert?amount=1000&from=INR&to=USD"
```

**JavaScript**

```js
const res = await fetch("http://localhost:8080/convert?amount=1000&from=INR&to=USD");
if (!res.ok) throw new Error((await res.json()).error);
const { result } = await res.json();
console.log(result);
```

**Python**

```python
import requests

r = requests.get("http://localhost:8080/convert",
                 params={"amount": 1000, "from": "INR", "to": "USD"})
r.raise_for_status()
print(r.json()["result"])
```

**Java 11+**

```java
var client = java.net.http.HttpClient.newHttpClient();
var req = java.net.http.HttpRequest.newBuilder(
        java.net.URI.create("http://localhost:8080/convert?amount=1000&from=INR&to=USD")).build();
var res = client.send(req, java.net.http.HttpResponse.BodyHandlers.ofString());
System.out.println(res.statusCode() + " " + res.body());
```

**Use it without the server (Java library)**

```java
double usd = RateService.convert(1000, "INR", "USD");
```

See the [README](README.md#use-it-as-a-java-library) for the library methods.
