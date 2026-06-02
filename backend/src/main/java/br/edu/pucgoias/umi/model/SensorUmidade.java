package br.edu.pucgoias.umi.model;

public class SensorUmidade {

    private Long id;
    private String nome;
    private String localInstalacao;
    private Integer umidade;
    private String status;

    public SensorUmidade() {
    }

    public SensorUmidade(Long id, String nome, String localInstalacao, Integer umidade, String status) {
        this.id = id;
        this.nome = nome;
        this.localInstalacao = localInstalacao;
        this.umidade = umidade;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getLocalInstalacao() {
        return localInstalacao;
    }

    public void setLocalInstalacao(String localInstalacao) {
        this.localInstalacao = localInstalacao;
    }

    public Integer getUmidade() {
        return umidade;
    }

    public void setUmidade(Integer umidade) {
        this.umidade = umidade;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
