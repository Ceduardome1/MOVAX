package com.compiler.models.tokensIntermedios.types;

public enum EtiqType {
    FUNC, COND, LOOP, FOR, GENERICA;

    int idActual;
    private EtiqType() {
        reiniciar();
    }

    public void incId() {
        idActual++;
    }

    public String getClave() {
        return toString() + idActual;
    }

    public static void reiniciar() {
        FUNC.idActual = 0;
        COND.idActual = 0;
        LOOP.idActual = 0;
        FOR.idActual = 0;
        GENERICA.idActual = 0;
    }

}
