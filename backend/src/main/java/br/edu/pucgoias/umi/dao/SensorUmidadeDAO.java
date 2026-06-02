package br.edu.pucgoias.umi.dao;

import br.edu.pucgoias.umi.config.ConnectionFactory;
import br.edu.pucgoias.umi.model.SensorUmidade;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SensorUmidadeDAO {

    public List<SensorUmidade> listarTodos() throws SQLException {
        String sql = "SELECT id, nome, local_instalacao, umidade, status FROM sensores_umidade ORDER BY id";
        List<SensorUmidade> sensores = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                sensores.add(mapearSensor(resultSet));
            }
        }

        return sensores;
    }

    public Optional<SensorUmidade> buscarPorId(Long id) throws SQLException {
        String sql = "SELECT id, nome, local_instalacao, umidade, status FROM sensores_umidade WHERE id = ?";

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapearSensor(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public SensorUmidade cadastrar(SensorUmidade sensor) throws SQLException {
        String sql = "INSERT INTO sensores_umidade (nome, local_instalacao, umidade, status) VALUES (?, ?, ?, ?)";

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            preencherStatement(statement, sensor);
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    sensor.setId(generatedKeys.getLong(1));
                }
            }
        }

        return sensor;
    }

    public boolean atualizar(Long id, SensorUmidade sensor) throws SQLException {
        String sql = "UPDATE sensores_umidade SET nome = ?, local_instalacao = ?, umidade = ?, status = ? WHERE id = ?";

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            preencherStatement(statement, sensor);
            statement.setLong(5, id);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean excluir(Long id) throws SQLException {
        String sql = "DELETE FROM sensores_umidade WHERE id = ?";

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    private void preencherStatement(PreparedStatement statement, SensorUmidade sensor) throws SQLException {
        statement.setString(1, sensor.getNome());
        statement.setString(2, sensor.getLocalInstalacao());
        statement.setInt(3, sensor.getUmidade());
        statement.setString(4, sensor.getStatus());
    }

    private SensorUmidade mapearSensor(ResultSet resultSet) throws SQLException {
        return new SensorUmidade(
                resultSet.getLong("id"),
                resultSet.getString("nome"),
                resultSet.getString("local_instalacao"),
                resultSet.getInt("umidade"),
                resultSet.getString("status")
        );
    }
}
