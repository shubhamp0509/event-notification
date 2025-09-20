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

REM Verify Maven
echo Checking Maven...
mvn -version
if %ERRORLEVEL% neq 0 (
    echo ERROR: Maven not found. Please install Maven and update PATH in this script.
    pause
    exit /b 1
)

REM Build and run the application
echo Building application...
mvn clean install
if %ERRORLEVEL% neq 0 (
    echo ERROR: Build failed.
    pause
    exit /b 1
)

echo Starting application...
mvn spring-boot:run

pause
