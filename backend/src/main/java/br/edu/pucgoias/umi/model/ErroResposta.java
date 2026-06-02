package br.edu.pucgoias.umi.model;

public class ErroResposta {

    private final String mensagem;

    public ErroResposta(String mensagem) {
        this.mensagem = mensagem;
    }

    public String getMensagem() {
        return mensagem;
    }
}
