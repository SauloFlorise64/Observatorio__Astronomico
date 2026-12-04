package br.edu.poo.m0020.model;

/** Entidade 1: um observatório astronômico (lado "um" da relação 1:N). */
public class Observatorio {

    private Integer id;
    private String nome;
    private String cidade;
    private String pais;
    private double latitude;
    private double longitude;
    private int altitude;

    public Observatorio() {
    }

    public Observatorio(String nome, String cidade, String pais, double latitude, double longitude, int altitude) {
        this.nome = nome;
        this.cidade = cidade;
        this.pais = pais;
        this.latitude = latitude;
        this.longitude = longitude;
        this.altitude = altitude;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public int getAltitude() {
        return altitude;
    }

    public void setAltitude(int altitude) {
        this.altitude = altitude;
    }

    @Override
    public String toString() {
        return String.format("#%d | %s | %s - %s | lat %.4f, lon %.4f | %d m",
                id, nome, cidade, pais, latitude, longitude, altitude);
    }
}
