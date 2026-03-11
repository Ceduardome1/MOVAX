package com.compiler.models;

import com.compiler.models.tokensLexicos.Simbol;

import java.util.LinkedHashMap;

public class TablaSimbolos {
    private LinkedHashMap<String, Simbol> simbolos; // Mantiene el orden de inserción
    private TablaSimbolos tablaPadre; // Para manejar ámbitos anidados
    private int scopeLevel = 0; // Nivel de anidamiento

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
       String salida = "\n-- Tabla de Símbolos --";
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
        TablaSimbolos nuevaTabla = new TablaSimbolos();
        nuevaTabla.setTablaPadre(this);
    }

    public void popScope() {
        if (tablaPadre != null) {
            simbolos = tablaPadre.getTabla();
            tablaPadre = tablaPadre.getTablaPadre();
        }
    }
    
    public int getScopeLevel() {
        return scopeLevel;
    }

    public void setScopeLevel(int scopeLevel) {
        this.scopeLevel = scopeLevel;
    }

}
