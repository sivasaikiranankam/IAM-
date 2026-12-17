package com.vt.iam.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By usernameField = By.id("username");
    private final By passwordField = By.id("password");
    private final By loginButton = By.id("login-button");
    private final By dashboardTitle = By.id("dashboard-title");
    private final By loginError = By.id("login-error");
    private final By accessDenied = By.id("access-denied");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void open(String baseUrl) {
        driver.get(baseUrl + "/login");
        wait.until(ExpectedConditions.visibilityOfElementLocated(usernameField));
    }

    public void login(String username, String password) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(usernameField)).sendKeys(username);
        driver.findElement(passwordField).sendKeys(password);
        driver.findElement(loginButton).click();
    }

    public String dashboardTitle() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(dashboardTitle)).getText();
    }

    public String loginError() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(loginError)).getText();
    }

    public void openAdminPage(String baseUrl) {
        driver.get(baseUrl + "/admin");
    }

    public String accessDeniedMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(accessDenied)).getText();
    }
}
