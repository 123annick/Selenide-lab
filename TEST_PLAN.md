# Test Plan – Swag Labs UI Test Automation

## 1. Introduction

What is being tested and why this document exists. A test plan is the "game plan" for testing: what we test,
how, who does it, when, and when we stop.

This plan describes how the Swag Labs web shop will be tested with automated UI tests written in Selenide, so
that the login, product, cart and checkout features work as a shopper expects and invalid input is rejected
with the right message. The automated tests, test data, defect log and reports will be produced during the
test cycle and kept in the project repository.

| Item | Detail | Meaning |
|---|---|---|
| Purpose | Describe the scope, approach, resources, schedule and exit rules for automated UI testing of Swag Labs | Why we are testing |
| Application under test (AUT) | Swag Labs – https://www.saucedemo.com/ (public demo web shop; login state is kept in a cookie and the cart in the browser) | The website being tested |
| Source of requirements | Lab brief "Project: UI Test Automation Using Selenide": user login, product search, product details page, cart functionality and checkout; smoke and regression suites | Where the rules we test against come from |
| Repository | https://github.com/123annick/Selenide-lab | Where the tests, data and evidence will be kept |

## 2. Test Objectives

The goals of testing – what we want to prove works.

| Objective | Detail | Meaning |
|---|---|---|
| Functional | Confirm a user can log in and out, see the product list, find a product, open its details, add and remove cart items, and complete a checkout | Does each feature do what it should? |
| Validation | Confirm invalid logins and incomplete checkout forms are rejected with the correct message | Does the app reject wrong input? |
| Data correctness | Confirm product prices are shown correctly and the checkout overview shows the correct item total, tax and total | Are the numbers right? |
| Compatibility | Confirm the core flows work on Chrome and Firefox, with and without a visible browser window | Does it work in different browsers? |
| Automation | Build a maintainable Selenide framework (Page Object Model, data-driven tests, automatic waits), run it in Docker and on every commit in a CI pipeline, and publish an Allure report with screenshots on failure | Can the checks be repeated quickly and reliably? |
| Business goal | Give confidence that a shopper can buy products and is charged correctly, and give clear information to decide on release | Why this matters to the shop |

## 3. Scope

The boundary of testing – what we WILL test (in scope) and what we will NOT test (out of scope).

**In scope**

- Login and logout: valid login, invalid and incomplete login details, locked account
- Products page: product list, finding a product by name, prices, product images, sorting
- Product details page: name, price, description and image; adding to the cart
- Cart: adding and removing products, cart count, cart contents
- Checkout: required customer details, order overview totals, order confirmation
- Compatibility: Chrome and Firefox
- Test automation of the smoke and regression suites, execution in Docker, CI pipeline and Allure reporting

**Out of scope**

- Performance, load and stress testing
- Security and penetration testing
- API and back-end testing
- Browsers other than Chrome and Firefox, and mobile devices
- Manual test execution

Reason: these are not required by the lab brief, or need tools, access or time beyond this test cycle.

## 4. Test Coverage

The parts of the application that will be tested, taken from the scenarios in the lab brief.

| Suite | Area of the app | What will be covered |
|---|---|---|
| Smoke | Login | Logging in with valid details, rejecting invalid or missing details, locked account, logging out |
| Smoke | Products page | Showing all products, finding a product by name with its price, product images, sorting by name and price |
| Smoke | Product details | Showing the correct product information and adding the product to the cart |
| Regression | Cart | Adding and removing products, the cart count, the cart contents, keeping the cart while shopping |
| Regression | Checkout | Required customer details, order overview totals (item total, tax, total), finishing the order, empty cart afterwards |

Coverage will be tracked during test design: every scenario in the lab brief will be covered by at least one
automated test.

## 5. Test Approach / Strategy

HOW we will test – the levels, kinds of tests and methods used.

| Area | Approach | Meaning |
|---|---|---|
| Test levels | System testing of the whole web shop through its user interface | How big a piece is tested at once. System testing means testing the whole website together |
| Test types | Functional (positive and negative), input validation, data correctness (prices and totals), compatibility, automated regression | The kinds of checks: does it work, does it reject bad input, are the numbers right |
| Techniques | Black-box requirement-based testing (at least one test per scenario); equivalence partitioning for login input (empty fields, wrong password, unknown user, locked account); boundary values for the cart size (empty, one product, every product); state transition for the cart and the order (empty cart → items added → order placed → empty cart) | Equivalence partitioning: one test per group of similar inputs. Boundary values: testing at the edges, where bugs hide |
| Automation | Java, Maven, Selenide (built on Selenium WebDriver) and JUnit 5. Page Object Model: one class per page with locators and actions; tests contain the steps and assertions. Selenide's automatic waits only – no fixed sleeps. A fresh browser per test so tests do not depend on each other. Data-driven tests read their inputs from data files | A program repeats the checks quickly; POM keeps the code easy to maintain when the pages change |
| Assertions | Exact expected values; hard assertions stop a test at the first failure, soft assertions report several checks together where every difference matters | A test that cannot pass on the wrong page |
| Test suites | Smoke (login, products, product details – a quick check of the core flows), Regression (cart and checkout – the CI quality gate), Known defect (tests for open defects, run separately) | Groups of tests run for different purposes |
| Configuration | Website address, browser, headless mode and timeouts kept in one configuration file and overridable from outside the code | The same tests run on a laptop, in Docker and in CI |
| Containers and CI | Automated tests run in a Docker container against Selenium browser containers. A CI pipeline runs the suites on every change and on demand, then publishes the Allure report and notifies the team | The same environment everywhere, and results on every change |
| Reporting | Allure: steps per test, screenshot on failure, severity, grouping by feature, failure categories | Clear results for engineers and non-technical readers |

### Risk analysis

Which problems in the shop would hurt users most, so we know what to test first and most carefully. Each
risk is rated by how much harm it would do if it reached real shoppers.

| Risk level | What could go wrong in the shop | Why it matters | How testing responds |
|---|---|---|---|
| High | The order total or tax is wrong at checkout; a user cannot log in or cannot finish an order | Customers are charged the wrong amount or cannot buy at all | Tested first and in most detail; part of the regression suite that runs on every change |
| Medium | A product shows the wrong price or details; the cart count does not match what is in the cart | Customers are confused and may buy the wrong thing, but can still notice and correct it | Covered by smoke and regression tests |
| Low | A message is worded badly or a picture is wrong | Looks unprofessional, but no money or order is affected | Checked where a test already visits the page |

### Project risks and mitigations

| Risk | Mitigation |
|---|---|
| The public demo site is slow or unavailable | Automatic waits with a configurable timeout; re-run once before logging a defect |
| Pages change and break locators | All locators kept in page objects, using stable test attributes |
| Browser pop-ups or updates make tests unstable | Browser settings in one place; tool and browser container versions pinned |
| Open defects make every CI run fail and hide new failures | Tests for open defects are grouped separately and linked to their defect |
| Limited time to cover framework, containers and CI | Risk-based order: login and checkout first; reuse page objects and test data |

## 6. Resources & Roles

WHO does what in the testing team.

| Role | Responsibilities | Meaning |
|---|---|---|
| Test lead | Planning, estimation, monitoring, reporting; reviews this plan | Plans and organises the testing |
| QA automation engineer | Test design, automation framework, automated tests, Docker, CI pipeline, Allure report, defect logging and retesting | Builds and runs the automated checks |
| Development team | Fixes defects and triages them with QA | Builds the app and fixes bugs |
| Product owner | Reviews scope, prioritises defects, accepts the final report | Decides what the app must do and accepts the result |

### Communication

How the team will share progress, results and problems.

| Channel | Used for | Meaning |
|---|---|---|
| Slack | Day-to-day updates and questions; automatic pass/fail messages from the CI pipeline after every run; raising a blocking issue or a paused test run | Fast, informal messages for the team |
| Email | Sending this plan for review and approval; status at the end of each sprint; notice when testing is paused or resumed; the final test summary report | A formal record for decisions and approvals |

## 7. Test Environment & Test Data

WHERE testing happens – the computer, browser, website and example data used.

| Item | Detail | Meaning |
|---|---|---|
| Hardware / OS | Windows laptop for local runs; Linux runners for the CI pipeline; Linux containers in Docker | The computer and its operating system |
| Java and build | Java 17 and Maven, the same version locally, in CI and in Docker | The tools that compile and run the tests |
| Browsers | Google Chrome and Mozilla Firefox, latest stable, locally and in CI; Selenium Chrome and Firefox containers in Docker | The programs used to open the website |
| Network / URL | Public internet; https://www.saucedemo.com/ | The internet connection and web address |
| Test data | The demo user accounts shown on the login page; the expected product catalogue with prices; valid and invalid login details; valid and incomplete checkout details. The full data per test is defined during test design | The example information typed into the website |
| Data reset | Every test starts a new browser session, so no login or cart carries over | Tests do not affect each other |

## 8. Tools

The software used to organise and carry out the testing.

- Automation: Java 17, Maven, Selenide (on Selenium WebDriver), JUnit 5, test data files
- Reporting: Allure Report
- Containers and CI: Docker, Docker Compose, Selenium browser images, GitHub Actions
- Defect log: a defect file kept in the repository
- Communication: Slack and email
- Supporting tools: code editor, Git and GitHub, browser developer tools, screenshots for evidence

## 9. Schedule & Estimation (Sprints)

WHEN each activity happens and how long it should take. Estimation is a careful guess of the time needed;
a sprint is a short, fixed block of work time (here, one week).

Testing is planned in three one-week sprints, starting once this plan is approved. Work is sized in story
points (1 = very small, 8 = large).

| Sprint | Sprint goal | Work in the sprint | Story points |
|---|---|---|---|
| Sprint 1 | Build the framework and smoke suite | Project set-up and configuration, browser lifecycle and failure screenshots, report set-up, test data, page objects, smoke tests for login, products and product details | 13 |
| Sprint 2 | Regression suite and defects | Cart and checkout regression tests, boundary and negative cases, defect logging with evidence, local reports | 8 |
| Sprint 3 | Containers, CI and reporting | Docker set-up, CI pipeline with reports and notifications, stabilising tests, retesting fixed defects, test summary report | 8 |
| **Total** | | | **29** |

Estimation method: each piece of work is sized in story points relative to the others. Sprint 1 is the
largest because everything else builds on the framework. Containers and CI include set-up and
stabilisation, and retesting depends on when fixes are delivered, so Sprint 3 can move.

## 10. Entry, Pause & Exit Criteria

The rules for when testing can START, when it should PAUSE and RESUME, and when it is FINISHED.

**Entry criteria – testing can start when:**

- This test plan is approved
- The lab brief scenarios are available and understood
- The application URL is reachable
- The tools are installed: Java 17, Maven, Chrome, Firefox and Docker

**Pause testing when:** the site is down, or a blocking problem stops a whole area (for example, nobody can
log in, so every test fails at its first step). The team is told on Slack.

**Resume testing when:** the site is back, or the blocking problem is solved and the smoke suite passes again.
The team is told on Slack.

**Exit criteria – testing is complete when:**

- All smoke and regression tests pass locally, in Docker and in the CI pipeline on Chrome and Firefox
- Every area in section 4 is covered by at least one automated test
- Every failing test is either fixed or logged as a defect and moved to the known-defect group
- No Critical or High severity defect is open without a decision from the product owner
- The Allure report is published and the test summary report is shared by email

## 11. Defect Management

How bugs are recorded, followed up and closed. A defect (bug) is something that does not work as it should.

Bug life cycle – the stages a bug goes through:

1. **New** – a test fails; it is re-run once to rule out an environment problem, then logged with steps, test data, expected and actual result, severity, priority, environment and evidence
2. **Assigned** – the defect is confirmed and given to a developer
3. **In Progress / Fixed** – the developer works on it and fixes it
4. **Retest** – the tester runs the automated test again
5. **Closed** – the fix works; or **Reopened** if it does not

While a defect is open, its test is kept in a separate known-defect group and linked to the defect, so it is
visible in the report without hiding new failures in the pipeline.

| Severity – how BAD the problem is | Meaning |
|---|---|
| Critical | Wrong charge or a broken purchase with no workaround |
| High | A main feature is missing or broken (login, cart, checkout) |
| Medium | A rule is broken or the wrong information is shown, but a workaround exists |
| Low | Cosmetic or wording issue; no money involved |

| Priority – how SOON it should be fixed | Meaning |
|---|---|
| Highest | Fix immediately |
| High | Fix before release |
| Medium | Fix in the next release |
| Low | Fix when possible |

## 12. Deliverables, Monitoring & Approvals

The documents produced, how progress is checked, and who signs the plan off.

| When | Deliverable |
|---|---|
| Before testing | Test plan (this document) |
| During testing | Automation source code, page objects, test data files, Docker files and CI pipeline; defect log with evidence screenshots |
| After testing | Published Allure report; README explaining how to set up and run the tests; test summary report |

**Monitoring & control** – checking progress against the plan and fixing course when it goes off track.
The CI pipeline runs on every change and posts its result to Slack; the Allure report shows passed, failed and
broken tests per feature. Progress is compared with the sprint plan at the end of each sprint and shared by email; if testing falls
behind, the high-risk areas (login and checkout) are done first or the plan is adjusted with the product
owner.

**Approvals**

| Role | Signature | Date |
|---|---|---|
| Prepared by: QA Engineer | | |
| Reviewed by: Test Lead | | |
| Approved by: Product Owner | | |

## 13. Glossary

Short meanings of the testing words used in this plan.

| Term | Meaning |
|---|---|
| Allure report | An HTML test report showing results, steps, screenshots and categories |
| Assertion | A check that compares the actual result with the expected result |
| Black-box testing | Testing like a user, without looking inside the application's code |
| Boundary value | A value at the edge of what is allowed, e.g. an empty cart or a cart with every product |
| CI (Continuous Integration) | Running the tests automatically every time code is changed |
| Data-driven test | One test that runs once for each row of data |
| Defect / Bug | Something that does not work the way it should |
| Docker container | A small, isolated package that runs software the same way on any computer |
| Entry / Exit criteria | Conditions to start testing / rules that say testing is finished |
| Equivalence partitioning | Grouping similar inputs and testing one from each group |
| Headless browser | A browser that runs without a visible window, used on servers and in containers |
| JUnit 5 | The test framework that finds, runs and reports the tests |
| Known defect | An open defect whose test is kept in its own group until it is fixed |
| Page Object Model (POM) | A design where each page has one class holding its locators and actions |
| Regression testing | Re-running tests after a change to make sure nothing else broke |
| Selenide | A Java library built on Selenium WebDriver with a shorter API and automatic waits |
| Severity / Priority | How bad a bug is / how soon it should be fixed |
| Smoke test | A quick check that the most important functions work before deeper testing |
| Sprint | A short, fixed block of work time with a clear goal |
| Soft assertion | Several checks that all run and are reported together, even if one fails |
| Test case / Test data | A check with its expected result / the example values used in it |
