package com.saucedemo.tests.smoke;

import com.saucedemo.base.BaseTest;
import com.saucedemo.data.CatalogueItem;
import com.saucedemo.data.ProductCard;
import com.saucedemo.data.Users;
import com.saucedemo.pages.LoginPage;
import com.saucedemo.pages.ProductsPage;
import com.saucedemo.pages.ProductsPage.SortOption;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Stream;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.exist;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Tag("smoke")
@Epic("Swag Labs")
@Feature("Products page")
@Owner("123annick")
@DisplayName("Products page")
class ProductsTest extends BaseTest {

    private ProductsPage productsPage;

    @BeforeEach
    void logInAsStandardUser() {
        productsPage = LoginPage.open().loginAs(Users.STANDARD, Users.PASSWORD);
    }

    @Test
    @Story("Product list")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("The products page lists every catalogue product and starts with an empty cart")
    void productsPageListsWholeCatalogueWithEmptyCart() {
        productsPage.title().shouldHave(exactText("Products"));
        productsPage.productCards().shouldHave(size(CatalogueItem.count()));
        // Checked only after the title is shown, so "no badge" cannot pass before the page renders
        productsPage.header().cartBadge().shouldNot(exist);
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(CatalogueItem.class)
    @Story("Find a product")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Every catalogue product can be found by name with its correct price")
    void productCanBeFoundByNameWithCorrectPrice(CatalogueItem item) {
        productsPage.priceOf(item.displayName()).shouldHave(exactText(item.priceText()));
    }

    @Test
    @Story("Product list")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Each product shows its own image")
    void eachProductShowsItsOwnImage() {
        List<String> sources = productsPage.imageSources();

        assertEquals(CatalogueItem.count(), new HashSet<>(sources).size(),
                "Expected one distinct image per product, but got: " + sources);
    }

    /** Must be static: JUnit calls it before any test instance exists. */
    static Stream<Arguments> sortOptions() {
        Comparator<ProductCard> byName = Comparator.comparing(ProductCard::name);
        Comparator<ProductCard> byPrice = Comparator.comparing(ProductCard::price);
        return Stream.of(
                Arguments.of(SortOption.NAME_A_TO_Z, byName),
                Arguments.of(SortOption.NAME_Z_TO_A, byName.reversed()),
                Arguments.of(SortOption.PRICE_LOW_TO_HIGH, byPrice),
                Arguments.of(SortOption.PRICE_HIGH_TO_LOW, byPrice.reversed()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("sortOptions")
    @Story("Sort products")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Sorting shows the products in the chosen order")
    void sortingShowsProductsInChosenOrder(SortOption option, Comparator<ProductCard> expectedOrder) {
        List<ProductCard> shown = productsPage.sortBy(option).displayedProducts();

        List<ProductCard> expected = shown.stream().sorted(expectedOrder).toList();
        assertEquals(expected, shown, "Products are not in " + option + " order");
    }
}
