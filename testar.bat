@echo off
REM Compila codigo + testes e executa os testes.
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java test\*.java > fontes.txt
javac -encoding UTF-8 -d out @fontes.txt
del fontes.txt
java -cp out br.com.notificacao.TestesPadroes
