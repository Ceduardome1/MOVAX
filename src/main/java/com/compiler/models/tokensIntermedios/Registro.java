package com.compiler.models.tokensIntermedios;

import com.compiler.models.tokensIntermedios.types.RegType;
import com.core.reglasNegocio.Arquitectura;

import java.util.BitSet;

public class Registro implements OperandoIR {

    private RegType tipoReg;
    private final SubRegistro partes[]; //ALTERAR PARTES DEL REGISTRO A VOLUNTAD

    private Registro(RegType tipoReg, BitSet valor ) {
         this.tipoReg = tipoReg;
         partes = new SubRegistro [ Arquitectura.getRegTamBytes() ];
             for (int i = 0; i < partes.length; i++)
                 partes[i] = new SubRegistro( i, (i + 1) * 8 );
        this.tipoReg = tipoReg;
    }

    private void bloquearParte( int i ){
            for( ; i<partes.length; i-- )
                partes[i].bloquear();
    }

    private void desbloquearParte( int i ){
         for( ; i<partes.length; i++ )
                partes[i].desbloquear();
    }

    //AUN NO DECIDO ESTA CONVERSION:
    @Override
    public String toBinary() {
        return "";
    }
    @Override
    public String toHex() {
        return "";
    }

}
