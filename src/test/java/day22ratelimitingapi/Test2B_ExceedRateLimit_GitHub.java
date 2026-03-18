package day22ratelimitingapi;

import io.restassured.RestAssured;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

/**
 * ============================================================
 * TEST 2B : Exceed the Rate Limit — See a REAL 403 Block
 * ============================================================
 *
 * CONCEPT:
 *   GitHub allows 60 requests per hour without login.
 *   This program keeps sending requests in a loop
 *   UNTIL GitHub blocks us with 403 (rate limit exceeded).
 *
 *   You will ACTUALLY see the moment GitHub says STOP.
 *
 * WHAT YOU WILL SEE:
 *   Requests 1 to ~59  → 200 OK  (remaining count goes down)
 *   Request ~60        → 403     (BLOCKED! rate limit hit)
 *
 * IMPORTANT NOTE:
 *   After running this, your IP is blocked for up to 1 hour.
 *   This is normal — it's the whole point of rate limiting!
 *
 * HOW TO RUN:
 *   Same pom.xml as before → Run As → Java Application
 * ============================================================
 */
public class Test2B_ExceedRateLimit_GitHub {

    private static final String API_URL = "https://api.github.com/users/octocat";

    public static void main(String[] args) {

        RestAssured.useRelaxedHTTPSValidation();

        System.out.println("============================================================");
        System.out.println("  TEST 2B : Exceed the Rate Limit — GitHub API");
        System.out.println("  We will keep sending until GitHub BLOCKS us!");
        System.out.println("  Watch X-RateLimit-Remaining count down to 0...");
        System.out.println("============================================================");
        System.out.println();

        int requestNumber = 0;

        // Keep looping FOREVER — we will break out when blocked
        while (true) {

            requestNumber++;

            // Send the request
            Response response = given()
                    .header("Accept", "application/json")
                    .when()
                    .get(API_URL);

            int statusCode = response.getStatusCode();

            // Read rate limit headers
            String remaining = response.getHeader("X-RateLimit-Remaining");
            String limit     = response.getHeader("X-RateLimit-Limit");

            // ── Case 1: Still within limit ────────────────────
            if (statusCode == 200) {

                System.out.println("Request #" + requestNumber
                        + "  |  Status: 200 OK"
                        + "  |  Remaining: " + remaining + " / " + limit);

                // Warn when getting close to the limit
                if (remaining != null && Integer.parseInt(remaining) <= 5) {
                    System.out.println("  ⚠️  ALMOST AT LIMIT — only " + remaining + " requests left!");
                }
            }

            // ── Case 2: Rate limit exceeded — BLOCKED! ────────
            else if (statusCode == 403 || statusCode == 429) {

                System.out.println();
                System.out.println("============================================================");
                System.out.println("  ❌ BLOCKED on Request #" + requestNumber);
                System.out.println("  Status Code : " + statusCode);
                System.out.println("  Remaining   : " + remaining);  // will show 0
                System.out.println();
                System.out.println("  GitHub says: You have exceeded the rate limit.");
                System.out.println("  You must wait ~1 hour before GitHub accepts");
                System.out.println("  your requests again.");
                System.out.println();
                System.out.println("  This is RATE LIMITING in action!");
                System.out.println("============================================================");

                // Stop the loop — we have seen what we came to see
                break;
            }

            // ── Case 3: Some other error ──────────────────────
            else {
                System.out.println("Request #" + requestNumber
                        + "  |  Unexpected Status: " + statusCode);
                System.out.println("  Body: " + response.getBody().asString());
                break;
            }
        }

        System.out.println();
        System.out.println("  DONE. Total requests sent: " + requestNumber);
    }
}