package com.saucedemo.pages;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Condition.visible;

/**
 * Shared synchronisation for every page. Each page names one element that only appears
 * once it is ready, and every navigation waits for it before returning the page object.
 * That keeps the next action from racing the page load.
 */
public abstract class BasePage {

    /** An element that is visible only when this page has finished loading. */
    protected abstract SelenideElement readyMarker();

    /** Waits for the page's ready marker, then returns the page. Synchronisation, not a test assertion. */
    protected static <P extends BasePage> P waitUntilReady(P page) {
        page.readyMarker().shouldBe(visible);
        return page;
    }
}
