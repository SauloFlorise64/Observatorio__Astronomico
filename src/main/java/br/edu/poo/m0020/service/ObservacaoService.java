package br.edu.poo.m0020.service;

import br.edu.poo.m0020.dao.ObservacaoDAO;
import br.edu.poo.m0020.dao.ObservatorioDAO;
import br.edu.poo.m0020.exception.ValidacaoException;
import br.edu.poo.m0020.model.Observacao;
import br.edu.poo.m0020.util.Validador;

import java.util.List;

/** Regras de negócio e validação do CRUD de observações. */
public class ObservacaoService {

    private final ObservacaoDAO dao = new ObservacaoDAO();
    private final ObservatorioDAO observatorioDao = new ObservatorioDAO();

    public void cadastrar(Observacao ob) {
        validar(ob);
        dao.inserir(ob);
    }

    public List<Observacao> listar() {
        return dao.listar();
    }

    public List<Observacao> listarPorObservatorio(int observatorioId) {
        return dao.listarPorObservatorio(observatorioId);
    }

    public Observacao buscar(int id) {
        return dao.buscarPorId(id)
                .orElseThrow(() -> new ValidacaoException("Observação #" + id + " não encontrada."));
    }

    public void atualizar(Observacao ob) {
        if (ob.getId() == null) {
            throw new ValidacaoException("Observação sem ID não pode ser atualizada.");
        }
        validar(ob);
        if (!dao.atualizar(ob)) {
            throw new ValidacaoException("Observação #" + ob.getId() + " não encontrada.");
        }
    }

    public void excluir(int id) {
        if (!dao.excluir(id)) {
            throw new ValidacaoException("Observação #" + id + " não encontrada.");
        }
    }

    private void validar(Observacao ob) {
        if (observatorioDao.buscarPorId(ob.getObservatorioId()).isEmpty()) {
            throw new ValidacaoException("Observatório #" + ob.getObservatorioId() + " não existe.");
        }
        ob.setObjeto(Validador.texto("Objeto observado", ob.getObjeto(), 2, 100));
        if (ob.getTipo() == null) {
            throw new ValidacaoException("O campo 'Tipo' é obrigatório.");
        }
        Validador.dataNoIntervalo("Data", ob.getData());
        Validador.faixa("Magnitude", ob.getMagnitude(), -30, 30);
        ob.setNotas(Validador.textoOpcional("Notas", ob.getNotas(), 500));
        if (ob.getCoberturaNuvens() != null) {
            Validador.faixa("Cobertura de nuvens", ob.getCoberturaNuvens(), 0, 100);
        }
        if (ob.getTemperatura() != null) {
            Validador.faixa("Temperatura", ob.getTemperatura(), -90, 60);
        }
    }
}
