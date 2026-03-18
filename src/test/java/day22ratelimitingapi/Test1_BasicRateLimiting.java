package day22ratelimitingapi;

import io.restassured.RestAssured;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

/**
 * ============================================================
 * TEST 1 : Basic Rate Limiting — Watch Response Codes
 * ============================================================
 *
 * CONCEPT BEING TESTED:
 *   Rate Limiting = A server allows only a FIXED number of
 *   requests per time window (e.g. 100 requests/minute).
 *   Once the limit is exceeded, further requests are
 *   BLOCKED or REJECTED with HTTP 429 Too Many Requests.
 *
 * API USED:
 *   https://catfact.ninja/fact
 *   → Completely free, no signup, no token needed.
 *   → Returns a random cat fact as JSON.
 *   → Example response: { "fact": "...", "length": 72 }
 *
 * WHAT THIS PROGRAM DOES:
 *   Sends 10 rapid GET requests in a loop to the same endpoint.
 *   For each request it prints:
 *     • HTTP status code  (200 = OK, 429 = Rate Limited)
 *     • A snippet of the response body
 *     • Any Retry-After header returned by the server
 *   At the end it prints a summary: how many succeeded vs blocked.
 *
 * HOW TO RUN IN ECLIPSE:
 *   1. Create a Maven project.
 *   2. Add the dependency below to pom.xml (inside <dependencies>):
 *
 *        <dependency>
 *            <groupId>io.rest-assured</groupId>
 *            <artifactId>rest-assured</artifactId>
 *            <version>5.3.2</version>
 *        </dependency>
 *
 *   3. Right-click project → Maven → Update Project.
 *   4. Place this file in  src/main/java/
 *   5. Right-click this file → Run As → Java Application.
 *
 * EXPECTED OUTPUT (when API is lenient):
 *   All 10 requests return 200 — meaning catfact.ninja has a
 *   generous limit. The important thing is understanding the
 *   CODE PATTERN that would catch a 429 when a strict API is used.
 *
 * TO SEE A REAL 429:
 *   Replace the URL with a stricter API (e.g. GitHub API without
 *   a token has a 60 req/hour limit). Test2 covers that.
 * ============================================================
 */
public class Test1_BasicRateLimiting {

    // ── Configuration ──────────────────────────────────────────
    private static final String API_URL      = "https://catfact.ninja/fact";
    private static final int    TOTAL_REQUESTS = 10;   // number of requests to fire
    // ───────────────────────────────────────────────────────────

    public static void main(String[] args) {

        // Disable SSL certificate checking (avoids SSL errors on some networks)
        RestAssured.useRelaxedHTTPSValidation();

        printBanner();

        int successCount = 0;   // tracks HTTP 200 responses
        int blockedCount = 0;   // tracks HTTP 429 responses
        int otherCount   = 0;   // tracks anything else (5xx, 503 etc.)

        // ── Main Loop ─────────────────────────────────────────
        // This is the core of rate-limit testing:
        // Fire N requests as fast as possible and observe responses.
        // ──────────────────────────────────────────────────────
        for (int i = 1; i <= TOTAL_REQUESTS; i++) {

            System.out.println("Sending request " + i + " of " + TOTAL_REQUESTS + " ...");

            // ── Build & send the GET request ──────────────────
            Response response = given()
                    .header("Accept", "application/json")   // ask for JSON back
                    .when()
                    .get(API_URL);                          // fire GET
            // ─────────────────────────────────────────────────

            int statusCode = response.getStatusCode();

            // ── Evaluate the response ─────────────────────────
            if (statusCode == 200) {
                // ✅ Request succeeded — server has NOT yet hit its limit
                successCount++;

                // Pull the "fact" field from the JSON body
                String fact = response.jsonPath().getString("fact");

                // Trim long facts to 50 chars so output stays readable
                String snippet = (fact != null && fact.length() > 50)
                        ? fact.substring(0, 50) + "..."
                        : fact;

                System.out.println("  ✅  Status : 200 OK");
                System.out.println("  📄  Body   : " + snippet);

            } else if (statusCode == 429) {
                // ❌ Rate Limited — server rejected this request
                // This is the CORE of what we are testing!
                blockedCount++;

                // "Retry-After" header tells client HOW LONG to wait
                // before sending the next request (in seconds)
                String retryAfter = response.getHeader("Retry-After");

                System.out.println("  ❌  Status      : 429 Too Many Requests — RATE LIMITED!");
                System.out.println("  ⏳  Retry-After : "
                        + (retryAfter != null ? retryAfter + " seconds" : "header not present"));

            } else {
                // ⚠️ Unexpected status — network issue, server error etc.
                otherCount++;
                System.out.println("  ⚠️  Status : " + statusCode + " (unexpected)");
                System.out.println("  📄  Body   : " + response.getBody().asString());
            }

            System.out.println(); // blank line between requests for readability
        }

        // ── Summary ───────────────────────────────────────────
        printSummary(successCount, blockedCount, otherCount);
    }


    // ── Helper : print opening banner ─────────────────────────
    private static void printBanner() {
        System.out.println("=".repeat(60));
        System.out.println("  TEST 1 : Basic Rate Limiting");
        System.out.println("  API    : " + API_URL);
        System.out.println("  Firing : " + TOTAL_REQUESTS + " rapid requests");
        System.out.println("=".repeat(60));
        System.out.println();
    }


    // ── Helper : print closing summary ────────────────────────
    private static void printSummary(int success, int blocked, int other) {
        System.out.println("=".repeat(60));
        System.out.println("  SUMMARY");
        System.out.println("=".repeat(60));
        System.out.println("  ✅  Successful (200 OK)          : " + success);
        System.out.println("  ❌  Rate Limited (429)           : " + blocked);
        System.out.println("  ⚠️   Other (5xx / unexpected)    : " + other);
        System.out.println();

        if (blocked == 0) {
            System.out.println("  ℹ️  No 429 received — catfact.ninja has a generous limit.");
            System.out.println("  ℹ️  The CODE PATTERN above is what you use against strict APIs.");
            System.out.println("  ℹ️  Run Test2 to see a REAL 429 from the GitHub API.");
        } else {
            System.out.println("  🎉 Rate limit HIT! You observed a real 429 response.");
        }
        System.out.println("=".repeat(60));
    }
}