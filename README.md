# Selenide lab – UI Test Automation for Swag Labs

[![UI Tests (Selenide)](https://github.com/123annick/Selenide-lab/actions/workflows/ui-tests.yml/badge.svg)](https://github.com/123annick/Selenide-lab/actions/workflows/ui-tests.yml)

## 1. Introduction

What this repository is and what it proves.

This project tests the **[Swag Labs](https://www.saucedemo.com/)** demo shop automatically, through the
browser, the way a real user would. It checks login, finding products, product details, the cart and
checkout, on Chrome and Firefox, locally, in Docker and on every commit in GitHub Actions.

| Item | Detail | Meaning |
|---|---|---|
| Application under test | https://www.saucedemo.com/ | The website being tested |
| Test approach | Automated UI tests with the Page Object Model | Code that drives a real browser, organised one class per page |
| Suites | Smoke (26 runs), Regression (12 runs), Known defect (1 run) | Groups of tests for different purposes |
| Test plan | [TEST_PLAN.md](TEST_PLAN.md) | Scope, approach, coverage, criteria and risks |
| Defect log | [DEFECTS.md](DEFECTS.md) | Open defects found by the tests |
| Live test report | https://123annick.github.io/Selenide-lab/ | Allure report of the latest run on `main`, published by CI |

## 2. Tech stack

The tools and libraries the project is built with.

| Tool | Version | What it does here | Meaning |
|---|---|---|---|
| Java | 17 | Language of the tests | Same version in the pom, CI and Docker |
| Maven | 3.9 | Downloads libraries, compiles, runs the tests (`mvn test`) | The build tool |
| Selenide | 7.19.3 | Opens the browser, finds elements, clicks, types, waits and checks | A friendlier layer on top of Selenium WebDriver (4.54.0) |
| JUnit 5 | 5.14.4 | Finds and runs the tests, setup/teardown, parameterized tests, tags | The test framework |
| Allure | 2.35.6 | Turns results into an HTML report with steps and screenshots | The test report |
| SLF4J simple | 2.0.20 | Logging with levels and timestamps | Used instead of `System.out` |
| Docker / Compose | – | Runs the tests in containers against Selenium browser containers | Same environment on any machine |
| GitHub Actions | – | Runs the tests on every push and pull request | Continuous integration |

## 3. Prerequisites

What must be installed before running the tests.

| Tool | Check with | Needed for |
|---|---|---|
| Java JDK 17 | `java -version` | Every run |
| Maven 3.9+ | `mvn -version` | Every run |
| Google Chrome | – | Local runs (Selenium Manager downloads the matching driver automatically) |
| Mozilla Firefox | – | Only for running Firefox locally; not needed for Docker or CI, which provide their own Firefox |
| Docker Desktop | `docker --version` | Docker runs only |
| Git | `git --version` | Cloning the repository |

## 4. Getting started

```bash
git clone https://github.com/123annick/Selenide-lab.git
cd Selenide-lab
mvn test -Psmoke
```

The first run downloads the libraries and takes a few minutes. It should end with
`Tests run: 26, Failures: 0, Errors: 0` and `BUILD SUCCESS`.

## 5. Running the tests

| Command | What it runs | Expected result |
|---|---|---|
| `mvn test` | Smoke + regression, Chrome, visible browser | 38 tests pass |
| `mvn test -Psmoke` | Smoke suite: login, products, product details | 26 tests pass |
| `mvn test -Pregression` | Regression suite: cart and checkout | 12 tests pass |
| `mvn test -Pknown-defects` | Tests for open defects (see DEFECTS.md) | 1 test **fails on purpose** (SL-001) |
| `mvn test -Dselenide.browser=firefox` | Any of the above on Firefox | Same counts |
| `mvn test -Dselenide.headless=true` | Any of the above without a visible window | Same counts |
| `mvn clean test` | Deletes old results first, then runs | A report of this run only |

Profiles (`-Psmoke`) and `-D` settings can be combined, for example
`mvn test -Pregression -Dselenide.browser=firefox -Dselenide.headless=true`.

## 6. Configuration

Settings are read from outside the code, so the same tests run on a laptop, in Docker and in CI.

Every default lives in one file only: `src/test/resources/config.properties`. `TestConfig` reads each key in
this order (first found wins):

| Order | Source | Example | Meaning |
|---|---|---|---|
| 1 | JVM system property | `-Dselenide.browser=firefox` | Set on the command line for one run |
| 2 | Environment variable | `SELENIDE_BROWSER=firefox` | Set by Docker or CI (dots become `_`, upper case) |
| 3 | `config.properties` | `selenide.browser=chrome` | The default |

| Key | Default | Meaning |
|---|---|---|
| `selenide.baseUrl` | `https://www.saucedemo.com` | Website under test |
| `selenide.browser` | `chrome` | `chrome` or `firefox`. Anything else stops the run with a clear error |
| `selenide.headless` | `false` | `true` or `false`. Anything else is an error |
| `selenide.timeout` | `6000` | Milliseconds Selenide keeps retrying a check before failing. Must be a number |
| `selenide.pageLoadTimeout` | `30000` | Milliseconds allowed for a page to load |
| `selenide.browserSize` | `1920x1080` | Fixed window size, so the layout is the same everywhere |
| `selenide.remote` | *(empty)* | Empty = local browser. A URL = RemoteWebDriver on a Selenium grid |
| `screenshots.dir` | `target/screenshots` | Where failure screenshots are saved |

If the file is missing, a key is missing, a number is not a number or the browser is unsupported, the run
stops with a `ConfigurationException` that names the problem.

## 7. Reports and screenshots

How to read the results.

```bash
mvn allure:serve     # builds the report and opens it in your browser
mvn allure:report    # builds it into target/site/allure-maven-plugin/index.html
```

| Item | Where | Meaning |
|---|---|---|
| Raw results | `target/allure-results/` | JSON files written during the run; the report is built from them |
| HTML report | Opened by `allure:serve`; CI artifact `allure-report-*` | Suites, steps, severity, environment, failure categories |
| Published report | https://123annick.github.io/Selenide-lab/ | Smoke + regression on Chrome plus the known-defect group from the latest push to `main`, with trend history |
| Failure screenshot | `target/screenshots/` and attached to the failed test in Allure | Taken by `ScreenshotOnFailureExtension.handleTestExecutionException`, before `@AfterEach` closes the browser |
| Failure categories | `src/test/allure/categories.json` | *Known defects*, *Product defects*, *Test or environment errors* |
| Plain results | `target/surefire-reports/*.txt` | One summary per test class |

`target` is never committed (`.gitignore`). Results pile up between runs, so use `mvn clean test` for a
report of one run.

## 8. Running in Docker

The tests run in their own container and talk to pinned Selenium browser containers.

```bash
docker compose up --build --abort-on-container-exit --exit-code-from tests
docker compose down
```

| Service | Image | Role |
|---|---|---|
| `chrome` | `selenium/standalone-chrome:4.54.0-20261124` | Chrome in a container, pinned to Selenium 4.54.0 (the version Selenide 7.19.3 uses) |
| `firefox` | `selenium/standalone-firefox:4.54.0-20261124` | Firefox in a container |
| `tests` | Built from `Dockerfile` (Java 17 + Maven + tests) | Runs `mvn test` once both browsers report ready |

- The tests reach a browser by its service name, `http://chrome:4444`, through RemoteWebDriver.
- No ports are published to your computer, so the run cannot clash with other programs or containers.
- Reports and screenshots come back to your `target` folder through a volume.
- `--exit-code-from tests` makes the command succeed or fail with the tests.

Options: a suite with `SUITE=smoke`, a browser with `BROWSER=firefox`.
In PowerShell, set them first: `$env:SUITE="smoke"`, then run the same command.

## 9. Continuous integration

`.github/workflows/ui-tests.yml` runs on every push, every pull request and on demand.

| Job | What it does | Meaning |
|---|---|---|
| `test` | Smoke and regression × Chrome and Firefox, headless (4 parallel runs); uploads the Allure report, plus screenshots when something fails | The quality gate |
| `known-defects` | Runs the known-defect group with `continue-on-error` | Open defects are visible but do not turn the pipeline red |
| `docker` | Runs the suite through Docker Compose | Proves the container run works on a clean machine |
| `publish-report` | After each push to `main` (even when tests fail), builds one Allure report from the Chrome jobs and the known-defect job, keeps the history for the Trend panel, and publishes it to GitHub Pages | One link to the latest real results |
| `notify` | Runs last with `if: always()`; writes PASSED/FAILED in the run summary and posts to Slack if the `SLACK_WEBHOOK_URL` secret exists | Tells the team the result, especially when it failed |

The latest report is published at https://123annick.github.io/Selenide-lab/; per-job reports are under **Artifacts** on each run: https://github.com/123annick/Selenide-lab/actions.
The workflow has `contents: read` permission; only the `publish-report` job may also write to GitHub Pages, and the Slack webhook is stored as a repository secret,
never in the code.

## 10. Project structure

```
Selenide-lab/
├── pom.xml                       Libraries, versions, test runner, profiles, Allure plugin
├── Dockerfile                    Test image: Java 17 + Maven + tests
├── docker-compose.yml            Tests + Chrome + Firefox containers
├── .github/workflows/ui-tests.yml  CI pipeline
├── TEST_PLAN.md · DEFECTS.md · README.md
└── src/test/
    ├── java/com/saucedemo/
    │   ├── config/        TestConfig (reads settings), SelenideSetup (applies them), ConfigurationException
    │   ├── extensions/    ScreenshotOnFailureExtension, AllureEnvironmentExtension
    │   ├── base/          BaseTest – fresh browser per test, closed in @AfterEach
    │   ├── pages/         BasePage, LoggedInPage, Header, LoginPage, ProductsPage, ProductDetailsPage,
    │   │                  CartPage, CheckoutInfoPage, CheckoutOverviewPage, CheckoutCompletePage
    │   ├── data/          CatalogueItem (enum), ProductCard and Customer (records), Users
    │   ├── utils/         Money – "$29.99" to BigDecimal
    │   └── tests/
    │       ├── smoke/         LoginTest, ProductsTest, ProductDetailsTest
    │       ├── regression/    CartTest, CheckoutTest
    │       └── knowndefects/  ProblemUserImagesTest
    ├── resources/         config.properties, simplelogger.properties, testdata/*.csv
    └── allure/            categories.json
```

## 11. Design decisions

Each choice and the reason for it.

| Decision | Reason |
|---|---|
| JUnit 5 | Parameterized tests (`@CsvFileSource`, `@MethodSource`, `@EnumSource`), extensions for screenshots, tags for suites, wide tool support |
| Fresh browser per test (`closeWebDriver()` in `@AfterEach`) | No login, cookie or cart leaks between tests; any order works. The cost is speed |
| Selenide waits only: no implicit wait, no `Thread.sleep` | Every `should…`, `click` and `setValue` retries until its condition is true, then continues at once |
| Page objects hold no assertions | Pages return elements, values and the next page; tests decide what is correct. Waits for a page's *ready marker* are synchronisation, not test checks |
| Return types carry the flow | `loginAs` returns `ProductsPage` (success moves on); `loginExpectingError` returns `LoginPage` (failure stays) |
| `data-test` attributes and ids, no XPath | Swag Labs provides test ids, the most stable choice. `closest("[data-test=inventory-item]")` walks up to a product card without hand-written XPath |
| Exact text assertions | `exactText(...)`, not `text(...)`, so a partly wrong message cannot pass |
| Absence checked only after a positive signal | The empty-cart badge is checked only after the page title or confirmation is shown |
| Soft assertions with `assertAll` | Product details and order totals report every wrong field at once |
| Known defects in their own group | An open defect does not hide new failures |
| Chrome password-manager preferences, no `--no-sandbox` | Swag Labs' demo password triggers Chrome's breach warning; the Selenium container and CI runner need no sandbox flag |
| Versions pinned | A surprise upgrade cannot break a passing suite |

## 12. Test design

| Technique | Where | Meaning |
|---|---|---|
| Equivalence partitioning | `invalid-logins.csv`: empty username, empty password, wrong password, unknown user, locked account | One test per group of inputs the site treats the same way |
| Boundary values | Cart badge: 0 (`ProductsTest`), 1 and all 6 products (`CartTest`) | Testing at the edges, where bugs hide |
| State transition | Cart: empty → one item → empty; order: cart → checkout → complete → empty cart | Testing the moves between states |
| Positive and negative | Valid login and checkout vs invalid logins and missing checkout fields | Valid input works; invalid input is rejected with the right message |

Swag Labs has no search box, so "product search" is tested as finding each product by its exact name, with its
price (`ProductsTest.productCanBeFoundByNameWithCorrectPrice`), plus sorting.

## 13. Troubleshooting

| Problem | Fix |
|---|---|
| `mvn` is not recognized | Maven is not on your PATH. Add its `bin` folder, then reopen the terminal |
| `InvalidSelectorException … ancestor::*[@data-test=''…'']` | A `closest(...)` value was written with quotes. Write `closest("[data-test=inventory-item]")`; Selenide adds the quotes |
| `ElementNotFound … Timeout 6 s` | The site was slow or a locator changed. Re-run, or raise `-Dselenide.timeout=10000` |
| `Unsupported browser` / `must be a whole number` | A `-D` setting or environment variable has an invalid value; the message names the key |
| Red stack trace mentioning "BiDi connection" | A harmless warning from Selenium 4.54; check the `Tests run:` line for the real result |
| Docker: `port is already allocated` | Another container holds the port. `docker ps`, then `docker stop <name>`. This project publishes no ports |
| Allure shows more tests than you ran | Old results remain in `target`. Run `mvn clean test` |

## 14. Related documents

- [TEST_PLAN.md](TEST_PLAN.md) – scope, coverage, approach, roles and communication, environment, schedule, criteria, defect management
- [DEFECTS.md](DEFECTS.md) – open defects found by the suite
