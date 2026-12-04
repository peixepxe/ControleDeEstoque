@echo off
cd /d "%~dp0"
if not exist "target\nacionaltripas-estoque.jar" (
    echo JAR nao encontrado. Gerando com Maven...
    call mvn clean package
)
java -jar "target\nacionaltripas-estoque.jar"
pause