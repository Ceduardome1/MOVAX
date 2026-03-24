//Orden de ejecucion de expresiones y bloques
package com.compiler.models.traduccion;
import com.interaction.contextual.ExpresionContext;
import com.core.dsa.ListaDoble;

public class Operacion extends Instruccion {

    private ListaDoble<Instruccion> expresiones;
    private Operacion superior;

    public Operacion( ExpresionContext contexto ) {
        super(contexto);
        superior = null;
        expresiones = new ListaDoble<>();
    }

    public void setSuperior( Operacion superior ) {
        this.superior = superior;
    }

    public Operacion getSuperior() {
        return  superior;
    }

    public void addInstruccion( Instruccion instruccion ) {
        expresiones.MeterFin(instruccion);
    }

}