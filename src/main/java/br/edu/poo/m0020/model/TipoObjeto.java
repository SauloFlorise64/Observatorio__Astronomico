package br.edu.poo.m0020.model;

/** Categoria do objeto celeste observado. */
public enum TipoObjeto {
    PLANETA("Planeta"),
    ESTRELA("Estrela"),
    LUA("Lua"),
    GALAXIA("Galáxia"),
    NEBULOSA("Nebulosa"),
    COMETA("Cometa"),
    OUTRO("Outro");

    private final String descricao;

    TipoObjeto(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
