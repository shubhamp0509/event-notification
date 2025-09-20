@echo off
echo Setting up environment...

REM Set JAVA_HOME (adjust path if needed)
set JAVA_HOME=C:\Program Files\Java\jdk-17

REM Add Java and Maven to PATH
set PATH=%JAVA_HOME%\bin;C:\apache-maven-3.9.11\bin;%PATH%

REM Verify Java
echo Checking Java...
java -version
if %ERRORLEVEL% neq 0 (
    echo ERROR: Java not found. Please install Java 17 and update JAVA_HOME in this script.
    pause
    exit /b 1
)

REM Create directories
echo Creating directories...
mkdir target\classes 2>nul
mkdir target\lib 2>nul

REM Download required JAR files (Spring Boot dependencies)
echo Downloading dependencies...
powershell -Command "& {[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-starter-web/3.2.0/spring-boot-starter-web-3.2.0.jar' -OutFile 'target\lib\spring-boot-starter-web-3.2.0.jar'}"
powershell -Command "& {[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-starter-validation/3.2.0/spring-boot-starter-validation-3.2.0.jar' -OutFile 'target\lib\spring-boot-starter-validation-3.2.0.jar'}"
powershell -Command "& {[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-starter-webflux/3.2.0/spring-boot-starter-webflux-3.2.0.jar' -OutFile 'target\lib\spring-boot-starter-webflux-3.2.0.jar'}"
powershell -Command "& {[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-databind/2.15.2/jackson-databind-2.15.2.jar' -OutFile 'target\lib\jackson-databind-2.15.2.jar'}"
powershell -Command "& {[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/springframework/boot/spring-boot/3.2.0/spring-boot-3.2.0.jar' -OutFile 'target\lib\spring-boot-3.2.0.jar'}"
powershell -Command "& {[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/springframework/spring-context/6.1.1/spring-context-6.1.1.jar' -OutFile 'target\lib\spring-context-6.1.1.jar'}"
powershell -Command "& {[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/springframework/spring-web/6.1.1/spring-web-6.1.1.jar' -OutFile 'target\lib\spring-web-6.1.1.jar'}"
powershell -Command "& {[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/springframework/spring-webmvc/6.1.1/spring-webmvc-6.1.1.jar' -OutFile 'target\lib\spring-webmvc-6.1.1.jar'}"
powershell -Command "& {[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-autoconfigure/3.2.0/spring-boot-autoconfigure-3.2.0.jar' -OutFile 'target\lib\spring-boot-autoconfigure-3.2.0.jar'}"

echo Compiling Java files...
javac -cp "target\lib\*" -d target\classes src\main\java\com\example\eventnotificationsystem\*.java src\main\java\com\example\eventnotificationsystem\model\*.java src\main\java\com\example\eventnotificationsystem\service\*.java src\main\java\com\example\eventnotificationsystem\controller\*.java src\main\java\com\example\eventnotificationsystem\config\*.java

if %ERRORLEVEL% neq 0 (
    echo ERROR: Compilation failed.
    pause
    exit /b 1
)

echo Starting application...
java -cp "target\classes;target\lib\*" com.example.eventnotificationsystem.EventNotificationSystemApplication

pause
