package br.com.notificacao.observador;

import br.com.notificacao.dominio.Notificacao;
import br.com.notificacao.dominio.ResultadoEnvio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** OBSERVER concreto - guarda o histórico de todas as notificações. */
public class HistoricoEnvios implements ObservadorEnvio {

    private final List<Notificacao> registros = new ArrayList<>();

    @Override
    public void aoConcluirEnvio(Notificacao notificacao, ResultadoEnvio resultado) {
        registros.add(notificacao);
    }

    public List<Notificacao> getRegistros() {
        return Collections.unmodifiableList(registros);
    }

    public void imprimir() {
        System.out.println("Histórico de envios:");
        for (Notificacao n : registros) {
            System.out.printf("  %-8s %-6s %-8s tentativas=%d  %s%n",
                    n.getDestinatario().nome(), n.getCanal(), n.getStatus(),
                    n.getQuantidadeTentativas(), n.getDetalhe());
        }
    }
}
