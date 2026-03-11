package com.core.dsa;

public class Par <Tipo, Valor> {

    private final Tipo tipo;
    private final Valor valor;

    public Par(Tipo tipo, Valor valor) {
        this.tipo = tipo;
        this.valor = valor;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public Valor getValor() {
        return valor;
    }

     @Override
     public String toString() {
         return String.format("(%s, %s)", tipo, valor);
     }
}
