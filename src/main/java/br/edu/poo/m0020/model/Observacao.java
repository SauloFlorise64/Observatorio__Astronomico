package br.edu.poo.m0020.model;

import br.edu.poo.m0020.util.Validador;

import java.time.LocalDate;

/** Entidade 2: uma observação do céu feita em um observatório (lado "N" da relação 1:N). */
public class Observacao {

    private Integer id;
    private int observatorioId;
    private String observatorioNome; // preenchido apenas nas consultas com JOIN
    private String objeto;
    private TipoObjeto tipo;
    private LocalDate data;
    private double magnitude;
    private String notas;
    private Integer coberturaNuvens; // % (0-100), opcional
    private Double temperatura;      // °C, opcional (vinda da API)

    public Observacao() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public int getObservatorioId() {
        return observatorioId;
    }

    public void setObservatorioId(int observatorioId) {
        this.observatorioId = observatorioId;
    }

    public String getObservatorioNome() {
        return observatorioNome;
    }

    public void setObservatorioNome(String observatorioNome) {
        this.observatorioNome = observatorioNome;
    }

    public String getObjeto() {
        return objeto;
    }

    public void setObjeto(String objeto) {
        this.objeto = objeto;
    }

    public TipoObjeto getTipo() {
        return tipo;
    }

    public void setTipo(TipoObjeto tipo) {
        this.tipo = tipo;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public double getMagnitude() {
        return magnitude;
    }

    public void setMagnitude(double magnitude) {
        this.magnitude = magnitude;
    }

    public String getNotas() {
        return notas;
    }

    public void setNotas(String notas) {
        this.notas = notas;
    }

    public Integer getCoberturaNuvens() {
        return coberturaNuvens;
    }

    public void setCoberturaNuvens(Integer coberturaNuvens) {
        this.coberturaNuvens = coberturaNuvens;
    }

    public Double getTemperatura() {
        return temperatura;
    }

    public void setTemperatura(Double temperatura) {
        this.temperatura = temperatura;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("#%d | %s | %s (%s) | mag %.2f | %s",
                id,
                data == null ? "-" : data.format(Validador.FORMATO_DATA),
                objeto,
                tipo == null ? "-" : tipo.getDescricao(),
                magnitude,
                observatorioNome != null ? observatorioNome : "observatório #" + observatorioId));
        if (coberturaNuvens != null) {
            sb.append(" | nuvens ").append(coberturaNuvens).append('%');
        }
        if (temperatura != null) {
            sb.append(String.format(" | %.1f °C", temperatura));
        }
        if (notas != null && !notas.isBlank()) {
            sb.append("\n      Notas: ").append(notas);
        }
        return sb.toString();
    }
}
