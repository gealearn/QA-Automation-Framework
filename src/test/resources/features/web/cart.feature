@web @cart
Feature: Demoblaze - Shopping Cart and Checkout
  Sebagai pembeli di Demoblaze
  Saya ingin menambahkan produk ke keranjang lalu menyelesaikan pesanan
  Sehingga saya dapat membeli produk yang saya pilih

  Background:
    Given the user is on the Demoblaze home page

  @positive @add-to-cart
  Scenario: Add a product to the cart
    When the user opens the product detail of "Samsung galaxy s6"
    And the user adds the product to the cart
    Then an alert should be shown with message "Product added"
    When the user opens the cart page
    Then the cart should contain "Samsung galaxy s6" with price "360"
    And the cart total should be "360"
    And the cart should contain 1 items

  @positive @remove-from-cart
  Scenario: Remove a product from the cart
    When the user opens the product detail of "Sony xperia z5"
    And the user adds the product to the cart
    And the user opens the cart page
    Then the cart should contain "Sony xperia z5" with price "320"
    When the user removes "Sony xperia z5" from the cart
    Then the cart should contain 0 items

  @positive @checkout
  Scenario: Place an order successfully
    When the user opens the product detail of "Nexus 6"
    And the user adds the product to the cart
    And the user opens the cart page
    And the user places the order with:
      | name       | Budi Santoso     |
      | country    | Indonesia        |
      | city       | Jakarta          |
      | creditCard | 4111111111111111 |
      | month      | 12               |
      | year       | 2026             |
    Then the purchase confirmation should be shown with title "Thank you for your purchase!"
    And the purchase confirmation should mention the amount "650"

  @negative @checkout
  Scenario: Reject checkout when the mandatory fields are empty
    When the user opens the product detail of "Samsung galaxy s6"
    And the user adds the product to the cart
    And the user opens the cart page
    And the user submits the order form without filling anything
    Then an alert should be shown with message "Please fill out Name and Creditcard."
