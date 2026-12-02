package br.com.notificacao.fabrica;

import br.com.notificacao.canal.CanalNotificacao;
import br.com.notificacao.canal.PushCanal;
import br.com.notificacao.dominio.TipoCanal;

/** FACTORY METHOD - Criador concreto do canal de push. */
public class FabricaPush extends FabricaCanal {

    private final String chaveApi;

    public FabricaPush(String chaveApi) {
        this.chaveApi = chaveApi;
    }

    @Override
    protected CanalNotificacao criarCanal() {
        return new PushCanal(chaveApi);
    }

    @Override
    public TipoCanal getTipo() { return TipoCanal.PUSH; }
}
