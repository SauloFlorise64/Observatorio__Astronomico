package br.edu.poo.m0020.service;

import br.edu.poo.m0020.dao.ObservatorioDAO;
import br.edu.poo.m0020.exception.ValidacaoException;
import br.edu.poo.m0020.model.Observatorio;
import br.edu.poo.m0020.util.Validador;

import java.util.List;

/** Regras de negócio e validação do CRUD de observatórios. */
public class ObservatorioService {

    private final ObservatorioDAO dao = new ObservatorioDAO();

    public void cadastrar(Observatorio o) {
        validar(o);
        dao.inserir(o);
    }

    public List<Observatorio> listar() {
        return dao.listar();
    }

    public Observatorio buscar(int id) {
        return dao.buscarPorId(id)
                .orElseThrow(() -> new ValidacaoException("Observatório #" + id + " não encontrado."));
    }

    public void atualizar(Observatorio o) {
        if (o.getId() == null) {
            throw new ValidacaoException("Observatório sem ID não pode ser atualizado.");
        }
        validar(o);
        if (!dao.atualizar(o)) {
            throw new ValidacaoException("Observatório #" + o.getId() + " não encontrado.");
        }
    }

    public int contarObservacoes(int id) {
        return dao.contarObservacoes(id);
    }

    public void excluir(int id) {
        if (!dao.excluir(id)) {
            throw new ValidacaoException("Observatório #" + id + " não encontrado.");
        }
    }

    private void validar(Observatorio o) {
        o.setNome(Validador.texto("Nome", o.getNome(), 3, 100));
        o.setCidade(Validador.texto("Cidade", o.getCidade(), 2, 100));
        o.setPais(Validador.texto("País", o.getPais(), 2, 60));
        Validador.faixa("Latitude", o.getLatitude(), -90, 90);
        Validador.faixa("Longitude", o.getLongitude(), -180, 180);
        Validador.faixa("Altitude", o.getAltitude(), -500, 9000);
    }
}
