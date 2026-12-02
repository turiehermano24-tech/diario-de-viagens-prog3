package br.edu.uemg.diariodeviagens.Model;

import java.io.Serializable;

public class Viagem implements Serializable {

    private Long id;
    private String titulo;
    private String local;
    private String data;
    private String observacoes;
    private double latitude;
    private double longitude;
    private String caminhoFoto;

    public Viagem(Long id, String titulo, String local, String data,
                  String observacoes, double latitude, double longitude,
                  String caminhoFoto) {
        this.id = id;
        this.titulo = titulo;
        this.local = local;
        this.data = data;
        this.observacoes = observacoes;
        this.latitude = latitude;
        this.longitude = longitude;
        this.caminhoFoto = caminhoFoto;
    }

    public Viagem() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getLocal() {
        return local;
    }

    public void setLocal(String local) {
        this.local = local;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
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

    public String getCaminhoFoto() {
        return caminhoFoto;
    }

    public void setCaminhoFoto(String caminhoFoto) {
        this.caminhoFoto = caminhoFoto;
    }
}
