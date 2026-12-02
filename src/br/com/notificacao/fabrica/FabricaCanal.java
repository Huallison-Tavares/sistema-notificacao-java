package br.com.notificacao.fabrica;

import br.com.notificacao.canal.CanalNotificacao;
import br.com.notificacao.decorador.LogDecorator;
import br.com.notificacao.decorador.RetryDecorator;
import br.com.notificacao.dominio.TipoCanal;

/**
 * FACTORY METHOD - Criador abstrato.
 *
 * O serviço de notificação só conhece esta classe. Cada subclasse decide
 * QUAL canal concreto criar e com QUAIS credenciais ({@link #criarCanal()}).
 * A parte comum da montagem - aplicar retry e log configurados - fica aqui,
 * em {@link #obterCanal()}, e vale para todos os canais.
 */
public abstract class FabricaCanal {

    private int maxTentativas = 1;
    private boolean logAtivo = false;

    /** O Factory Method: cada fábrica concreta cria o seu produto. */
    protected abstract CanalNotificacao criarCanal();

    public abstract TipoCanal getTipo();

    /** Operação do criador que usa o produto sem conhecer a classe concreta. */
    public final CanalNotificacao obterCanal() {
        CanalNotificacao canal = criarCanal();
        if (maxTentativas > 1) {
            canal = new RetryDecorator(canal, maxTentativas);
        }
        if (logAtivo) {
            canal = new LogDecorator(canal);
        }
        return canal;
    }

    public FabricaCanal comRetry(int maxTentativas) {
        if (maxTentativas < 1) {
            throw new IllegalArgumentException("maxTentativas deve ser >= 1");
        }
        this.maxTentativas = maxTentativas;
        return this;
    }

    public FabricaCanal comLog() {
        this.logAtivo = true;
        return this;
    }
}
