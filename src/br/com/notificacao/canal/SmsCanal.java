package br.com.notificacao.canal;

import br.com.notificacao.dominio.Destinatario;
import br.com.notificacao.dominio.Notificacao;
import br.com.notificacao.dominio.ResultadoEnvio;
import br.com.notificacao.dominio.TipoCanal;

/**
 * Envio por SMS (gateway simulado). {@code falhasSimuladas} faz o gateway
 * responder "timeout" nas primeiras chamadas, para demonstrar o retry.
 */
public class SmsCanal extends CanalBase {

    private static final int LIMITE_CARACTERES = 160;

    private final String numeroRemetente;
    private int falhasSimuladas;

    public SmsCanal(String numeroRemetente, int falhasSimuladas) {
        this.numeroRemetente = numeroRemetente;
        this.falhasSimuladas = falhasSimuladas;
    }

    @Override
    protected String validarDestinatario(Destinatario d) {
        if (d.telefone() == null || d.telefone().isBlank()) {
            return "Destinatário sem telefone cadastrado";
        }
        if (!d.telefone().matches("^\\+\\d{12,13}$")) {
            return "Telefone inválido (use +55DDDNÚMERO): " + d.telefone();
        }
        return null;
    }

    @Override
    protected ResultadoEnvio chamarProvedor(Notificacao n) {
        if (falhasSimuladas > 0) {
            falhasSimuladas--;
            return ResultadoEnvio.falha("Gateway SMS: timeout", true);
        }
        String texto = n.getMensagem().titulo() + ": " + n.getMensagem().corpo();
        if (texto.length() > LIMITE_CARACTERES) {
            texto = texto.substring(0, LIMITE_CARACTERES - 3) + "...";
        }
        System.out.printf("    [SMS %s] -> %s | \"%s\"%n",
                numeroRemetente, n.getDestinatario().telefone(), texto);
        return ResultadoEnvio.ok("SMS entregue ao gateway");
    }

    @Override
    public TipoCanal getTipo() { return TipoCanal.SMS; }
}
