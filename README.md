# SauceDemo – Selenium E2E Automation

[![Selenium E2E Tests](https://github.com/sharon-web/saucedemo-selenium-automation/actions/workflows/selenium.yml/badge.svg)](https://github.com/sharon-web/saucedemo-selenium-automation/actions/workflows/selenium.yml)
[![Live Test Report](https://img.shields.io/badge/Live%20Test%20Report-View%20on%20GitHub%20Pages-2ea44f)](https://sharon-web.github.io/saucedemo-selenium-automation/)

End-to-end UI test automation for [SauceDemo](https://www.saucedemo.com), built with **Selenium WebDriver 4**, **Java 21**, **TestNG** and **Maven**. It uses the **Page Object Model**, runs tests in parallel on **Chrome and Firefox**, and publishes **Allure** reports through **GitHub Actions** CI.

> Companion projects using the same application:
> [saucedemo-cypress-automation](https://github.com/sharon-web/saucedemo-cypress-automation) (Cypress) ·
> [saucedemo-playwright-automation](https://github.com/sharon-web/saucedemo-playwright-automation) (Playwright, full purchase flow)

## Scope

| Area | User | Scenarios |
|---|---|---|
| **Sign In** | `standard_user` | Successful sign-in lands on the Products page · Sign-out returns to the login page |
| **Sign In** | `locked_out_user` | Locked-out error is shown · Both input fields are flagged invalid · The error can be dismissed · Opening `/inventory.html` directly is blocked |
| **Sign In** | negative (data-driven) | Invalid credentials · Username required · Password required |
| **Products Page** | `standard_user` | All 6 products show name/description/price/image · Sort A→Z (default), Z→A, price low→high, high→low · Cart badge updates on add/remove · Product details page matches the listing · Add/remove from the details page · Back to products |

**19 tests** per browser, run on Chrome and Firefox.

## Tech Stack

| | |
|---|---|
| Language | Java 21 |
| Browser automation | Selenium WebDriver 4 (Selenium Manager resolves drivers automatically) |
| Test runner | TestNG: parallel methods, DataProviders |
| Build | Maven (wrapper included, so no Maven install is needed) |
| Reporting | Allure: steps, severity, features/stories, screenshots on failure |
| CI/CD | GitHub Actions: Chrome + Firefox matrix, Allure report deployed to GitHub Pages |

## Project Structure

```
├── .github/workflows/selenium.yml     # CI: browser matrix → Allure reports → GitHub Pages
├── report-site/index.html             # Landing page linking the Chrome & Firefox reports
├── src/test/java/com/saucedemo/
│   ├── config/Config.java             # Base URL, browser, headless, timeout (overridable)
│   ├── driver/DriverFactory.java      # Thread-safe WebDriver per test (ThreadLocal)
│   ├── data/TestData.java             # Users and expected messages
│   ├── pages/                         # Page Object Model
│   │   ├── BasePage.java              # Explicit-wait helpers
│   │   ├── LoginPage.java
│   │   ├── InventoryPage.java
│   │   └── ProductDetailsPage.java
│   └── tests/
│       ├── BaseTest.java              # Browser setup/teardown + screenshot on failure
│       ├── LoginTest.java             # Sign-in tests
│       └── ProductsTest.java          # Products page tests
├── src/test/resources/allure.properties
├── testng.xml                         # Suite definition (parallel="methods")
├── pom.xml
└── mvnw / mvnw.cmd                    # Maven wrapper
```

## Design Decisions

- **Page Object Model:** locators and page actions live in `pages/`. Navigation methods return the next page object (for example `login → InventoryPage`), so tests read like user journeys.
- **Thread-safe parallel runs:** each test gets its own browser through a `ThreadLocal` WebDriver. Page objects are created per call, so no state is shared between parallel threads.
- **Explicit waits only:** `BasePage` wraps `WebDriverWait` conditions. There are no `Thread.sleep` calls or implicit waits.
- **Stable selectors:** tests target the app's `data-test` attributes.
- **Data-driven negatives:** TestNG `@DataProvider` covers the invalid sign-in cases.
- **Rich reporting:** Allure `@Step`, `@Feature`, `@Story` and `@Severity` annotations, with a browser parameter and a screenshot attached automatically on failure.
- **Fail fast on setup:** the Maven Enforcer plugin checks for Java 21 and gives a clear message if it's missing.

## Getting Started

**Prerequisites:** JDK 21+ (with `JAVA_HOME` pointing to it) and Chrome and/or Firefox installed.

```bash
git clone https://github.com/sharon-web/saucedemo-selenium-automation.git
cd saucedemo-selenium-automation
```

| Command (use `mvnw.cmd` on Windows) | Description |
|---|---|
| `./mvnw test` | Run all tests in headless Chrome |
| `./mvnw test -Dbrowser=firefox` | Run in Firefox |
| `./mvnw test -Dheadless=false` | Watch the tests run in a visible browser |
| `./mvnw test -Dtest=LoginTest` | Run a single test class |

## Test Reports

- **Live report:** [**View the latest test reports**](https://sharon-web.github.io/saucedemo-selenium-automation/) (Chrome and Firefox), published to GitHub Pages after every CI run on `main`.
- **Locally:** after running the tests, run `npx allure-commandline serve target/allure-results` (requires Node.js).
- **CI artifact:** each run on the [Actions tab](https://github.com/sharon-web/saucedemo-selenium-automation/actions) also includes a downloadable **allure-report**.

## Author

**Sharon Ogboli** – QA Automation Engineer
