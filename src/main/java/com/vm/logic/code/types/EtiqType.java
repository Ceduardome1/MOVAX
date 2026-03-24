package com.vm.logic.code.types;

public enum EtiqType {
    FUNC, COND, LOOP, FOR, GENERICA;

    int idActual;
    private EtiqType() {
        reiniciar();
    }

    private void incId() {
        idActual++;
    }

    public String getClaveIn() {
        return toString() + idActual;
    }

    public String getClaveFin() {
        String clave = toString() + idActual + "_FIN";
        return getClaveIn() ;
    }

    public static void reiniciar() {
        FUNC.idActual = 0;
        COND.idActual = 0;
        LOOP.idActual = 0;
        FOR.idActual = 0;
        GENERICA.idActual = 0;
    }

}
