package br.com.notificacao.decorador;

import br.com.notificacao.canal.CanalNotificacao;
import br.com.notificacao.dominio.Notificacao;
import br.com.notificacao.dominio.ResultadoEnvio;
import br.com.notificacao.dominio.TipoCanal;

/** DECORATOR - envolve um canal e repassa as chamadas para ele. */
public abstract class CanalDecorator implements CanalNotificacao {

    protected final CanalNotificacao envolvido;

    protected CanalDecorator(CanalNotificacao envolvido) {
        this.envolvido = envolvido;
    }

    @Override
    public ResultadoEnvio enviar(Notificacao notificacao) {
        return envolvido.enviar(notificacao);
    }

    @Override
    public TipoCanal getTipo() {
        return envolvido.getTipo();
    }
}
