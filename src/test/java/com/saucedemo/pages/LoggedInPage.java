package com.saucedemo.pages;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Selenide.$;

/** Parent of every page shown after login: they all have the same title bar and header. */
public abstract class LoggedInPage extends BasePage {

    private final SelenideElement title = $("[data-test='title']");

    public SelenideElement title() {
        return title;
    }

    public Header header() {
        return new Header();
    }
}
