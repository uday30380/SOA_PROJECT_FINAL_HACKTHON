@echo off
cd /d "%~dp0"
title KL2.1 Menu Service (Port 8082)
echo Starting KL2.1 Menu Service on Port 8082...
.\mvnw.bat -pl KL2.1 spring-boot:run
pause
