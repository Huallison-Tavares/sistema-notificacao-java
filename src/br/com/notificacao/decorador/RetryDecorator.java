package br.com.notificacao.decorador;

import br.com.notificacao.canal.CanalNotificacao;
import br.com.notificacao.dominio.Notificacao;
import br.com.notificacao.dominio.ResultadoEnvio;

/** DECORATOR concreto - repete o envio quando a falha é recuperável. */
public class RetryDecorator extends CanalDecorator {

    private final int maxTentativas;

    public RetryDecorator(CanalNotificacao envolvido, int maxTentativas) {
        super(envolvido);
        this.maxTentativas = maxTentativas;
    }

    @Override
    public ResultadoEnvio enviar(Notificacao notificacao) {
        ResultadoEnvio resultado = envolvido.enviar(notificacao);
        int tentativa = 1;
        while (!resultado.sucesso() && resultado.recuperavel() && tentativa < maxTentativas) {
            tentativa++;
            System.out.printf("    [RETRY] %s falhou (%s) - tentativa %d de %d%n",
                    getTipo(), resultado.detalhe(), tentativa, maxTentativas);
            resultado = envolvido.enviar(notificacao);
        }
        return resultado;
    }
}
