package day21networkinterception;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.devtools.DevTools;
import org.openqa.selenium.devtools.v145.fetch.Fetch;
import org.openqa.selenium.devtools.v145.fetch.model.HeaderEntry;
import org.openqa.selenium.devtools.v145.fetch.model.RequestPattern;
import org.openqa.selenium.devtools.v145.fetch.model.RequestStage;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class SeleniumNetworkInterception2 {
    public static void main(String[] args) throws InterruptedException {

        // Initialize ChromeDriver
        WebDriver wd = new ChromeDriver();

        // Access to the DevTools
        DevTools devTools = ((ChromeDriver) wd).getDevTools();
        devTools.createSession();

        // Enable Fetch domain with interception at REQUEST stage
        devTools.send(Fetch.enable(
                Optional.of(List.of(
                        new RequestPattern(
                                Optional.of("*"),
                                Optional.empty(),
                                Optional.of(RequestStage.REQUEST)))),
                Optional.empty()));

        devTools.addListener(Fetch.requestPaused(), request -> {
            String url = request.getRequest().getUrl();
            System.out.println("Intercepted: " + request.getRequest().getMethod() + " " + url);

            if (url.contains("verify")) {
                System.out.println("Mocking response for: " + url);

                String jsonResponse = """
                        {
                            "status": "SUCCESS",
                            "message": "Citizen registration verified successfully.",
                            "transaction_id": "Mock-TXN-OL8D1CD3",
                            "amount_deducted": "0.00 (~$1.00 USD)",
                            "username": "jatin123",
                            "timestamp": "2026-03-16T05:12:41.258Z"
                        }
                        """;

                String jsonResponseBase64 = Base64.getEncoder()
                        .encodeToString(jsonResponse.getBytes(StandardCharsets.UTF_8));

                // ✅ Provide Content-Type and CORS headers so the browser parses the response
                List<HeaderEntry> responseHeaders = List.of(
                        new HeaderEntry("Content-Type", "application/json"),
                        new HeaderEntry("Access-Control-Allow-Origin", "*")
                );

                devTools.send(Fetch.fulfillRequest(
                        request.getRequestId(),
                        200,
                        Optional.of(responseHeaders),   // ✅ Fixed: was Optional.empty()
                        Optional.empty(),
                        Optional.of(jsonResponseBase64),
                        Optional.empty()
                ));

                System.out.println("Mock response sent successfully.");

            } else {
                devTools.send(Fetch.continueRequest(
                        request.getRequestId(),
                        Optional.empty(),
                        Optional.empty(),
                        Optional.empty(),
                        Optional.empty(),
                        Optional.empty()
                ));
            }
        });

        // Navigate to the mock API site
        wd.get("http://mock-api.techwithjatin.com/");

        // Create WebDriverWait with 10 seconds timeout
        WebDriverWait wait = new WebDriverWait(wd, Duration.ofSeconds(10));

        // Enter username
        WebElement userNameTextBox = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username")));
        userNameTextBox.sendKeys("jatin123");

        // Enter password
        WebElement passwordTextBox = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("password")));
        passwordTextBox.sendKeys("jatin123");

        // Click register button
        WebElement registerButton = wait.until(ExpectedConditions.elementToBeClickable(By.id("registerBtn")));
        registerButton.click();

        System.out.println("Register button clicked successfully.");

        // ✅ Wait for UI to update after mock response is processed
        Thread.sleep(3000);

        // ✅ Optional: Wait for a success message element to appear on the UI
        // Uncomment and adjust the selector if you know the result element's ID/class
        // WebElement result = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("responseMessage")));
        // System.out.println("UI Response: " + result.getText());
    }
}