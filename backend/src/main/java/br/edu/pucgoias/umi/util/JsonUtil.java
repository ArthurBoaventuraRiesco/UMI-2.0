package br.edu.pucgoias.umi.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;

public class JsonUtil {

    private static final Gson GSON = new GsonBuilder().create();

    private JsonUtil() {
    }

    public static <T> T lerJson(HttpServletRequest request, Class<T> classe) throws IOException {
        StringBuilder json = new StringBuilder();

        try (BufferedReader reader = request.getReader()) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                json.append(linha);
            }
        }

        return GSON.fromJson(json.toString(), classe);
    }

    public static void escreverJson(HttpServletResponse response, int status, Object objeto) throws IOException {
        response.setStatus(status);
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        try (PrintWriter writer = response.getWriter()) {
            writer.print(GSON.toJson(objeto));
        }
    }
}
