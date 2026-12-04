package br.edu.poo.m0020.dao;

import br.edu.poo.m0020.config.Database;
import br.edu.poo.m0020.exception.DaoException;
import br.edu.poo.m0020.model.Observatorio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** CRUD da tabela observatorio via JDBC (PreparedStatement evita SQL injection). */
public class ObservatorioDAO {

    private static final String COLUNAS = "id, nome, cidade, pais, latitude, longitude, altitude_m";

    public void inserir(Observatorio o) {
        String sql = "INSERT INTO observatorio (nome, cidade, pais, latitude, longitude, altitude_m) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = Database.conectar();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, o.getNome());
            ps.setString(2, o.getCidade());
            ps.setString(3, o.getPais());
            ps.setDouble(4, o.getLatitude());
            ps.setDouble(5, o.getLongitude());
            ps.setInt(6, o.getAltitude());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    o.setId(chaves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw DaoException.de(e);
        }
    }

    public List<Observatorio> listar() {
        String sql = "SELECT " + COLUNAS + " FROM observatorio ORDER BY nome";
        List<Observatorio> lista = new ArrayList<>();
        try (Connection c = Database.conectar();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw DaoException.de(e);
        }
        return lista;
    }

    public Optional<Observatorio> buscarPorId(int id) {
        String sql = "SELECT " + COLUNAS + " FROM observatorio WHERE id = ?";
        try (Connection c = Database.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw DaoException.de(e);
        }
    }

    public boolean atualizar(Observatorio o) {
        String sql = "UPDATE observatorio SET nome = ?, cidade = ?, pais = ?, latitude = ?, "
                + "longitude = ?, altitude_m = ? WHERE id = ?";
        try (Connection c = Database.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, o.getNome());
            ps.setString(2, o.getCidade());
            ps.setString(3, o.getPais());
            ps.setDouble(4, o.getLatitude());
            ps.setDouble(5, o.getLongitude());
            ps.setInt(6, o.getAltitude());
            ps.setInt(7, o.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw DaoException.de(e);
        }
    }

    /** Exclui o observatório; as observações dele saem junto (ON DELETE CASCADE). */
    public boolean excluir(int id) {
        String sql = "DELETE FROM observatorio WHERE id = ?";
        try (Connection c = Database.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw DaoException.de(e);
        }
    }

    public int contarObservacoes(int observatorioId) {
        String sql = "SELECT COUNT(*) FROM observacao WHERE observatorio_id = ?";
        try (Connection c = Database.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, observatorioId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw DaoException.de(e);
        }
    }

    private Observatorio mapear(ResultSet rs) throws SQLException {
        Observatorio o = new Observatorio();
        o.setId(rs.getInt("id"));
        o.setNome(rs.getString("nome"));
        o.setCidade(rs.getString("cidade"));
        o.setPais(rs.getString("pais"));
        o.setLatitude(rs.getDouble("latitude"));
        o.setLongitude(rs.getDouble("longitude"));
        o.setAltitude(rs.getInt("altitude_m"));
        return o;
    }
}
