# Automation Task

Automated test suite for [Swag Labs](https://www.saucedemo.com/), built with Selenium
WebDriver and TestNG using the Page Object Model (POM) design pattern and a data-driven
testing approach (JSON). Covers login, inventory, and cart/checkout functionality.

## Tech Stack

- Java 11
- Selenium WebDriver 4
- TestNG
- WebDriverManager (automatic driver management)
- org.json (test data parsing)
- Maven

## Project Structure

```
Automation-Task/
├── pom.xml
├── testng.xml
├── testData/
│   └── testData.json
└── src/
    ├── main/java/
    │   ├── pages/
    │   │   ├── LoginPage.java
    │   │   ├── InventoryPage.java
    │   │   ├── CartPage.java
    │   │   └── CheckoutPage.java
    │   └── utils/
    │       └── DataDriven.java
    └── test/java/
        ├── base/
        │   └── BaseTest.java
        ├── login/
        │   └── LoginTest.java
        ├── inventory/
        │   └── InventoryTest.java
        └── cart/
            └── CartTest.java
```

## Setup

**Prerequisites**
- Java 11 or higher
- Maven 3.6 or higher
- Google Chrome

**Install dependencies**

```bash
mvn clean install
```

## Running the Tests

Run the full suite:

```bash
mvn clean test
```

Run a single test class:

```bash
mvn -Dtest=cart.CartTest test
```

Run headless (e.g. in CI), by uncommenting the following line in `BaseTest.java`:

```java
options.addArguments("--headless=new");
```

## Test Data

Login credentials and the cart product list are stored in `testData/testData.json` and
loaded via `DataDriven.jsonReader()`.

```json
{
  "validUser": { "username": "standard_user", "password": "secret_sauce" },
  "invalidUser": { "username": "invalid_user", "password": "wrong_password" },
  "cartProducts": ["Sauce Labs Backpack", "Sauce Labs Bolt T-Shirt", "Sauce Labs Onesie"]
}
```

## Test Coverage

**Login**
- Successful login with valid credentials
- Login failure with invalid credentials
- Login failure with a missing password

**Inventory**
- Page title, cart icon, and product count validation after login

**Cart**
- Social media link validation (LinkedIn, Facebook, X)
- Empty cart on fresh login
- Adding products from JSON and verifying order
- Removing a product and verifying button state
- Cart total price matches the sum of individual product prices at checkout
- Checkout behavior with an empty cart
- Cart state after logout/login

## Known Assumptions

Two scenarios depend on saucedemo.com's runtime behavior rather than a documented spec.
They are implemented based on the site's commonly observed behavior; verify against the
live site before relying on these results:

| Test | Assumption |
|---|---|
| `testCheckoutWithEmptyCart` | Checkout is not blocked with an empty cart; it loads `checkout-step-one.html` with no error. |
| `testCartStateAfterLogoutLogin` | Cart contents are not cleared on logout and persist after logging back in with the same user. |

If actual behavior differs, update the corresponding assertion in `CartTest.java`.
`CheckoutPage` already exposes `isErrorDisplayed()` / `getErrorMessage()` for handling an
error-on-empty-cart case if needed.

## Design Notes

- Locators use stable attributes (`id`, `data-test`, class names) matching the saucedemo DOM.
- `InventoryPage` and `CartPage` locate products by visible name, so cart-related methods
  work for any product without hardcoded indices.
- Social link clicks open a new browser tab; `InventoryPage` handles switching to it, reading
  the URL, and returning focus to the main window.
