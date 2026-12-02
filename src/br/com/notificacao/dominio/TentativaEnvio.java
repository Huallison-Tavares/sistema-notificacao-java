package br.com.notificacao.dominio;

import java.time.LocalDateTime;

/**
 * Uma tentativa de envio. Só existe dentro de uma {@link Notificacao}
 * (composição): é criada por ela e não é compartilhada.
 */
public record TentativaEnvio(int numero, LocalDateTime instante, boolean sucesso, String detalhe) {
}
