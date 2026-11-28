@echo off
cd /d "%~dp0"
title KL1.1 User Service (Port 8081)
echo Starting KL1.1 User Service on Port 8081...
.\mvnw.bat -pl KL1.1 spring-boot:run
pause
