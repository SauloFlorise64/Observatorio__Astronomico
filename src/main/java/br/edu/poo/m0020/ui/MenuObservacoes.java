package br.edu.poo.m0020.ui;

import br.edu.poo.m0020.exception.ApiException;
import br.edu.poo.m0020.model.Observacao;
import br.edu.poo.m0020.model.Observatorio;
import br.edu.poo.m0020.service.ClimaService;
import br.edu.poo.m0020.service.ClimaService.Clima;
import br.edu.poo.m0020.service.ObservacaoService;
import br.edu.poo.m0020.service.ObservatorioService;

import java.time.LocalDate;
import java.util.List;

/** Menu do CRUD de observações (cada observação pertence a um observatório). */
public class MenuObservacoes {

    private final Entrada entrada;
    private final ObservacaoService servico;
    private final ObservatorioService observatorios;
    private final ClimaService clima;

    public MenuObservacoes(Entrada entrada, ObservacaoService servico,
                           ObservatorioService observatorios, ClimaService clima) {
        this.entrada = entrada;
        this.servico = servico;
        this.observatorios = observatorios;
        this.clima = clima;
    }

    public void executar() {
        while (true) {
            System.out.println("\n=== OBSERVAÇÕES ===");
            System.out.println("1) Registrar observação");
            System.out.println("2) Listar todas as observações");
            System.out.println("3) Listar observações de um observatório");
            System.out.println("4) Buscar por ID");
            System.out.println("5) Atualizar observação");
            System.out.println("6) Excluir observação");
            System.out.println("0) Voltar");
            int opcao = entrada.opcao("Escolha", 0, 6);
            if (opcao == 0) {
                return;
            }
            Acoes.executar(() -> {
                switch (opcao) {
                    case 1 -> cadastrar();
                    case 2 -> listar(servico.listar());
                    case 3 -> listarPorObservatorio();
                    case 4 -> buscar();
                    case 5 -> atualizar();
                    case 6 -> excluir();
                    default -> { }
                }
            });
        }
    }

    private void cadastrar() {
        List<Observatorio> lista = observatorios.listar();
        if (lista.isEmpty()) {
            System.out.println("  Cadastre um observatório antes de registrar observações.");
            return;
        }
        System.out.println("\n-- Nova observação --");
        lista.forEach(o -> System.out.println("  " + o));
        int observatorioId = entrada.inteiro("ID do observatório", 1, Integer.MAX_VALUE, null);
        Observatorio local = observatorios.buscar(observatorioId);

        Observacao ob = new Observacao();
        ob.setObservatorioId(observatorioId);
        ob.setObjeto(entrada.texto("Objeto observado (ex.: Saturno, Órion)", 2, 100, null));
        ob.setTipo(entrada.tipo(null));
        ob.setData(entrada.data("Data da observação (dd/mm/aaaa)", null));
        ob.setMagnitude(entrada.decimal("Magnitude aparente (-30 a 30)", -30, 30, null));
        ob.setNotas(entrada.textoOpcional("Notas", 500, null));

        boolean usouApi = false;
        if (ob.getData().equals(LocalDate.now())
                && entrada.confirmar("Registrar as condições do céu de agora (API Open-Meteo)?")) {
            try {
                Clima c = clima.condicaoAtual(local.getLatitude(), local.getLongitude());
                ob.setCoberturaNuvens(c.nuvens());
                ob.setTemperatura(c.temperatura());
                usouApi = true;
                System.out.printf("  Nuvens: %d%% | Temperatura: %.1f °C -> %s%n",
                        c.nuvens(), c.temperatura(), c.qualidadeCeu());
            } catch (ApiException e) {
                System.out.println("  ⚠ " + e.getMessage());
            }
        }
        if (!usouApi) {
            ob.setCoberturaNuvens(entrada.inteiroOpcional("Cobertura de nuvens em % (0-100)", 0, 100, null));
        }

        servico.cadastrar(ob);
        System.out.println("  ✔ Observação registrada com ID " + ob.getId() + ".");
    }

    private void listar(List<Observacao> lista) {
        if (lista.isEmpty()) {
            System.out.println("  (nenhuma observação encontrada)");
            return;
        }
        System.out.println("\n-- " + lista.size() + " observação(ões) --");
        lista.forEach(o -> System.out.println("  " + o));
    }

    private void listarPorObservatorio() {
        int id = entrada.inteiro("ID do observatório", 1, Integer.MAX_VALUE, null);
        Observatorio o = observatorios.buscar(id);
        System.out.println("  Observatório: " + o.getNome());
        listar(servico.listarPorObservatorio(id));
    }

    private void buscar() {
        int id = entrada.inteiro("ID da observação", 1, Integer.MAX_VALUE, null);
        System.out.println("  " + servico.buscar(id));
    }

    private void atualizar() {
        int id = entrada.inteiro("ID da observação a atualizar", 1, Integer.MAX_VALUE, null);
        Observacao ob = servico.buscar(id);
        System.out.println("  Atual: " + ob);
        System.out.println("  (Enter mantém o valor entre colchetes)");

        ob.setObservatorioId(entrada.inteiro("ID do observatório", 1, Integer.MAX_VALUE, ob.getObservatorioId()));
        ob.setObjeto(entrada.texto("Objeto observado", 2, 100, ob.getObjeto()));
        ob.setTipo(entrada.tipo(ob.getTipo()));
        ob.setData(entrada.data("Data da observação (dd/mm/aaaa)", ob.getData()));
        ob.setMagnitude(entrada.decimal("Magnitude aparente (-30 a 30)", -30, 30, ob.getMagnitude()));
        ob.setNotas(entrada.textoOpcional("Notas", 500, ob.getNotas()));
        ob.setCoberturaNuvens(entrada.inteiroOpcional("Cobertura de nuvens em % (0-100)", 0, 100,
                ob.getCoberturaNuvens()));

        servico.atualizar(ob);
        System.out.println("  ✔ Observação atualizada.");
    }

    private void excluir() {
        int id = entrada.inteiro("ID da observação a excluir", 1, Integer.MAX_VALUE, null);
        Observacao ob = servico.buscar(id);
        System.out.println("  " + ob);
        if (entrada.confirmar("Confirma a exclusão?")) {
            servico.excluir(id);
            System.out.println("  ✔ Observação excluída.");
        } else {
            System.out.println("  Exclusão cancelada.");
        }
    }
}
