package br.edu.pucgoias.umi.servlet;

import br.edu.pucgoias.umi.dao.SensorUmidadeDAO;
import br.edu.pucgoias.umi.model.ErroResposta;
import br.edu.pucgoias.umi.model.SensorUmidade;
import br.edu.pucgoias.umi.util.JsonUtil;
import br.edu.pucgoias.umi.util.SensorStatusUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@WebServlet(name = "SensorUmidadeServlet", urlPatterns = "/api/sensores/*")
public class SensorUmidadeServlet extends HttpServlet {

    private final SensorUmidadeDAO sensorDAO = new SensorUmidadeDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            Optional<Long> id = extrairId(request);

            if (id.isPresent()) {
                buscarPorId(id.get(), response);
                return;
            }

            List<SensorUmidade> sensores = sensorDAO.listarTodos();
            JsonUtil.escreverJson(response, HttpServletResponse.SC_OK, sensores);
        } catch (NumberFormatException exception) {
            enviarErro(response, HttpServletResponse.SC_BAD_REQUEST, "ID inválido.");
        } catch (SQLException exception) {
            exception.printStackTrace();
            enviarErro(
                response,
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Erro ao listar sensores: " + exception.getMessage()
    );
}
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            SensorUmidade sensor = JsonUtil.lerJson(request, SensorUmidade.class);
            prepararSensor(sensor);

            String erroValidacao = validarSensor(sensor);
            if (erroValidacao != null) {
                enviarErro(response, HttpServletResponse.SC_BAD_REQUEST, erroValidacao);
                return;
            }

            SensorUmidade sensorCadastrado = sensorDAO.cadastrar(sensor);
            JsonUtil.escreverJson(response, HttpServletResponse.SC_CREATED, sensorCadastrado);
        } catch (SQLException exception) {
            enviarErro(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erro ao cadastrar sensor.");
        } catch (Exception exception) {
            enviarErro(response, HttpServletResponse.SC_BAD_REQUEST, "JSON inválido ou dados incompletos.");
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            Optional<Long> id = extrairId(request);

            if (id.isEmpty()) {
                enviarErro(response, HttpServletResponse.SC_BAD_REQUEST, "Informe o ID do sensor na URL.");
                return;
            }

            SensorUmidade sensor = JsonUtil.lerJson(request, SensorUmidade.class);
            prepararSensor(sensor);

            String erroValidacao = validarSensor(sensor);
            if (erroValidacao != null) {
                enviarErro(response, HttpServletResponse.SC_BAD_REQUEST, erroValidacao);
                return;
            }

            boolean atualizado = sensorDAO.atualizar(id.get(), sensor);

            if (!atualizado) {
                enviarErro(response, HttpServletResponse.SC_NOT_FOUND, "Sensor não encontrado.");
                return;
            }

            SensorUmidade sensorAtualizado = sensorDAO.buscarPorId(id.get()).orElse(sensor);
            JsonUtil.escreverJson(response, HttpServletResponse.SC_OK, sensorAtualizado);
        } catch (NumberFormatException exception) {
            enviarErro(response, HttpServletResponse.SC_BAD_REQUEST, "ID inválido.");
        } catch (SQLException exception) {
            enviarErro(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erro ao atualizar sensor.");
        } catch (Exception exception) {
            enviarErro(response, HttpServletResponse.SC_BAD_REQUEST, "JSON inválido ou dados incompletos.");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            Optional<Long> id = extrairId(request);

            if (id.isEmpty()) {
                enviarErro(response, HttpServletResponse.SC_BAD_REQUEST, "Informe o ID do sensor na URL.");
                return;
            }

            boolean excluido = sensorDAO.excluir(id.get());

            if (!excluido) {
                enviarErro(response, HttpServletResponse.SC_NOT_FOUND, "Sensor não encontrado.");
                return;
            }

            response.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } catch (NumberFormatException exception) {
            enviarErro(response, HttpServletResponse.SC_BAD_REQUEST, "ID inválido.");
        } catch (SQLException exception) {
            enviarErro(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erro ao excluir sensor.");
        }
    }

    private void buscarPorId(Long id, HttpServletResponse response) throws IOException, SQLException {
        Optional<SensorUmidade> sensor = sensorDAO.buscarPorId(id);

        if (sensor.isEmpty()) {
            enviarErro(response, HttpServletResponse.SC_NOT_FOUND, "Sensor não encontrado.");
            return;
        }

        JsonUtil.escreverJson(response, HttpServletResponse.SC_OK, sensor.get());
    }

    private Optional<Long> extrairId(HttpServletRequest request) {
        String pathInfo = request.getPathInfo();

        if (pathInfo == null || pathInfo.equals("/") || pathInfo.isBlank()) {
            return Optional.empty();
        }

        String idTexto = pathInfo.replace("/", "").trim();
        return Optional.of(Long.parseLong(idTexto));
    }

    private void prepararSensor(SensorUmidade sensor) {
        if (sensor == null) {
            return;
        }

        if (sensor.getNome() != null) {
            sensor.setNome(sensor.getNome().trim());
        }

        if (sensor.getLocalInstalacao() != null) {
            sensor.setLocalInstalacao(sensor.getLocalInstalacao().trim());
        }

        sensor.setStatus(SensorStatusUtil.calcularStatus(sensor.getUmidade()));
    }

    private String validarSensor(SensorUmidade sensor) {
        if (sensor == null) {
            return "Dados do sensor não foram enviados.";
        }

        if (sensor.getNome() == null || sensor.getNome().isBlank()) {
            return "Nome do sensor é obrigatório.";
        }

        if (sensor.getLocalInstalacao() == null || sensor.getLocalInstalacao().isBlank()) {
            return "Local de instalação é obrigatório.";
        }

        if (sensor.getUmidade() == null || sensor.getUmidade() < 0 || sensor.getUmidade() > 100) {
            return "A umidade deve estar entre 0 e 100.";
        }

        return null;
    }

    private void enviarErro(HttpServletResponse response, int status, String mensagem) throws IOException {
        JsonUtil.escreverJson(response, status, new ErroResposta(mensagem));
    }
}
