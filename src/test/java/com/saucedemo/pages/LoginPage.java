package com.saucedemo.pages;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;

public class LoginPage extends BasePage {

    private final SelenideElement usernameField = $("#user-name");
    private final SelenideElement passwordField = $("#password");
    private final SelenideElement loginButton = $("#login-button");
    private final SelenideElement errorMessage = $("[data-test='error']");

    /** Opens the site (Configuration.baseUrl) and waits for the login form. */
    @Step("Open the login page")
    public static LoginPage open() {
        Selenide.open("/");
        return loaded();
    }

    static LoginPage loaded() {
        return waitUntilReady(new LoginPage());
    }

    @Override
    protected SelenideElement readyMarker() {
        return loginButton;
    }

    /** Successful login moves to another page, so it returns that page. */
    @Step("Log in as '{username}'")
    public ProductsPage loginAs(String username, String password) {
        submit(username, password);
        return ProductsPage.loaded();
    }

    /** Failed login stays here, so it returns this page, after the error has appeared. */
    @Step("Try to log in as '{username}', expecting to stay on the login page")
    public LoginPage loginExpectingError(String username, String password) {
        submit(username, password);
        errorMessage.shouldBe(visible);
        return this;
    }

    public SelenideElement errorMessage() {
        return errorMessage;
    }

    public SelenideElement loginButton() {
        return loginButton;
    }

    private void submit(String username, String password) {
        usernameField.setValue(username);
        passwordField.setValue(password);
        loginButton.click();
    }
}
