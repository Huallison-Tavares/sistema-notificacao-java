package br.com.notificacao;

import br.com.notificacao.canal.CanalNotificacao;
import br.com.notificacao.canal.EmailCanal;
import br.com.notificacao.decorador.LogDecorator;
import br.com.notificacao.decorador.RetryDecorator;
import br.com.notificacao.dominio.Destinatario;
import br.com.notificacao.dominio.Mensagem;
import br.com.notificacao.dominio.Notificacao;
import br.com.notificacao.dominio.StatusNotificacao;
import br.com.notificacao.dominio.TipoCanal;
import br.com.notificacao.fabrica.FabricaEmail;
import br.com.notificacao.fabrica.FabricaSms;
import br.com.notificacao.observador.MetricasEnvio;
import br.com.notificacao.servico.NotificacaoService;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.EnumSet;
import java.util.List;

/** Testes sem framework: cada verificação imprime OK ou interrompe com erro. */
public class TestesPadroes {

    private static int aprovados = 0;

    public static void main(String[] args) {
        PrintStream original = System.out;
        System.setOut(new PrintStream(new ByteArrayOutputStream())); // silencia os provedores simulados
        try {
            fabricaCriaOCanalCertoEAplicaDecoradores();
            retryRecuperaFalhaTemporaria();
            retryNaoRepeteFalhaDefinitiva();
            canalSemFabricaFalhaSemExcecao();
            observadorRecebeCadaResultado();
            notificacaoFinalizadaNaoMudaDeEstado();
        } finally {
            System.setOut(original);
        }
        System.out.println(aprovados + " testes aprovados.");
    }

    static void fabricaCriaOCanalCertoEAplicaDecoradores() {
        CanalNotificacao simples = new FabricaEmail("smtp", "a@b.com").obterCanal();
        verificar(simples instanceof EmailCanal, "sem config: devolve o canal concreto");

        CanalNotificacao decorado = new FabricaSms("+5511900000000", 0).comRetry(2).comLog().obterCanal();
        verificar(decorado instanceof LogDecorator, "log é a camada externa");
        verificar(decorado.getTipo() == TipoCanal.SMS, "decorador preserva o tipo do canal");
    }

    static void retryRecuperaFalhaTemporaria() {
        Notificacao n = enviarUm(new FabricaSms("+5511900000000", 2).comRetry(3), TipoCanal.SMS, "+5511988887777");
        verificar(n.getStatus() == StatusNotificacao.ENVIADA, "SMS enviado após falhas temporárias");
        verificar(n.getQuantidadeTentativas() == 3, "3 tentativas registradas");
        verificar(!n.getTentativas().get(0).sucesso() && n.getTentativas().get(2).sucesso(), "histórico das tentativas na ordem");
    }

    static void retryNaoRepeteFalhaDefinitiva() {
        Notificacao n = enviarUm(new FabricaSms("+5511900000000", 0).comRetry(3), TipoCanal.SMS, "123");
        verificar(n.getStatus() == StatusNotificacao.FALHOU, "telefone inválido falha");
        verificar(n.getQuantidadeTentativas() == 1, "falha não recuperável não é repetida");
    }

    static void canalSemFabricaFalhaSemExcecao() {
        NotificacaoService servico = new NotificacaoService();
        List<Notificacao> r = servico.enviar(destinatario(EnumSet.of(TipoCanal.PUSH), null), msg());
        verificar(r.get(0).getStatus() == StatusNotificacao.FALHOU, "canal não configurado vira FALHOU");
    }

    static void observadorRecebeCadaResultado() {
        NotificacaoService servico = new NotificacaoService();
        servico.registrarFabrica(new FabricaEmail("smtp", "a@b.com"));
        servico.registrarFabrica(new FabricaSms("+5511900000000", 0));
        MetricasEnvio metricas = new MetricasEnvio();
        servico.adicionarObservador(metricas);
        servico.enviar(destinatario(EnumSet.of(TipoCanal.EMAIL, TipoCanal.SMS), "invalido"), msg());
        verificar(metricas.getSucessos(TipoCanal.EMAIL) == 1, "métrica de sucesso do e-mail");
        verificar(metricas.getFalhas(TipoCanal.SMS) == 1, "métrica de falha do SMS");
    }

    static void notificacaoFinalizadaNaoMudaDeEstado() {
        Notificacao n = new Notificacao(destinatario(EnumSet.of(TipoCanal.EMAIL), null), msg(), TipoCanal.EMAIL);
        n.marcarEnviada("ok");
        try {
            n.marcarFalha("x");
            verificar(false, "deveria recusar transição a partir de ENVIADA");
        } catch (IllegalStateException esperado) {
            verificar(true, "ENVIADA é estado final");
        }
    }

    // ---- utilitários ----

    private static Notificacao enviarUm(br.com.notificacao.fabrica.FabricaCanal fabrica, TipoCanal tipo, String telefone) {
        NotificacaoService servico = new NotificacaoService();
        servico.registrarFabrica(fabrica);
        return servico.enviar(destinatario(EnumSet.of(tipo), telefone), msg()).get(0);
    }

    private static Destinatario destinatario(EnumSet<TipoCanal> canais, String telefone) {
        return new Destinatario("Teste", "teste@exemplo.com", telefone, null, canais);
    }

    private static Mensagem msg() {
        return new Mensagem("Título", "Corpo");
    }

    private static void verificar(boolean condicao, String descricao) {
        if (!condicao) {
            throw new AssertionError("FALHOU: " + descricao);
        }
        aprovados++;
    }
}
