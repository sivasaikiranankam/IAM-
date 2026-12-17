Feature: Identity and Access Management

  @ui @smoke
  Scenario: Employee can sign in
    Given I open the IAM login page
    When I sign in with username "employee1" and password "Employee123!"
    Then I should see the "Employee Dashboard"

  @ui
  Scenario: Administrator can sign in
    Given I open the IAM login page
    When I sign in with username "admin1" and password "Admin123!"
    Then I should see the "Administrator Dashboard"

  @ui @security
  Scenario: Employee cannot access the administrator page
    Given I open the IAM login page
    When I sign in with username "employee1" and password "Employee123!"
    And I open the administrator page directly
    Then I should see an access denied message

  @ui
  Scenario: Invalid credentials are rejected
    Given I open the IAM login page
    When I sign in with username "wronguser" and password "wrongpassword"
    Then I should see an invalid credentials message

  @api @security
  Scenario: Employee cannot access the administrator API
    Given I authenticate to the IAM API as "employee1" with password "Employee123!"
    When I request the administrator API
    Then the API response status should be 403
    And the API response message should be "Access denied"

  @api
  Scenario: Administrator can access the administrator API
    Given I authenticate to the IAM API as "admin1" with password "Admin123!"
    When I request the administrator API
    Then the API response status should be 200
    And the API response message should be "Welcome, administrator"
