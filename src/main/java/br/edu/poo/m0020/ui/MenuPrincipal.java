package br.edu.poo.m0020.ui;

import br.edu.poo.m0020.service.ClimaService;
import br.edu.poo.m0020.service.ObservacaoService;
import br.edu.poo.m0020.service.ObservatorioService;

/** Menu inicial do sistema. */
public class MenuPrincipal {

    private final Entrada entrada;
    private final MenuObservatorios menuObservatorios;
    private final MenuObservacoes menuObservacoes;

    public MenuPrincipal(Entrada entrada) {
        this.entrada = entrada;
        ObservatorioService observatorios = new ObservatorioService();
        ObservacaoService observacoes = new ObservacaoService();
        ClimaService clima = new ClimaService();
        this.menuObservatorios = new MenuObservatorios(entrada, observatorios, clima);
        this.menuObservacoes = new MenuObservacoes(entrada, observacoes, observatorios, clima);
    }

    public void executar() {
        System.out.println("==========================================");
        System.out.println("   DIÁRIO DE OBSERVATÓRIOS ASTRONÔMICOS");
        System.out.println("==========================================");
        while (true) {
            System.out.println("\n=== MENU PRINCIPAL ===");
            System.out.println("1) Observatórios");
            System.out.println("2) Observações do céu");
            System.out.println("0) Sair");
            int opcao = entrada.opcao("Escolha", 0, 2);
            switch (opcao) {
                case 1 -> menuObservatorios.executar();
                case 2 -> menuObservacoes.executar();
                default -> {
                    System.out.println("Até a próxima observação! 🔭");
                    return;
                }
            }
        }
    }
}
