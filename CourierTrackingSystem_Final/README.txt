Courier Tracking System - MySQL Database Version
================================================

This is the web application using Java, Maven, Jakarta Servlets/JSP,
Apache Tomcat 10.1 and MySQL.

IMPORTANT: MySQL settings are already included in:
src/main/java/com/courier/db/DBConnection.java
Username: root
Password: 1234

When the application first connects, it automatically creates the
courier_tracking database, users table, couriers table and default admin.
You do not need to run the SQL file manually.

For setup and deployment commands, read README_DATABASE.txt.

Login:
Admin username: admin
Admin password: admin123
Customers can register from the Register page.

Admin can create shipments, update delivery status and delete records.
Customers can track shipments using a tracking ID.


MYSQL DRIVER FIX
================
The application explicitly registers com.mysql.cj.jdbc.Driver from its own
web-app classloader. The Maven dependency is a compile/package dependency and
must be inside WEB-INF/lib/mysql-connector-j-9.5.0.jar.
After running mvn clean package, verify it with:

  jar tf target\CourierTrackingSystem.war | findstr /i mysql-connector

If the command prints no result, Maven did not package the driver; do not deploy
that WAR. Check that Maven completed with BUILD SUCCESS and that this project's
pom.xml was used.
