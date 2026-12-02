@echo off
REM Compila e executa a prova de conceito (requer JDK 17+).
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java > fontes.txt
javac -encoding UTF-8 -d out @fontes.txt
del fontes.txt
java -cp out br.com.notificacao.App
