@echo off
cd /d "%~dp0"
title KL3.1 Order Service (Port 8083)
echo Starting KL3.1 Order Service on Port 8083...
.\mvnw.bat -pl KL3.1 spring-boot:run
pause
