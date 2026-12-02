package br.com.notificacao.observador;

import br.com.notificacao.dominio.Notificacao;
import br.com.notificacao.dominio.ResultadoEnvio;

/** OBSERVER - quem quer ser avisado do resultado de cada envio. */
public interface ObservadorEnvio {

    void aoConcluirEnvio(Notificacao notificacao, ResultadoEnvio resultado);
}
