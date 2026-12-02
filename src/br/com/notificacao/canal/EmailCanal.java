package br.com.notificacao.canal;

import br.com.notificacao.dominio.Destinatario;
import br.com.notificacao.dominio.Notificacao;
import br.com.notificacao.dominio.ResultadoEnvio;
import br.com.notificacao.dominio.TipoCanal;

/** Envio por e-mail (provedor SMTP simulado). */
public class EmailCanal extends CanalBase {

    private final String servidorSmtp;
    private final String remetente;

    public EmailCanal(String servidorSmtp, String remetente) {
        this.servidorSmtp = servidorSmtp;
        this.remetente = remetente;
    }

    @Override
    protected String validarDestinatario(Destinatario d) {
        if (d.email() == null || d.email().isBlank()) {
            return "Destinatário sem e-mail cadastrado";
        }
        if (!d.email().matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            return "E-mail inválido: " + d.email();
        }
        return null;
    }

    @Override
    protected ResultadoEnvio chamarProvedor(Notificacao n) {
        System.out.printf("    [SMTP %s] %s -> %s | \"%s\"%n",
                servidorSmtp, remetente, n.getDestinatario().email(), n.getMensagem().titulo());
        return ResultadoEnvio.ok("E-mail aceito pelo servidor " + servidorSmtp);
    }

    @Override
    public TipoCanal getTipo() { return TipoCanal.EMAIL; }
}
