@web @authentication
Feature: Demoblaze - Authentication
  Sebagai pengunjung toko online Demoblaze
  Saya ingin dapat masuk dan keluar dari akun saya
  Sehingga saya bisa berbelanja menggunakan akun pribadi

  Background:
    Given the user is on the Demoblaze home page

  @positive @login
  Scenario: Log in with a registered account
    When the user logs in with valid credentials
    Then the user should be logged in as the registered account

  @positive @logout
  Scenario: Log out after a successful login
    When the user logs in with valid credentials
    Then the user should be logged in as the registered account
    When the user logs out
    Then the navbar should show the login link again

  @negative @login
  Scenario Outline: Reject login with invalid credentials - <case>
    When the user tries to log in with username "<username>" and password "<password>"
    Then an alert should be shown with message "<message>"
    And the user should not be logged in

    Examples:
      | case                  | username                 | password         | message                              |
      | password salah        | qa_dodo_fw_2026          | SalahBanget123   | Wrong password.                      |
      | username tidak ada    | user_tidak_ada_99887766  | Qa#2026Framework | User does not exist.                 |
      | username dan password kosong |                   |                  | Please fill out Username and Password. |

  @negative @signup
  Scenario: Reject sign up when the username is already taken
    When the user tries to sign up with the already registered username
    Then an alert should be shown with message "This user already exist."
