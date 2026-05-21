Feature: Role Professional User - End to End Flow

  Background: 
    Given the user opens the browser
    And the user logs into the application
    Then the dashboard should be displayed

  @Profile
  Scenario: Verify user profile details
    When the user clicks on the profile
    Then the user details should be displayed
    And the user enables the help option
    And the user Logouts the account 

  @Dashboard
  Scenario: Verify dashboard elements
    Then the cursor should be displayed as pointer
    And both search boxes should be visible
    And the user Logouts the account

  @CreateTicket
  Scenario: Create a new ticket
    When the user creates a ticket
    Then the ticket should be created successfully
    And the user Logouts the account

  @AMS
  Scenario: Verify Attendance Management System
    And the user goes to Transactions
    Then the user verifies Attendance Management
    And the user selects dates and verifies attendance
    And the user Logouts the account

  @Timesheet
  Scenario: Verify Timesheet module
    When the user navigates to the timesheet calendar
    And the user selects dates
    Then the timesheet data should be displayed
    And the user Logouts the account

  @Configuration
  Scenario: Verify configuration module
    When the user navigates to configuration
    And the user clicks on Holiday Master
    Then the Holiday Master details should be displayed
    And the user Logouts the account

  @Transactions
  Scenario: Verify ticket management and transactions
    When the user navigates to ticket management
    Then the user verifies ticket tiles
    And the user verifies each ticket functionality
    When the user edits a ticket
    Then the basic details should be updated
    And the agent details should be verified
    And the tags and attachments should be verified
    And the messages and notes should be verified
    When the user updates the ticket
    And the user performs time booking
    Then the booked hours should reflect in timesheet
    And the user Logouts the account

  @Reports
  Scenario: Verify reports module
    When the user navigates to Consultant Timesheet Report
    Then the report should be displayed
    When the user navigates to Closed Ticket Reports
    Then the report should be displayed
   	And the user Logouts the account
