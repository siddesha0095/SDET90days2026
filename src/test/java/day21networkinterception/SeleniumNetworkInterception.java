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
import org.openqa.selenium.devtools.v145.fetch.model.RequestPattern;
import org.openqa.selenium.devtools.v145.fetch.model.RequestStage;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class SeleniumNetworkInterception {
	public static void main(String[] args) {
		// Initialize ChromeDriver
		WebDriver wd = new ChromeDriver();

		// Access to the DevTools
		DevTools devTools = ((ChromeDriver) wd).getDevTools();
		devTools.createSession(); // Mandatory!!

		// devTools.send(Fetch.enable(null, null))

		// Enable Fetch domain with interception
		// devTools.send(Fetch.enable(null, null))

		devTools.send(Fetch.enable(
				Optional.of(List
						.of(new RequestPattern(Optional.of("*"), Optional.empty(), Optional.of(RequestStage.REQUEST)))),
				Optional.empty()));

		devTools.addListener(Fetch.requestPaused(), request -> {
			System.out.println("Intercepted!!");
			System.out.println(request.getRequest().getMethod());
			System.out.println(request.getRequest().getUrl());
			String url = request.getRequest().getUrl();

			if (url.contains("verify")) {
				// intercept and mock the response!!
				System.out.println("Need to mock this api response!!");

				String jsonResponse = """
											{
						    "status": "SUCCESS",
						    "message": "Citizen registration verified successfully.",
						    "transaction_id": "Mock -TXN-OL8D1CD3",
						    "amount_deducted": "0.00 (~$1.00 USD)",
						    "username": "jatin123",
						    "timestamp": "2026-03-16T05:12:41.258Z"
						}
												""";

				// Encode JSON to Base64
				String jsonResponseBase64 = Base64.getEncoder()
						.encodeToString(jsonResponse.getBytes(StandardCharsets.UTF_8));

				devTools.send(Fetch.fulfillRequest(request.getRequestId(), 200, Optional.empty(), Optional.empty(),
						Optional.of(jsonResponseBase64), Optional.empty()));

			}

			else {
				devTools.send(Fetch.continueRequest(request.getRequestId(), Optional.empty(), Optional.empty(),
						Optional.empty(), Optional.empty(), Optional.empty()));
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

		// Confirmation message
		System.out.println("Register button clicked successfully.");
	}
}