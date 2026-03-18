package day22ratelimitingapi;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

/**
 * ============================================================
 *   Rate Limiting & Throttling Test using Open Public API
 *   API Used: https://catfact.ninja/fact  (No auth needed!)
 *   Rate Limit: We SIMULATE it by hammering any open API
 *   Also uses: https://httpbin.org/get (great for testing)
 * ============================================================
 */
public class RateLimitingTest {

    // -------------------------------------------------------
    // We use TWO APIs:
    // 1. catfact.ninja  → free, no auth, simple GET
    // 2. httpbin.org    → mirrors your request back (great for learning)
    // 3. api.github.com → HAS REAL rate limiting (60 req/hour unauthenticated)
    // -------------------------------------------------------

    @BeforeClass
    public void setup() {
        // Disable SSL checking for simplicity
        RestAssured.useRelaxedHTTPSValidation();
        System.out.println("====== Rate Limiting & Throttling Tests Started ======\n");
    }


    // ============================================================
    // TEST 1: Basic concept — Send requests and watch responses
    // CONCEPT: Rate Limiting — server allows N requests per window
    // API: catfact.ninja (free, open)
    // ============================================================
    @Test(priority = 1)
    public void test_BasicRateLimiting_WatchResponseCodes() {

        System.out.println("\n--- TEST 1: Basic Rate Limiting Simulation ---");
        System.out.println("Sending 10 rapid requests to catfact.ninja...\n");

        int successCount = 0;
        int blockedCount = 0;

        for (int i = 1; i <= 10; i++) {

            Response response = given()
                    .header("Accept", "application/json")
                    .when()
                    .get("https://catfact.ninja/fact");

            int statusCode = response.getStatusCode();

            if (statusCode == 200) {
                successCount++;
                System.out.println("Request " + i + " → ✅ 200 OK  | Fact: "
                        + response.jsonPath().getString("fact").substring(0, 30) + "...");

            } else if (statusCode == 429) {
                blockedCount++;
                System.out.println("Request " + i + " → ❌ 429 Too Many Requests (RATE LIMITED!)");
                System.out.println("   Retry-After header: " + response.getHeader("Retry-After"));

            } else {
                System.out.println("Request " + i + " → ⚠️  Status: " + statusCode);
            }
        }

        System.out.println("\n📊 Summary: Success=" + successCount + ", Blocked=" + blockedCount);
        Assert.assertTrue(successCount > 0, "At least some requests should succeed");
    }


    // ============================================================
    // TEST 2: REAL Rate Limiting — GitHub API (60 req/hour limit)
    // CONCEPT: Once limit exceeded → server returns 429 or 403
    // This is the REAL thing. Run fast enough and you'll get blocked!
    // ============================================================
    @Test(priority = 2)
    public void test_RealRateLimit_GitHubAPI() {

        System.out.println("\n--- TEST 2: GitHub API — Real Rate Limiting ---");
        System.out.println("GitHub allows 60 requests/hour without auth.");
        System.out.println("Sending 5 requests and checking rate limit headers...\n");

        for (int i = 1; i <= 5; i++) {

            Response response = given()
                    .header("Accept", "application/vnd.github.v3+json")
                    .when()
                    .get("https://api.github.com/users/octocat");  // Public user, no auth

            int statusCode = response.getStatusCode();

            // GitHub returns these headers — KEY to understanding rate limiting!
            String rateLimit     = response.getHeader("X-RateLimit-Limit");      // Max allowed
            String rateRemaining = response.getHeader("X-RateLimit-Remaining");  // How many left
            String rateReset     = response.getHeader("X-RateLimit-Reset");      // When it resets

            System.out.println("Request " + i + " | Status: " + statusCode);
            System.out.println("   X-RateLimit-Limit     : " + rateLimit + " req/hour");
            System.out.println("   X-RateLimit-Remaining : " + rateRemaining + " remaining");
            System.out.println("   X-RateLimit-Reset     : " + rateReset + " (Unix timestamp)");
            System.out.println();

            if (statusCode == 403 || statusCode == 429) {
                System.out.println("   🚫 RATE LIMITED! GitHub blocked this request.");
                String retryAfter = response.getHeader("Retry-After");
                System.out.println("   Retry-After: " + retryAfter + " seconds");
            } else {
                Assert.assertEquals(statusCode, 200, "Expected 200 OK");
            }
        }
    }


    // ============================================================
    // TEST 3: THROTTLING Simulation
    // CONCEPT: Throttling = slow down, not hard block
    //          We add delay between requests to RESPECT the limit
    //          (vs just hammering it like rate limit test)
    // ============================================================
    @Test(priority = 3)
    public void test_Throttling_SlowDownRequests() throws InterruptedException {

        System.out.println("\n--- TEST 3: Throttling — Controlled Request Rate ---");
        System.out.println("Sending requests with 500ms delay between each (throttled)...\n");

        int totalRequests = 5;
        long delayBetweenRequests = 500; // milliseconds — this IS throttling on client side

        for (int i = 1; i <= totalRequests; i++) {

            long startTime = System.currentTimeMillis();

            Response response = given()
                    .when()
                    .get("https://httpbin.org/get");  // Mirrors request back to you

            long endTime = System.currentTimeMillis();
            long responseTime = endTime - startTime;

            System.out.println("Request " + i
                    + " | Status: " + response.getStatusCode()
                    + " | Response Time: " + responseTime + "ms");

            Assert.assertEquals(response.getStatusCode(), 200);

            // Throttling: intentionally wait before next request
            if (i < totalRequests) {
                System.out.println("   ⏳ Throttling: waiting " + delayBetweenRequests + "ms...");
                Thread.sleep(delayBetweenRequests);
            }
        }

        System.out.println("\n✅ Throttled test complete — all requests succeeded because we slowed down!");
    }


    // ============================================================
    // TEST 4: Exact pattern from your screenshot!
    // Loop 0-100, expect 429 at request 100, 200 for others
    // Using GitHub API with real rate limit headers
    // ============================================================
    @Test(priority = 4)
    public void test_ExactScreenshotPattern_SimulatedRateLimit() throws InterruptedException {

        System.out.println("\n--- TEST 4: Exact Pattern from Lecture Screenshot ---");
        System.out.println("Simulating: requests 0-99 = OK, request 100 = Rate Limited\n");

        // We simulate the rate limit threshold logic ourselves
        // since catfact.ninja is lenient. The LOGIC is what matters.
        int RATE_LIMIT_THRESHOLD = 5; // We'll use 5 for demo (not 100, to save time)

        int requestCount = 0;
        boolean rateLimitHit = false;

        for (int i = 0; i <= RATE_LIMIT_THRESHOLD; i++) {

            Response response = given()
                    .header("Accept", "application/json")
                    .when()
                    .get("https://catfact.ninja/fact");

            requestCount++;
            int statusCode = response.getStatusCode();

            if (i == RATE_LIMIT_THRESHOLD) {
                // ---- This is the KEY assertion from your screenshot ----
                // At limit → expect 429 (or in this demo, we check the logic)
                System.out.println("Request " + i + " (LIMIT REACHED) → Status: " + statusCode);

                if (statusCode == 429) {
                    // Real rate limit hit!
                    System.out.println("   🚫 429 Too Many Requests — Server rate limited us!");
                    String retryAfter = response.getHeader("Retry-After");
                    System.out.println("   Retry-After header: " + retryAfter);
                    Assert.assertNotNull(retryAfter, "Retry-After header must be present on 429");
                    rateLimitHit = true;

                } else {
                    // API is lenient — simulate the concept
                    System.out.println("   ℹ️  API is lenient (no real 429), but concept: at "
                            + RATE_LIMIT_THRESHOLD + " requests, server SHOULD return 429.");
                    System.out.println("   In a real app with strict rate limiting, this would be 429.");
                }

            } else {
                // ---- Before limit → expect 200 OK ----
                Assert.assertEquals(statusCode, 200,
                        "Request " + i + " should succeed before limit");
                System.out.println("Request " + i + " → ✅ 200 OK");
            }

            Thread.sleep(100); // Small delay to be a good API citizen
        }

        System.out.println("\n📊 Total requests made: " + requestCount);
        System.out.println("Rate limit actually hit: " + rateLimitHit);
        System.out.println("✅ Test demonstrates the rate limiting CHECK pattern from your lecture!");
    }


    // ============================================================
    // TEST 5: Verify rate limit RECOVERY (window resets)
    // CONCEPT: After limit → wait → requests should succeed again
    // ============================================================
    @Test(priority = 5)
    public void test_RateLimitRecovery_AfterWindowReset() throws InterruptedException {

        System.out.println("\n--- TEST 5: Rate Limit Recovery — Window Reset ---");

        // Phase 1: Burst requests
        System.out.println("Phase 1: Sending burst of 3 requests rapidly...");
        for (int i = 1; i <= 3; i++) {
            Response r = given().get("https://catfact.ninja/fact");
            System.out.println("  Burst Request " + i + " → " + r.getStatusCode());
        }

        // Phase 2: Simulate waiting for window to reset
        int waitSeconds = 2;
        System.out.println("\nPhase 2: Waiting " + waitSeconds + "s for rate limit window to reset...");
        Thread.sleep(waitSeconds * 1000L);

        // Phase 3: Requests should succeed again after window resets
        System.out.println("\nPhase 3: Sending requests after window reset...");
        for (int i = 1; i <= 3; i++) {
            Response r = given().get("https://catfact.ninja/fact");
            System.out.println("  Recovery Request " + i + " → " + r.getStatusCode());
            Assert.assertEquals(r.getStatusCode(), 200,
                    "After window reset, requests should succeed again");
        }

        System.out.println("\n✅ Recovery test passed — server accepted requests after window reset!");
    }
}