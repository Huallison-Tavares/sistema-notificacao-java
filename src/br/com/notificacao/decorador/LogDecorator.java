package br.com.notificacao.decorador;

import br.com.notificacao.canal.CanalNotificacao;
import br.com.notificacao.dominio.Notificacao;
import br.com.notificacao.dominio.ResultadoEnvio;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** DECORATOR concreto - registra início, fim e duração de cada envio. */
public class LogDecorator extends CanalDecorator {

    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    public LogDecorator(CanalNotificacao envolvido) {
        super(envolvido);
    }

    @Override
    public ResultadoEnvio enviar(Notificacao notificacao) {
        long inicio = System.nanoTime();
        System.out.printf("  [LOG %s] iniciando %s para %s%n",
                LocalTime.now().format(HORA), getTipo(), notificacao.getDestinatario().nome());
        ResultadoEnvio resultado = envolvido.enviar(notificacao);
        long ms = (System.nanoTime() - inicio) / 1_000_000;
        System.out.printf("  [LOG %s] %s %s em %d ms - %s%n",
                LocalTime.now().format(HORA), getTipo(),
                resultado.sucesso() ? "OK" : "FALHOU", ms, resultado.detalhe());
        return resultado;
    }
}
