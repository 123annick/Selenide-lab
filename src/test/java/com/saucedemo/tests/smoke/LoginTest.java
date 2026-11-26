package com.saucedemo.tests.smoke;

import com.saucedemo.base.BaseTest;
import com.saucedemo.data.CatalogueItem;
import com.saucedemo.data.Users;
import com.saucedemo.pages.LoginPage;
import com.saucedemo.pages.ProductsPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.visible;

@Tag("smoke")
@Epic("Swag Labs")
@Feature("Login")
@Owner("123annick")
@DisplayName("Login")
class LoginTest extends BaseTest {

    @Test
    @Story("Valid login")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("A standard user who logs in sees the products page")
    void standardUserLoginShowsProductsPage() {
        // Arrange
        LoginPage loginPage = LoginPage.open();

        // Act
        ProductsPage productsPage = loginPage.loginAs(Users.STANDARD, Users.PASSWORD);

        // Assert
        productsPage.title().shouldHave(exactText("Products"));
        productsPage.productCards().shouldHave(size(CatalogueItem.count()));
    }

    /**
     * Equivalence partitioning: each row is one class of invalid input that the site
     * rejects in its own way (empty field, wrong pair, unknown user, locked account).
     */
    @ParameterizedTest(name = "{0}: user=''{1}'' password=''{2}''")
    @CsvFileSource(resources = "/testdata/invalid-logins.csv", numLinesToSkip = 1)
    @Story("Invalid login")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("An invalid login shows the matching error and stays on the login page")
    void invalidLoginShowsMatchingError(String partition, String username, String password, String expectedError) {
        LoginPage loginPage = LoginPage.open();

        LoginPage afterAttempt = loginPage.loginExpectingError(username, password);

        afterAttempt.errorMessage().shouldHave(exactText(expectedError));
        afterAttempt.loginButton().shouldBe(visible);
    }

    @Test
    @Story("Logout")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Logging out returns the user to the login page")
    void logoutReturnsToLoginPage() {
        ProductsPage productsPage = LoginPage.open().loginAs(Users.STANDARD, Users.PASSWORD);

        LoginPage loginPage = productsPage.header().logout();

        loginPage.loginButton().shouldBe(visible);
    }
}
