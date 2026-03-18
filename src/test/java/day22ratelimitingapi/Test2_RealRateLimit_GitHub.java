package day22ratelimitingapi;

import io.restassured.RestAssured;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

/**
 * ============================================================
 * TEST 2 : Real Rate Limiting using GitHub Public API
 * ============================================================
 *
 * CONCEPT:
 *   GitHub allows only 60 requests per hour without login.
 *   Every response from GitHub includes special HEADERS
 *   that tell you:
 *     - How many requests you are allowed  (X-RateLimit-Limit)
 *     - How many requests you have left    (X-RateLimit-Remaining)
 *     - When the limit will reset          (X-RateLimit-Reset)
 *
 *   This is how REAL rate limiting works in production APIs.
 *
 * WHAT THIS PROGRAM DOES:
 *   Sends 5 requests to GitHub API one by one.
 *   After each request, prints the rate limit headers
 *   so you can SEE the "remaining" count going down.
 *
 * API USED:
 *   https://api.github.com/users/octocat
 *   → Public endpoint, no token needed.
 *   → Returns info about GitHub's mascot user "octocat".
 *
 * HOW TO RUN:
 *   Same pom.xml dependency as Test 1.
 *   Place in src/main/java → Run As → Java Application
 * ============================================================
 */
public class Test2_RealRateLimit_GitHub {

    // GitHub public API — no login needed
    private static final String API_URL = "https://api.github.com/users/octocat";

    // We send only 5 requests (enough to see headers going down)
    private static final int TOTAL_REQUESTS = 5;

    public static void main(String[] args) {

        // Disable SSL issues
        RestAssured.useRelaxedHTTPSValidation();

        System.out.println("============================================================");
        System.out.println("  TEST 2 : Real Rate Limiting — GitHub API");
        System.out.println("  URL    : " + API_URL);
        System.out.println("  Limit  : 60 requests per hour (no login)");
        System.out.println("============================================================");
        System.out.println();

        // Send requests one by one
        for (int i = 1; i <= TOTAL_REQUESTS; i++) {

            System.out.println("--- Request " + i + " ---");

            // Send GET request to GitHub
            Response response = given()
                    .header("Accept", "application/json")
                    .when()
                    .get(API_URL);

            // Read the status code
            int statusCode = response.getStatusCode();

            // Read the 3 important rate limit headers from GitHub
            String limit     = response.getHeader("X-RateLimit-Limit");     // total allowed
            String remaining = response.getHeader("X-RateLimit-Remaining"); // how many left
            String reset     = response.getHeader("X-RateLimit-Reset");     // when it resets

            // Print status
            System.out.println("  Status Code           : " + statusCode);

            // Print rate limit headers
            System.out.println("  X-RateLimit-Limit     : " + limit + "  ← max requests allowed per hour");
            System.out.println("  X-RateLimit-Remaining : " + remaining + "  ← requests you still have left");
            System.out.println("  X-RateLimit-Reset     : " + reset + "  ← resets at this time (Unix format)");

            // Check what happened
            if (statusCode == 200) {
                System.out.println("  Result : ✅ SUCCESS — request was accepted");

            } else if (statusCode == 403 || statusCode == 429) {
                // GitHub returns 403 (not 429) when rate limit is hit
                System.out.println("  Result : ❌ RATE LIMITED — GitHub blocked this request!");
                System.out.println("  Tip    : Wait 1 hour OR use a personal access token.");
            }

            System.out.println(); // blank line between requests
        }

        System.out.println("============================================================");
        System.out.println("  DONE! Watch how X-RateLimit-Remaining decreased each time.");
        System.out.println("  If you run this 60 times, GitHub will return 403.");
        System.out.println("============================================================");
    }
}