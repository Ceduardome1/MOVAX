package com.compiler.models.tokensLexicos;

import com.compiler.models.tokensLexicos.types.DataType;

public class Parametro {

    private String nombre;
    private DataType tipo;

    public Parametro(String nombre, DataType tipo) {
        this.nombre = nombre;
        this.tipo = tipo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public DataType getTipo() {
        return tipo;
    }

    public void setTipo(DataType tipo) {
        this.tipo = tipo;
    }
}
