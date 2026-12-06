@echo off
if not exist out mkdir out
javac -d out src\main\java\com\yubi\bond\*.java tests\com\yubi\bond\*.java
if errorlevel 1 exit /b 1
java -cp out com.yubi.bond.BondPricerTest
