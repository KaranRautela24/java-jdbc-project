# CyberWatch security operations

## Run locally

Use Java 25 or newer and MySQL. Maven also supports JDK 21–24 by targeting Java 21. Run the desktop app and Tomcat with a Java version at least as new as the build target. Create `$HOME/CyberWatch/config.properties` outside the web application with your own database credentials. Git ignores this file.

```properties
db.url=jdbc:mysql://localhost:3306/cyberwatch_db
db.user=your_mysql_user
db.password=your_mysql_password
```

Set `CYBERWATCH_CONFIG` to an absolute path if your checkout or Tomcat service uses another location. Environment variables `CYBERWATCH_DB_URL`, `CYBERWATCH_DB_USER` and `CYBERWATCH_DB_PASSWORD` override file settings.

For a new installation create the cyberwatch_db database and load `database/cyberwatch.sql`. Existing installations keep their records. At first sign-in the app runs `src/main/resources/operations.sql` with CREATE TABLE IF NOT EXISTS for device sessions, decoys and investigation notes. The database user needs CREATE permission. Both clients should run the same build.

```sh
mvn package
java -cp "target/classes:target/cyberwatch-1.0-SNAPSHOT/WEB-INF/lib/*" com.cyberwatch.Main
```

For the web interface deploy `target/cyberwatch-1.0-SNAPSHOT.war` as `cyberwatch.war` on Tomcat 10.1 and open [the login page](http://localhost:8080/cyberwatch/login).

## Use the dashboard

- Sign in as an admin. Open Account risk on the web or Risk / 24h on desktop. Add a decoy with a unique username. A sign-in attempt against it always fails and opens a high-severity incident. Remove it through account management.
- Both clients check for incidents every ten seconds. Web traffic and source IP panels refresh every minute while visible. In Swing select Refresh to load new data. Times follow the database clock.
- Choose Investigation on the web or Incidents on desktop. Select a case and replay account activity from 30 minutes before to 30 minutes after the event, plus investigation notes. Save a status with a note. Deleting the account detaches login and incident records, so future replays cannot join that account's history.
- Review sign-ins carefully. Resolving a SIGN_IN_REVIEW permits a password retry from that IP for ten minutes. An open review continues to hold retries from the same account and IP even after the score drops. Leave unverified requests under investigation or block the account. No second factor is used.
- Active sessions show the browser user agent or desktop OS and the observed IP. Remote sign-out takes effect on the next authenticated request or poll. Session history also supplies the familiarity check.
- Download PDF or Save PDF exports login totals, risk scores, incident summaries and a suggested action. The PDF uses a Latin font and replaces non-ASCII characters with question marks.

## Scoring

The 24-hour score adds 10 per failure, 25 for at least three failures in the past minute, 15 for multiple failed source addresses and 25 for an account block. A decoy hit scores 100. The cap is 100. Scores are heuristics.

Regular accounts with a valid password on an unfamiliar IP and device combination receive 15 additional points for that attempt. An hour without prior activity adds 10 when at least five prior sessions exist in 30 days. A sign-in score of 60 or more on an unfamiliar combination triggers review. Admins retain access for recovery under the existing brute-force lockout policy. Device labels are client supplied and are not proof of identity.

## Source IPs

Desktop uses the host address. The servlet uses the direct peer address, so a reverse proxy may appear as the source. Earlier records retain their original addresses, including the old hardcoded address.

## Connection lifecycle and regression tests

Each desktop process and web deployment uses its own HikariCP pool with up to 10 connections, one minimum idle connection and a 10-second wait limit for borrowing a connection. Restart the desktop client or redeploy the web app after changing database credentials.

Run `mvn test` for the Java tests and `node --test src/test/js/dashboard.test.js` for the dashboard refresh test. To include the MySQL connection reuse and transaction reset check, use `CYBERWATCH_CONFIG=/path/to/test.properties mvn -Dcyberwatch.testMysql=true test` with a test database. The database environment variables above still take precedence.
