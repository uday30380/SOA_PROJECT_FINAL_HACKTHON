@echo off
cd /d "%~dp0"
title Smart Kitchen Batching Service (Port 8084)
echo Starting Kitchen Batching Service on Port 8084...
.\mvnw.bat -pl kitchen-batch-service spring-boot:run
pause
