package br.com.notificacao.fabrica;

import br.com.notificacao.canal.CanalNotificacao;
import br.com.notificacao.canal.EmailCanal;
import br.com.notificacao.dominio.TipoCanal;

/** FACTORY METHOD - Criador concreto do canal de e-mail. */
public class FabricaEmail extends FabricaCanal {

    private final String servidorSmtp;
    private final String remetente;

    public FabricaEmail(String servidorSmtp, String remetente) {
        this.servidorSmtp = servidorSmtp;
        this.remetente = remetente;
    }

    @Override
    protected CanalNotificacao criarCanal() {
        return new EmailCanal(servidorSmtp, remetente);
    }

    @Override
    public TipoCanal getTipo() { return TipoCanal.EMAIL; }
}
