@web @product
Feature: Demoblaze - Product Catalog
  Sebagai pengunjung toko online Demoblaze
  Saya ingin menelusuri produk berdasarkan kategori dan melihat detailnya
  Sehingga saya dapat memilih produk yang ingin dibeli

  Background:
    Given the user is on the Demoblaze home page

  @positive @category
  Scenario: Filter the catalog by the Laptops category
    When the user selects the "Laptops" category
    Then the product list should contain 6 products
    And the product list should contain:
      | Sony vaio i5 |
      | MacBook air  |
      | MacBook Pro  |
    And the product list should not contain "Samsung galaxy s6"

  @positive @category
  Scenario: Filter the catalog by the Monitors category
    When the user selects the "Monitors" category
    Then the product list should contain 2 products
    And the product list should contain:
      | Apple monitor 24 |
      | ASUS Full HD     |

  @positive @product-detail
  Scenario Outline: Open the detail page of <product>
    When the user opens the product detail of "<product>"
    Then the product detail should show the name "<product>" and price "<price>"
    And the product description should be visible

    Examples:
      | product           | price |
      | Samsung galaxy s6 | $360  |
      | Nexus 6           | $650  |
