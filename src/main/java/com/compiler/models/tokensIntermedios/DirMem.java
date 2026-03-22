package com.compiler.models.tokensIntermedios;

import com.vm.logic.data.Segmento;

import java.util.BitSet;

public class DirMem implements OperandoIR {

     protected BitSet direccion;
     private Segmento segmento;

     public DirMem( BitSet direccion ) {
        this( null, direccion);
     }

     public DirMem( Segmento segmento, BitSet direccion ) {
        this.direccion = direccion;
        this.segmento = segmento;
     }

     public Segmento getSegmento() {
         return segmento;
     }

     @Override
     public String toBinary() {
         return String.format("[ %s : %s ]", segmento.toBinaryDir(), direccion.toString() );
     }

     @Override
     public String toHex() {
         return null;
     }

}