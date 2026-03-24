/*
    PUEDE CONTENER VALORES o DIRECCIONES DE MEMORIA
    -> DEPENDE del tipo de segmento:
  .CODE:
  - SIMBOLOIR -> DIR. MEM.
  - VALORIR -> VALOR PLANO.

  .DATA:
  - VALORIR -> VALOR PLANO

  .STACK:
  - VALORIR -> VALOR PLANO
 */


package com.vm.interfaces;

import com.vm.logic.code.types.SegmenType;
import com.core.dsa.ListaDoble;
import java.util.BitSet;

public class Segmento {

    private final SegmenType tipo;
//ID SEGMENTO:
    private final BitSet direccion;
    private final ListaDoble<Direccionable> datos;

    public Segmento( SegmenType tipo, BitSet direccion ) {
        this.tipo = tipo;
        this.direccion = direccion;
        this.datos = new ListaDoble<>();
    }

    public SegmenType getTipo() {
        return tipo;
    }
    public BitSet getDireccion() {
        return direccion;
    }
    public String toBinaryDir() {
        return direccion.toString();
    }
    public String toHexDir() {
        return null;
    }

}