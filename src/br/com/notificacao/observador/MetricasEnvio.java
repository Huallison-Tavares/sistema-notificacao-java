package br.com.notificacao.observador;

import br.com.notificacao.dominio.Notificacao;
import br.com.notificacao.dominio.ResultadoEnvio;
import br.com.notificacao.dominio.TipoCanal;

import java.util.EnumMap;
import java.util.Map;

/** OBSERVER concreto - conta sucessos e falhas por canal. */
public class MetricasEnvio implements ObservadorEnvio {

    private final Map<TipoCanal, Integer> sucessos = new EnumMap<>(TipoCanal.class);
    private final Map<TipoCanal, Integer> falhas = new EnumMap<>(TipoCanal.class);

    @Override
    public void aoConcluirEnvio(Notificacao notificacao, ResultadoEnvio resultado) {
        Map<TipoCanal, Integer> alvo = resultado.sucesso() ? sucessos : falhas;
        alvo.merge(notificacao.getCanal(), 1, Integer::sum);
    }

    public int getSucessos(TipoCanal canal) { return sucessos.getOrDefault(canal, 0); }

    public int getFalhas(TipoCanal canal) { return falhas.getOrDefault(canal, 0); }

    public void imprimirResumo() {
        System.out.println("Métricas por canal:");
        for (TipoCanal canal : TipoCanal.values()) {
            System.out.printf("  %-6s sucesso=%d falha=%d%n", canal, getSucessos(canal), getFalhas(canal));
        }
    }
}
