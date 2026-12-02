#!/usr/bin/env sh
# Compila e executa a prova de conceito (requer JDK 17+).
set -e
rm -rf out && mkdir -p out
javac -encoding UTF-8 -d out $(find src -name '*.java')
java -Dstdout.encoding=UTF-8 -cp out br.com.notificacao.App
