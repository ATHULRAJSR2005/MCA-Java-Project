COURIER TRACKING SYSTEM - MYSQL DATABASE VERSION
================================================

This project uses Java, Maven, Jakarta Servlets/JSP, Tomcat 10.1 and MySQL.
The MySQL Connector/J driver is registered explicitly by the application, and
older couriers tables are upgraded to include the required owner/timestamp columns.
It keeps the intended workflow:
- Admin: create courier, update delivery status, and delete courier.
- Customer: track a courier using its tracking ID.
- Public registration creates CUSTOMER accounts only.

REQUIREMENTS
------------
1. Java JDK 21.
2. Apache Tomcat 10.1.
3. MySQL Server 8.0+ (must be running).
4. Maven 3.9+.

MYSQL SETTINGS (ALREADY INCLUDED IN JAVA CODE)
----------------------------------------------
File: src/main/java/com/courier/db/DBConnection.java
Host: localhost
Port: 3306
Database: courier_tracking
Username: root
Password: 1234

No PowerShell password command is required. The project automatically creates
these items the first time the application connects:
- Database: courier_tracking
- Table: users
- Table: couriers
- Default administrator account

IMPORTANT: Your local MySQL root account must have password 1234. If it does
not, change DB_PASSWORD in DBConnection.java to your actual MySQL password.
This password is hard-coded only because this is your local classroom project;
do not publish this project or reuse this setup on a public server.

STEP 1 - CHECK MYSQL
--------------------
Make sure the MySQL service is running. You do NOT need to run the SQL script
manually; the application creates the database and both tables automatically.
The optional SQL script is at database/courier_tracking.sql.

STEP 2 - BUILD THE PROJECT
--------------------------
Open PowerShell in the folder containing pom.xml and run:

$maven = "C:\Users\athul\Downloads\apache-maven-3.10.0-bin\apache-maven-3.10.0\bin\mvn.cmd"
& $maven clean package

Wait for BUILD SUCCESS.
The WAR file will be created at target\CourierTrackingSystem.war.

STEP 3 - DEPLOY TO TOMCAT
-------------------------
$tomcat = "C:\Users\athul\Downloads\apache-tomcat-10.1.60-windows-x64\apache-tomcat-10.1.60"
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot"
$env:CATALINA_HOME = $tomcat
$env:CATALINA_BASE = $tomcat

& "$tomcat\bin\shutdown.bat"
Start-Sleep -Seconds 3
Remove-Item "$tomcat\webapps\CourierTrackingSystem" -Recurse -Force -ErrorAction SilentlyContinue
Remove-Item "$tomcat\webapps\CourierTrackingSystem.war" -Force -ErrorAction SilentlyContinue
Copy-Item ".\target\CourierTrackingSystem.war" "$tomcat\webapps\"
& "$tomcat\bin\startup.bat"

STEP 4 - OPEN THE APPLICATION
-----------------------------
http://localhost:8080/CourierTrackingSystem/login

DEFAULT ADMIN LOGIN
-------------------
Username: admin
Password: admin123

Customers: select Register and create a customer account. The account is saved
in the MySQL users table. Courier records are saved in the couriers table.

TROUBLESHOOTING
---------------
- Access denied for user root: confirm the MySQL root password is 1234, or
  update DB_PASSWORD in DBConnection.java and rebuild the WAR.
- No suitable driver: confirm the deployed WAR and extracted app both contain
  WEB-INF/lib/mysql-connector-j-9.5.0.jar, then redeploy the newly built WAR.
- Communications link failure: start MySQL Server and confirm port 3306 is open.
- If tables do not appear immediately, open the application login page once;
  first connection creates the database and both tables automatically.
