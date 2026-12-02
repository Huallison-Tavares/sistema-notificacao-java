package br.com.notificacao.dominio;

import java.util.Set;

/**
 * Quem recebe a notificação. Cada canal usa um dado diferente
 * (e-mail, telefone ou token do dispositivo) e o destinatário
 * escolhe por quais canais quer ser avisado.
 */
public record Destinatario(String nome,
                           String email,
                           String telefone,
                           String tokenDispositivo,
                           Set<TipoCanal> canaisPreferidos) {
}
