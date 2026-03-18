package com.compiler.models;

import com.compiler.models.tokensLexicos.Simbol;

import java.util.LinkedHashMap;

public class TablaSimbolos {
    private LinkedHashMap<String, Simbol> simbolos; // Mantiene el orden de inserción
    private TablaSimbolos tablaPadre; // Para manejar ámbitos anidados

    public TablaSimbolos() {
        simbolos = new LinkedHashMap<>();;
    }

    public void InsertarSimbolo(Simbol s) {
        simbolos.put(s.getLexema(), s);
    }

    public LinkedHashMap< String, Simbol > getTabla() {
        return simbolos;
    }

    public String toString() {
       String salida = "\n-- Tabla de Símbolos -- \n";
            for (Simbol s : simbolos.values())
                salida += s.getLexema() + " -> " + s.getDataType() + " = " + s.getFormatType() +"\n";
        return salida;
    }

    public TablaSimbolos getTablaPadre() {
        return tablaPadre;
    }

    public void setTablaPadre(TablaSimbolos tablaPadre) {
        this.tablaPadre = tablaPadre;
    }

    public void pushScope() {
        TablaSimbolos tablaActual = new TablaSimbolos();
        tablaActual.simbolos = this.simbolos;
        tablaActual.tablaPadre = this.tablaPadre;

        this.simbolos = new LinkedHashMap<>();
        this.tablaPadre = tablaActual;
    }

    public void popScope() {
        if (tablaPadre != null) {
            simbolos = tablaPadre.getTabla();
            tablaPadre = tablaPadre.getTablaPadre();
        }
    }

    public boolean yaDeclarado(String lexema) {
        Simbol simbolo = simbolos.get(lexema);
        if (simbolo != null) {
            return true; // Encontrado en el ámbito actual
        } else if (tablaPadre != null) {
            return tablaPadre.yaDeclarado(lexema); // Buscar en el ámbito padre
        } else {
            return false; // No encontrado en ningún ámbito
        }
    }

}
