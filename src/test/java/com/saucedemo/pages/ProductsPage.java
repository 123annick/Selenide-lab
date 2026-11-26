package com.saucedemo.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import com.saucedemo.data.ProductCard;
import com.saucedemo.utils.Money;
import io.qameta.allure.Step;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

/** The inventory page ("Products") shown after login. */
public class ProductsPage extends LoggedInPage {

    public enum SortOption {
        NAME_A_TO_Z("az", "Name (A to Z)"),
        NAME_Z_TO_A("za", "Name (Z to A)"),
        PRICE_LOW_TO_HIGH("lohi", "Price (low to high)"),
        PRICE_HIGH_TO_LOW("hilo", "Price (high to low)");

        private final String value;
        private final String label;

        SortOption(String value, String label) {
            this.value = value;
            this.label = label;
        }
    }

    private final SelenideElement inventoryList = $("[data-test='inventory-list']");
    private final SelenideElement sortDropdown = $("[data-test='product-sort-container']");
    private final SelenideElement activeSortLabel = $("[data-test='active-option']");
    private final ElementsCollection productCards = $$("[data-test='inventory-item']");
    private final ElementsCollection productNames = $$("[data-test='inventory-item-name']");
    private final ElementsCollection productPrices = $$("[data-test='inventory-item-price']");
    private final ElementsCollection productImages = $$("[data-test='inventory-item'] img");

    static ProductsPage loaded() {
        return waitUntilReady(new ProductsPage());
    }

    @Override
    protected SelenideElement readyMarker() {
        return inventoryList;
    }

    public ElementsCollection productCards() {
        return productCards;
    }

    /** "Search" on Swag Labs = finding a product card by its exact name (the site has no search box). */
    public SelenideElement productCard(String name) {
        // closest() walks up to the parent card. Write the value WITHOUT quotes: Selenide adds them
        // when it turns this into the XPath ancestor::*[@data-test='inventory-item'][1]
        return productNames.findBy(exactText(name)).closest("[data-test=inventory-item]");
    }

    public SelenideElement cartButtonOf(String name) {
        return productCard(name).$("button");
    }

    public SelenideElement priceOf(String name) {
        return productCard(name).$("[data-test='inventory-item-price']");
    }

    @Step("Add '{name}' to the cart")
    public ProductsPage addToCart(String name) {
        cartButtonOf(name).click();
        // Positive signal that the click was handled before the next action
        cartButtonOf(name).shouldHave(exactText("Remove"));
        return this;
    }

    @Step("Remove '{name}' from the cart")
    public ProductsPage removeFromCart(String name) {
        cartButtonOf(name).click();
        cartButtonOf(name).shouldHave(exactText("Add to cart"));
        return this;
    }

    @Step("Open the details of '{name}'")
    public ProductDetailsPage openProduct(String name) {
        productNames.findBy(exactText(name)).click();
        return ProductDetailsPage.loaded();
    }

    @Step("Sort products by {option}")
    public ProductsPage sortBy(SortOption option) {
        sortDropdown.selectOptionByValue(option.value);
        // Wait until the page shows the new sort before anyone reads the list
        activeSortLabel.shouldHave(exactText(option.label));
        return this;
    }

    /** The products in the order they are shown, read from the page. */
    public List<ProductCard> displayedProducts() {
        List<String> names = productNames.texts();
        List<String> prices = productPrices.texts();
        return IntStream.range(0, names.size())
                .mapToObj(i -> new ProductCard(names.get(i), Money.parse(prices.get(i))))
                .toList();
    }

    public List<String> imageSources() {
        List<String> sources = new ArrayList<>();
        for (SelenideElement image : productImages.asFixedIterable()) {
            sources.add(image.getAttribute("src"));
        }
        return sources;
    }
}