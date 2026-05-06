Feature: Tax Return lifecycle
  As an HMRC officer using the tax return service
  I want to manage tax returns through a REST API
  So that taxpayers can submit and amend their annual returns

  Background:
    Given the tax return service is running
    And the database is empty

  Scenario: Submit a new tax return
    When I submit a tax return for taxpayer "AB123456C" in tax year "2025/26" with income 48000.00 and tax 7486.00
    Then the response status should be 201
    And the response should contain status "SUBMITTED"

  Scenario: Reject a duplicate tax return
    Given a tax return exists for taxpayer "AB123456C" in tax year "2025/26"
    When I submit a tax return for taxpayer "AB123456C" in tax year "2025/26" with income 50000.00 and tax 8000.00
    Then the response status should be 409

  Scenario: Reject a tax return with an invalid taxpayer reference
    When I submit a tax return for taxpayer "INVALID" in tax year "2025/26" with income 48000.00 and tax 7486.00
    Then the response status should be 400

  Scenario: Retrieve an existing tax return
    Given a tax return exists for taxpayer "CD654321E" in tax year "2024/25"
    When I list all tax returns
    Then the response status should be 200
    And the response should contain 1 tax return

  Scenario: Delete a tax return
    Given a tax return exists for taxpayer "EF111222G" in tax year "2024/25"
    When I delete the most recent tax return
    Then the response status should be 204
    And the database should be empty
