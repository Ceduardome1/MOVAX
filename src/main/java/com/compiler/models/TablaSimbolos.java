package com.compiler.models;

import com.compiler.models.tokensLexicos.Simbol;

import java.util.LinkedHashMap;

public class TablaSimbolos {
    private LinkedHashMap<String, Simbol> simbolos; // Mantiene el orden de insercion
    private TablaSimbolos tablaPadre; // Para manejar ambitos anidados

    public TablaSimbolos() {
        simbolos = new LinkedHashMap<>();
    }

    public void InsertarSimbolo(Simbol s) {
        simbolos.put(s.getLexema(), s);
    }

    public LinkedHashMap<String, Simbol> getTabla() {
        return simbolos;
    }

    public String toString() {
        StringBuilder salida = new StringBuilder();
        appendScope(salida, getScopeLevel());
        return salida.toString();
    }

    private void appendScope(StringBuilder salida, int nivel) {
        salida.append("\n== Tabla de Simbolos | Ambito ")
                .append(nivel)
                .append(" ==\n");

        if (simbolos.isEmpty()) {
            salida.append("  (sin simbolos)\n");
        } else {
            salida.append(String.format("| %-20s | %-12s | %-12s | %-12s | %-15s | %-14s |\n",
                    "Lexema", "Tipo", "Formato", "Inicializado", "Token", "Posicion"));
            salida.append(String.format("|-%-20s-|-%-12s-|-%-12s-|-%-12s-|-%-15s-|-%-14s-|\n",
                    "-".repeat(20), "-".repeat(12), "-".repeat(12), "-".repeat(12), "-".repeat(15), "-".repeat(14)));
            for (Simbol s : simbolos.values()) {
                salida.append(String.format("| %-20s | %-12s | %-12s | %-12s | %-15s | %-14s |\n",
                        s.getLexema(),
                        s.getDataType(),
                        s.getFormatType(),
                        s.isInitialized() ? "si" : "no",
                        s.getTokenType(),
                        s.getLinea() + ":" + s.getColumna()));
            }
        }

        if (tablaPadre != null) {
            tablaPadre.appendScope(salida, nivel - 1);
        }
    }

    private int getScopeLevel() {
        int nivel = 0;
        TablaSimbolos actual = tablaPadre;
        while (actual != null) {
            nivel++;
            actual = actual.tablaPadre;
        }
        return nivel;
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
            return true; // Encontrado en el ambito actual
        } else if (tablaPadre != null) {
            return tablaPadre.yaDeclarado(lexema); // Buscar en el ambito padre
        } else {
            return false; // No encontrado en ningun ambito
        }
    }
}
