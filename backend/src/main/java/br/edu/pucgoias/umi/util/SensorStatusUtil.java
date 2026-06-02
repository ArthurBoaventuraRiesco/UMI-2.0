package br.edu.pucgoias.umi.util;

public class SensorStatusUtil {

    private SensorStatusUtil() {
    }

    public static String calcularStatus(Integer umidade) {
        if (umidade == null) {
            return "Crítico";
        }

        if (umidade > 40) {
            return "Normal";
        }

        if (umidade >= 25) {
            return "Atenção";
        }

        return "Crítico";
    }
}
