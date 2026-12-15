# HapifyMe API Automation Testing

Final QA Automation project for testing the HapifyMe application using REST Assured, TestNG, and Maven.

## Technologies Used

- Java 21
- Maven
- REST Assured
- TestNG
- Jackson
- Awaitility
- GitHub Actions

## Automated Tests

The project contains automated API tests covering the following scenarios:

### UserLifecycleTest

- Register a new user with a dynamically generated email.
- Login and validate the authentication token.
- Retrieve and validate user profile information.
- Update the user profile and verify the changes.
- Close the user account.
- Verify that accessing the profile after account closure returns HTTP 403.
- Verify that logging in after account closure returns HTTP 401.

### UserAsyncTest

- Send a friend request and verify the pending requests count.
- Send a message and verify the unread messages count.
- Use polling to validate asynchronous API updates.

## Running Tests Locally

### Prerequisites

- Java 21
- Maven

Configure the environment variables in PowerShell:

```powershell
$env:HAPIFY_USER = "your-test-email"
$env:HAPIFY_PASS = "your-test-password"
```

Run the automated tests:

```powershell
mvn clean test
```

Note: The current tests create temporary users dynamically and do not require HAPIFY_USER or HAPIFY_PASS.

On corporate networks using HTTPS inspection, additional Java truststore configuration may be required.

## Continuous Integration

GitHub Actions automatically executes the API tests:

- On push to the main branch.
- On pull requests targeting main.
- Manually using the Run workflow option.

Workflow file: `.github/workflows/maven-test.yml`

GitHub Secrets are configured for secure credential management:

- HAPIFY_USER
- HAPIFY_PASS

The current automated tests do not consume these secrets.

## GitHub Actions Pipeline

The following screenshot shows a successful pipeline execution:

![GitHub Actions Successful Pipeline](screenshots/github-actions-success.png)

## Interesting Test Scenario

One interesting scenario implemented in UserLifecycleTest verifies account security after closure.

After registering, logging in, updating the profile, and closing the account, the test performs two negative checks:

1. Accessing the closed account's profile returns HTTP 403.
2. Attempting to log in with the closed account returns HTTP 401.

These validations confirm that closed accounts cannot be used to access protected resources or authenticate again.