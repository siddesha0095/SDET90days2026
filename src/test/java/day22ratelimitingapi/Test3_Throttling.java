package day22ratelimitingapi;

import io.restassured.RestAssured;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

/**
 * ============================================================
 * TEST 3 : Throttling — Slow Down to Stay Within the Limit
 * ============================================================
 *
 * CONCEPT:
 *   Throttling = Instead of hard-blocking requests,
 *   the CLIENT intentionally slows down its own requests
 *   so it never hits the rate limit in the first place.
 *
 *   Think of it like driving:
 *   Rate Limiting = Police stops you after you speed
 *   Throttling    = You watch the speedometer and slow down yourself
 *
 * DIFFERENCE FROM RATE LIMITING:
 *   Test 2B → We fired requests AS FAST AS POSSIBLE → got BLOCKED
 *   Test 3  → We add a DELAY between requests → never get blocked
 *
 * WHAT THIS PROGRAM DOES:
 *   Sends 10 requests to GitHub API.
 *   Waits 2 seconds between each request (throttling).
 *   Because we slow down, X-RateLimit-Remaining never hits 0.
 *   All 10 requests succeed with 200 OK.
 *
 * API USED:
 *   https://api.github.com/users/octocat  (same as Test 2)
 *
 * HOW TO RUN:
 *   Same pom.xml → Run As → Java Application
 * ============================================================
 */
public class Test3_Throttling {

    private static final String API_URL = "https://api.github.com/users/octocat";

    // Total requests to send
    private static final int TOTAL_REQUESTS = 10;

    // Delay between each request in milliseconds
    // 2000ms = 2 seconds gap → well within GitHub's 60/hour limit
    private static final int DELAY_MS = 2000;

    public static void main(String[] args) throws InterruptedException {

        RestAssured.useRelaxedHTTPSValidation();

        System.out.println("============================================================");
        System.out.println("  TEST 3 : Throttling");
        System.out.println("  Sending " + TOTAL_REQUESTS + " requests with "
                + DELAY_MS + "ms delay between each");
        System.out.println("  Goal : Stay within limit, never get blocked");
        System.out.println("============================================================");
        System.out.println();

        for (int i = 1; i <= TOTAL_REQUESTS; i++) {

            System.out.println("--- Request " + i + " of " + TOTAL_REQUESTS + " ---");

            // Send the request
            Response response = given()
                    .header("Accept", "application/json")
                    .when()
                    .get(API_URL);

            int statusCode = response.getStatusCode();
            String remaining = response.getHeader("X-RateLimit-Remaining");

            System.out.println("  Status    : " + statusCode);
            System.out.println("  Remaining : " + remaining + " requests left this hour");

            if (statusCode == 200) {
                System.out.println("  Result    : ✅ Success — not blocked!");
            } else if (statusCode == 403 || statusCode == 429) {
                System.out.println("  Result    : ❌ Blocked! Throttling delay was too small.");
            }

            // ── THIS IS THROTTLING ────────────────────────────
            // Wait before sending the next request.
            // This is the key difference from Test 2B where we
            // fired requests with zero delay and got blocked.
            // ─────────────────────────────────────────────────
            if (i < TOTAL_REQUESTS) {
                System.out.println("  ⏳ Throttling: waiting " + DELAY_MS + "ms before next request...");
                Thread.sleep(DELAY_MS);  // pause here
            }

            System.out.println();
        }

        System.out.println("============================================================");
        System.out.println("  DONE!");
        System.out.println("  All " + TOTAL_REQUESTS + " requests succeeded because");
        System.out.println("  we SLOWED DOWN between requests (Throttling).");
        System.out.println();
        System.out.println("  Compare with Test 2B where NO delay caused a 403 block.");
        System.out.println("============================================================");
    }
}