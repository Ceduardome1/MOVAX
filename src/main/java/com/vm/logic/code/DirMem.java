package com.vm.logic.code;
import com.vm.interfaces.Operable;
import com.vm.interfaces.Segmento;
import java.util.BitSet;

public class DirMem implements Operable {

     protected BitSet desplazamiento;
     private Segmento segmento; //<- SE DEBE ESTABLECER DURANTE LA TRADUCCION A CODIGO INTERMEDIO.

     public DirMem( BitSet direccion ) {
        this( null, direccion);
     }

     public DirMem( Segmento segmento, BitSet desplazamiento ) {
        this.desplazamiento = desplazamiento;
        this.segmento = segmento;
     }

     public Segmento getSegmento() {
         return segmento;
     }

     @Override
     public String toBinary() {
         return String.format("[ %s : %s ]", segmento.toBinaryDir(), desplazamiento.toString() );
     }

     @Override
     public String toHex() {
         return null;
     }

}