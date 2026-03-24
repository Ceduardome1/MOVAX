//INTERFAZ PARA AGRUPAR LA EJECUCION DE EXPRESIONES Y BLOQUES
package com.compiler.models.traduccion;
import com.interaction.contextual.ExpresionContext;

public abstract class Instruccion {
   protected ExpresionContext contexto;

   public Instruccion( ExpresionContext contexto ) {
       this.contexto = contexto;
   }
    public ExpresionContext getContexto() {
        return contexto;
    }
    public void setContexto(ExpresionContext contexto) {
        this.contexto = contexto;
    }
}