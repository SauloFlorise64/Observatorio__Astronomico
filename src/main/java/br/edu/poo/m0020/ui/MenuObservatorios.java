package br.edu.poo.m0020.ui;

import br.edu.poo.m0020.exception.ApiException;
import br.edu.poo.m0020.model.Observatorio;
import br.edu.poo.m0020.service.ClimaService;
import br.edu.poo.m0020.service.ClimaService.Clima;
import br.edu.poo.m0020.service.ClimaService.Localizacao;
import br.edu.poo.m0020.service.ObservatorioService;

import java.util.List;

/** Menu do CRUD de observatórios (+ consulta de condições do céu pela API). */
public class MenuObservatorios {

    private final Entrada entrada;
    private final ObservatorioService servico;
    private final ClimaService clima;

    public MenuObservatorios(Entrada entrada, ObservatorioService servico, ClimaService clima) {
        this.entrada = entrada;
        this.servico = servico;
        this.clima = clima;
    }

    public void executar() {
        while (true) {
            System.out.println("\n=== OBSERVATÓRIOS ===");
            System.out.println("1) Cadastrar observatório");
            System.out.println("2) Listar observatórios");
            System.out.println("3) Buscar por ID");
            System.out.println("4) Atualizar observatório");
            System.out.println("5) Excluir observatório");
            System.out.println("6) Ver condições do céu agora (API)");
            System.out.println("0) Voltar");
            int opcao = entrada.opcao("Escolha", 0, 6);
            if (opcao == 0) {
                return;
            }
            Acoes.executar(() -> {
                switch (opcao) {
                    case 1 -> cadastrar();
                    case 2 -> listar();
                    case 3 -> buscar();
                    case 4 -> atualizar();
                    case 5 -> excluir();
                    case 6 -> condicoesDoCeu();
                    default -> { }
                }
            });
        }
    }

    private void cadastrar() {
        System.out.println("\n-- Novo observatório --");
        String nome = entrada.texto("Nome", 3, 100, null);
        String cidade = entrada.texto("Cidade", 2, 100, null);
        String pais = entrada.texto("País", 2, 60, null);

        Double latitude = null;
        Double longitude = null;
        Integer altitude = null;

        if (entrada.confirmar("Buscar coordenadas e altitude da cidade na API Open-Meteo?")) {
            try {
                Localizacao loc = clima.buscarCidade(cidade);
                System.out.printf("  Encontrado: %s, %s, %s | lat %.4f, lon %.4f | %s%n",
                        loc.nome(), loc.regiao(), loc.pais(), loc.latitude(), loc.longitude(),
                        loc.elevacao() == null ? "altitude desconhecida" : Math.round(loc.elevacao()) + " m");
                if (entrada.confirmar("Usar esses dados?")) {
                    latitude = loc.latitude();
                    longitude = loc.longitude();
                    if (loc.elevacao() != null) {
                        altitude = (int) Math.round(loc.elevacao());
                    }
                }
            } catch (ApiException e) {
                System.out.println("  ⚠ " + e.getMessage() + " Informe os dados manualmente.");
            }
        }

        if (latitude == null) {
            latitude = entrada.decimal("Latitude (-90 a 90)", -90, 90, null);
            longitude = entrada.decimal("Longitude (-180 a 180)", -180, 180, null);
        }
        if (altitude == null) {
            altitude = entrada.inteiro("Altitude em metros (-500 a 9000)", -500, 9000, null);
        }

        Observatorio o = new Observatorio(nome, cidade, pais, latitude, longitude, altitude);
        servico.cadastrar(o);
        System.out.println("  ✔ Observatório cadastrado com ID " + o.getId() + ".");
    }

    private void listar() {
        List<Observatorio> lista = servico.listar();
        if (lista.isEmpty()) {
            System.out.println("  (nenhum observatório cadastrado)");
            return;
        }
        System.out.println("\n-- " + lista.size() + " observatório(s) --");
        lista.forEach(o -> System.out.println("  " + o));
    }

    private void buscar() {
        int id = entrada.inteiro("ID do observatório", 1, Integer.MAX_VALUE, null);
        Observatorio o = servico.buscar(id);
        System.out.println("  " + o);
        System.out.println("  Observações registradas: " + servico.contarObservacoes(id));
    }

    private void atualizar() {
        int id = entrada.inteiro("ID do observatório a atualizar", 1, Integer.MAX_VALUE, null);
        Observatorio o = servico.buscar(id);
        System.out.println("  Atual: " + o);
        System.out.println("  (Enter mantém o valor entre colchetes)");

        o.setNome(entrada.texto("Nome", 3, 100, o.getNome()));
        o.setCidade(entrada.texto("Cidade", 2, 100, o.getCidade()));
        o.setPais(entrada.texto("País", 2, 60, o.getPais()));
        o.setLatitude(entrada.decimal("Latitude (-90 a 90)", -90, 90, o.getLatitude()));
        o.setLongitude(entrada.decimal("Longitude (-180 a 180)", -180, 180, o.getLongitude()));
        o.setAltitude(entrada.inteiro("Altitude em metros (-500 a 9000)", -500, 9000, o.getAltitude()));

        servico.atualizar(o);
        System.out.println("  ✔ Observatório atualizado.");
    }

    private void excluir() {
        int id = entrada.inteiro("ID do observatório a excluir", 1, Integer.MAX_VALUE, null);
        Observatorio o = servico.buscar(id);
        int total = servico.contarObservacoes(id);
        System.out.println("  " + o);
        if (total > 0) {
            System.out.println("  ⚠ Ele possui " + total + " observação(ões), que também serão excluídas.");
        }
        if (entrada.confirmar("Confirma a exclusão?")) {
            servico.excluir(id);
            System.out.println("  ✔ Observatório excluído.");
        } else {
            System.out.println("  Exclusão cancelada.");
        }
    }

    private void condicoesDoCeu() {
        List<Observatorio> lista = servico.listar();
        if (lista.isEmpty()) {
            System.out.println("  Cadastre um observatório primeiro.");
            return;
        }
        lista.forEach(o -> System.out.println("  " + o));
        int id = entrada.inteiro("ID do observatório", 1, Integer.MAX_VALUE, null);
        Observatorio o = servico.buscar(id);

        Clima c = clima.condicaoAtual(o.getLatitude(), o.getLongitude());
        System.out.println("\n  Condições agora em " + o.getNome() + " (" + c.horario() + "):");
        System.out.printf("  Temperatura: %.1f °C | Umidade: %d%% | Vento: %.1f km/h%n",
                c.temperatura(), c.umidade(), c.vento());
        System.out.println("  Cobertura de nuvens: " + c.nuvens() + "% -> " + c.qualidadeCeu());
    }
}
