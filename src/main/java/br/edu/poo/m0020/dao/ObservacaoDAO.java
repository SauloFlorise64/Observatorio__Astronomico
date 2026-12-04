package br.edu.poo.m0020.dao;

import br.edu.poo.m0020.config.Database;
import br.edu.poo.m0020.exception.DaoException;
import br.edu.poo.m0020.model.Observacao;
import br.edu.poo.m0020.model.TipoObjeto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** CRUD da tabela observacao via JDBC. */
public class ObservacaoDAO {

    private static final String BASE = "SELECT ob.id, ob.observatorio_id, o.nome AS observatorio_nome, "
            + "ob.objeto, ob.tipo, ob.data_observacao, ob.magnitude, ob.notas, "
            + "ob.cobertura_nuvens, ob.temperatura_c "
            + "FROM observacao ob JOIN observatorio o ON o.id = ob.observatorio_id ";

    private static final String ORDEM = " ORDER BY ob.data_observacao DESC, ob.id DESC";

    public void inserir(Observacao ob) {
        String sql = "INSERT INTO observacao (observatorio_id, objeto, tipo, data_observacao, magnitude, "
                + "notas, cobertura_nuvens, temperatura_c) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = Database.conectar();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencher(ps, ob);
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    ob.setId(chaves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw DaoException.de(e);
        }
    }

    public List<Observacao> listar() {
        return consultar(BASE + ORDEM, null);
    }

    public List<Observacao> listarPorObservatorio(int observatorioId) {
        return consultar(BASE + "WHERE ob.observatorio_id = ?" + ORDEM, observatorioId);
    }

    public Optional<Observacao> buscarPorId(int id) {
        List<Observacao> lista = consultar(BASE + "WHERE ob.id = ?", id);
        return lista.isEmpty() ? Optional.empty() : Optional.of(lista.get(0));
    }

    public boolean atualizar(Observacao ob) {
        String sql = "UPDATE observacao SET observatorio_id = ?, objeto = ?, tipo = ?, data_observacao = ?, "
                + "magnitude = ?, notas = ?, cobertura_nuvens = ?, temperatura_c = ? WHERE id = ?";
        try (Connection c = Database.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            preencher(ps, ob);
            ps.setInt(9, ob.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw DaoException.de(e);
        }
    }

    public boolean excluir(int id) {
        String sql = "DELETE FROM observacao WHERE id = ?";
        try (Connection c = Database.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw DaoException.de(e);
        }
    }

    private List<Observacao> consultar(String sql, Integer parametro) {
        List<Observacao> lista = new ArrayList<>();
        try (Connection c = Database.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (parametro != null) {
                ps.setInt(1, parametro);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        } catch (SQLException e) {
            throw DaoException.de(e);
        }
        return lista;
    }

    private void preencher(PreparedStatement ps, Observacao ob) throws SQLException {
        ps.setInt(1, ob.getObservatorioId());
        ps.setString(2, ob.getObjeto());
        ps.setString(3, ob.getTipo().name());
        ps.setObject(4, ob.getData());
        ps.setDouble(5, ob.getMagnitude());
        if (ob.getNotas() == null) {
            ps.setNull(6, Types.VARCHAR);
        } else {
            ps.setString(6, ob.getNotas());
        }
        if (ob.getCoberturaNuvens() == null) {
            ps.setNull(7, Types.INTEGER);
        } else {
            ps.setInt(7, ob.getCoberturaNuvens());
        }
        if (ob.getTemperatura() == null) {
            ps.setNull(8, Types.DECIMAL);
        } else {
            ps.setDouble(8, ob.getTemperatura());
        }
    }

    private Observacao mapear(ResultSet rs) throws SQLException {
        Observacao ob = new Observacao();
        ob.setId(rs.getInt("id"));
        ob.setObservatorioId(rs.getInt("observatorio_id"));
        ob.setObservatorioNome(rs.getString("observatorio_nome"));
        ob.setObjeto(rs.getString("objeto"));
        ob.setTipo(TipoObjeto.valueOf(rs.getString("tipo")));
        ob.setData(rs.getObject("data_observacao", LocalDate.class));
        ob.setMagnitude(rs.getDouble("magnitude"));
        ob.setNotas(rs.getString("notas"));

        int nuvens = rs.getInt("cobertura_nuvens");
        ob.setCoberturaNuvens(rs.wasNull() ? null : nuvens);

        double temperatura = rs.getDouble("temperatura_c");
        ob.setTemperatura(rs.wasNull() ? null : temperatura);
        return ob;
    }
}
