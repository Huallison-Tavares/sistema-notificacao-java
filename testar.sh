#!/usr/bin/env sh
# Compila código + testes e executa os testes.
set -e
rm -rf out && mkdir -p out
javac -encoding UTF-8 -d out $(find src test -name '*.java')
java -Dstdout.encoding=UTF-8 -cp out br.com.notificacao.TestesPadroes
