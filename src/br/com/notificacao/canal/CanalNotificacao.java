package br.com.notificacao.canal;

import br.com.notificacao.dominio.Notificacao;
import br.com.notificacao.dominio.ResultadoEnvio;
import br.com.notificacao.dominio.TipoCanal;

/** Produto do Factory Method e Componente do Decorator. */
public interface CanalNotificacao {

    ResultadoEnvio enviar(Notificacao notificacao);

    TipoCanal getTipo();
}
