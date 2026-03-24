package com.vm.logic.data;
import com.vm.logic.code.types.SegmenType;
import com.vm.interfaces.Segmento;

import java.util.BitSet;

public class Pila extends Segmento {

    public Pila(SegmenType tipo, BitSet direccion) {
        super(tipo, direccion);
    }

}
