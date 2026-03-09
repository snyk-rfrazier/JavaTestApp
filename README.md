This is a test application designed for testing different SAST solutions by targeting different vulnerabilities.

These vulnerabilities include:
1. Hardcoded Password in application.properties
2. XSS Reflected in the /weak-greeting API endpoint
3. SQL Injection in the weakSaveUser() method of UserRepository.java
4. Privacy Violation in the /weak-create API endpoint when it logs the request data
5. Server-Side Request Forgery in the /weak-create API endpoint when it calls the sendNotification() method

Additional endpoints were created to detect potential false positives:
1. /strong-create API - Validates the request data and uses a parameterized query when saving to the dB
2. /strong-greeting API - Regex validates to prevent XSS
3. writeFile() method - Correctly closes the stream in the finally block.

NOTE that the database connection and sendNotification endpoint don't actually function.