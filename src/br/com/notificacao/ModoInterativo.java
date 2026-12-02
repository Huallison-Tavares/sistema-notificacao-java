package br.com.notificacao;

import br.com.notificacao.dominio.Destinatario;
import br.com.notificacao.dominio.Mensagem;
import br.com.notificacao.dominio.Notificacao;
import br.com.notificacao.dominio.StatusNotificacao;
import br.com.notificacao.dominio.TipoCanal;
import br.com.notificacao.fabrica.FabricaEmail;
import br.com.notificacao.fabrica.FabricaPush;
import br.com.notificacao.fabrica.FabricaSms;
import br.com.notificacao.observador.HistoricoEnvios;
import br.com.notificacao.observador.MetricasEnvio;
import br.com.notificacao.servico.NotificacaoService;

import java.util.EnumSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

/**
 * Modo interativo: o usuário digita destinatário, canais e mensagem no terminal
 * e vê na hora o resultado de cada canal. Os provedores continuam simulados.
 */
public class ModoInterativo {

    private final Scanner entrada;

    public ModoInterativo(Scanner entrada) {
        this.entrada = entrada;
    }

    /** Atalho para rodar só o modo interativo, sem o menu do App. */
    public static void main(String[] args) {
        new ModoInterativo(App.entradaDoTerminal()).executar();
    }

    public void executar() {
        System.out.println("=== Sistema de Notificação - modo interativo ===");
        System.out.println("Provedores simulados: nada é enviado de verdade, mas validação, retry,");
        System.out.println("log, histórico e métricas funcionam como no sistema real.");
        System.out.println();

        int falhasSms = lerInteiro("Quantas vezes o gateway de SMS deve dar timeout antes de responder? [1]: ", 1);
        int tentativasSms = lerInteiro("Máximo de tentativas do SMS (retry) [3]: ", 3);
        boolean log = lerSimNao("Mostrar log detalhado dos envios? (s/n) [s]: ", true);

        // Factory Method: cada fábrica cria o seu canal; Decorator: retry/log por configuração.
        NotificacaoService servico = new NotificacaoService();
        FabricaEmail email = new FabricaEmail("smtp.exemplo.com", "nao-responda@exemplo.com");
        FabricaSms sms = new FabricaSms("+5511900000000", falhasSms);
        FabricaPush push = new FabricaPush("AIzaChaveDeTeste");
        sms.comRetry(Math.max(1, tentativasSms));
        if (log) {
            email.comLog();
            sms.comLog();
            push.comLog();
        }
        servico.registrarFabrica(email);
        servico.registrarFabrica(sms);
        servico.registrarFabrica(push);

        // Observer
        HistoricoEnvios historico = new HistoricoEnvios();
        MetricasEnvio metricas = new MetricasEnvio();
        servico.adicionarObservador(historico);
        servico.adicionarObservador(metricas);

        do {
            System.out.println();
            System.out.println("--- Nova notificação (deixe em branco o que o destinatário não tiver) ---");
            String nome = lerTexto("Nome do destinatário: ", "Cliente");
            String emailDest = lerOpcional("E-mail (ex.: ana@exemplo.com): ");
            String telefone = lerOpcional("Telefone (ex.: +5511988887777): ");
            String token = lerOpcional("Token do dispositivo para push (ex.: tok-123): ");
            Set<TipoCanal> canais = lerCanais();
            String titulo = lerTexto("Título da mensagem: ", "Aviso");
            String corpo = lerTexto("Texto da mensagem: ", "");

            System.out.println();
            Destinatario destinatario = new Destinatario(nome, emailDest, telefone, token, canais);
            List<Notificacao> resultado = servico.enviar(destinatario, new Mensagem(titulo, corpo));
            imprimirResultado(resultado);
        } while (lerSimNao("\nEnviar outra notificação? (s/n) [s]: ", true));

        System.out.println();
        historico.imprimir();
        System.out.println();
        metricas.imprimirResumo();
    }

    private void imprimirResultado(List<Notificacao> notificacoes) {
        System.out.println("Resultado:");
        for (Notificacao n : notificacoes) {
            boolean ok = n.getStatus() == StatusNotificacao.ENVIADA;
            System.out.printf("  %s %-5s %-7s (%d tentativa%s) - %s%n",
                    ok ? "[OK]  " : "[ERRO]", n.getCanal(), n.getStatus(),
                    n.getQuantidadeTentativas(), n.getQuantidadeTentativas() == 1 ? "" : "s",
                    n.getDetalhe());
        }
    }

    private Set<TipoCanal> lerCanais() {
        while (true) {
            String linha = lerTexto("Canais - 1=E-mail 2=SMS 3=Push, separados por vírgula [1,2,3]: ", "1,2,3");
            Set<TipoCanal> canais = EnumSet.noneOf(TipoCanal.class);
            boolean valido = true;
            for (String parte : linha.split("[,\\s]+")) {
                switch (parte.trim().toLowerCase()) {
                    case "1", "email", "e-mail" -> canais.add(TipoCanal.EMAIL);
                    case "2", "sms" -> canais.add(TipoCanal.SMS);
                    case "3", "push" -> canais.add(TipoCanal.PUSH);
                    case "" -> { }
                    default -> valido = false;
                }
            }
            if (valido && !canais.isEmpty()) {
                return canais;
            }
            System.out.println("  Opção inválida. Use 1, 2 e/ou 3 (ex.: 1,3).");
        }
    }

    private String lerLinha(String pergunta) {
        System.out.print(pergunta);
        if (!entrada.hasNextLine()) {
            System.out.println();
            System.exit(0); // fim da entrada (Ctrl+Z / Ctrl+D)
        }
        return entrada.nextLine().trim();
    }

    private String lerTexto(String pergunta, String padrao) {
        String valor = lerLinha(pergunta);
        return valor.isEmpty() ? padrao : valor;
    }

    private String lerOpcional(String pergunta) {
        String valor = lerLinha(pergunta);
        return valor.isEmpty() ? null : valor;
    }

    private int lerInteiro(String pergunta, int padrao) {
        while (true) {
            String valor = lerLinha(pergunta);
            if (valor.isEmpty()) {
                return padrao;
            }
            try {
                int numero = Integer.parseInt(valor);
                if (numero >= 0) {
                    return numero;
                }
            } catch (NumberFormatException ignorado) {
                // cai na mensagem abaixo
            }
            System.out.println("  Digite um número inteiro maior ou igual a 0.");
        }
    }

    private boolean lerSimNao(String pergunta, boolean padrao) {
        String valor = lerLinha(pergunta).toLowerCase();
        if (valor.isEmpty()) {
            return padrao;
        }
        return valor.startsWith("s") || valor.startsWith("y");
    }
}
