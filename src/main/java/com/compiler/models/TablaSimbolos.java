package com.compiler.models;

import com.compiler.models.tokensLexicos.Simbolo;

import java.util.LinkedHashMap;

public class TablaSimbolos {
    private LinkedHashMap<String, Simbolo> simbolos; // Mantiene el orden de inserción
    private TablaSimbolos tablaPadre; // Para manejar ámbitos anidados

    public TablaSimbolos() {
        simbolos = new LinkedHashMap<>();
    }

    public void InsertarSimbolo(Simbolo s) {
        simbolos.put(s.getNombre(), s);
    }

    public LinkedHashMap< String, Simbolo > getTabla() {
        return simbolos;
    }

    public String toString() {
       String salida = "\n-- Tabla de Símbolos --";
            for (Simbolo s : simbolos.values())
                salida += s.getNombre() + " -> " + s.getTipo() + " = " + s.getValor() +"\n";
        return salida;
    }

<<<<<<< HEAD
}
=======
    public TablaSimbolos getTablaPadre() {
        return tablaPadre;
    }

    public void setTablaPadre(TablaSimbolos tablaPadre) {
        this.tablaPadre = tablaPadre;
    }

    public TablaSimbolos getTablaPadre() {
        return tablaPadre;
    }

    public void setTablaPadre(TablaSimbolos tablaPadre) {
        this.tablaPadre = tablaPadre;
    }
}
>>>>>>> bb90f17 (unificar como Bloques para manejar cambios en el scope, e intento chafa de empezar el semantico)
