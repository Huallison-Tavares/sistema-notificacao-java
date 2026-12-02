package br.com.notificacao.fabrica;

import br.com.notificacao.canal.CanalNotificacao;
import br.com.notificacao.canal.SmsCanal;
import br.com.notificacao.dominio.TipoCanal;

/** FACTORY METHOD - Criador concreto do canal de SMS. */
public class FabricaSms extends FabricaCanal {

    private final String numeroRemetente;
    private final int falhasSimuladas;

    public FabricaSms(String numeroRemetente, int falhasSimuladas) {
        this.numeroRemetente = numeroRemetente;
        this.falhasSimuladas = falhasSimuladas;
    }

    @Override
    protected CanalNotificacao criarCanal() {
        return new SmsCanal(numeroRemetente, falhasSimuladas);
    }

    @Override
    public TipoCanal getTipo() { return TipoCanal.SMS; }
}
