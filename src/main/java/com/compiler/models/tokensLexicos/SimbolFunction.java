package com.compiler.models.tokensLexicos;

import java.util.List;

import com.compiler.engine.models.Parametro;
import com.compiler.models.Bloque;
import com.compiler.models.tokensLexicos.types.DataType;

public class SimbolFunction extends Simbol {

    private List<Parametro> params;
    private boolean declared;
    private boolean defined;

    private Bloque  bloque;

    public SimbolFunction(Token token, DataType dataType, List<Parametro> params) {
        this(token, dataType, params, true, true);
    }

    public SimbolFunction(Token token, DataType dataType, List<Parametro> params, boolean declared, boolean defined) {
        super(token, dataType);
        this.params = params;
        this.declared = declared;
        this.defined = defined;
        this.bloque = bloque;
    }

    public void setBloque(Bloque bloque) {
        this.bloque = bloque;
    }

    public Bloque getBloque() {
        return bloque;
    }

    public List<Parametro> getParams() {
        return params;
    }

    public boolean isDeclared() {
        return declared;
    }

    public boolean isDefined() {
        return defined;
    }

    public void setDefined(boolean defined) {
        this.defined = defined;
    }

    // Verificar si la firma de esta función coincide con el tipo de retorno y lista de parámetros dada
    public boolean sameSignature(DataType returnType, List<Parametro> otherParams) {
        if (returnType != getDataType()) 
            return false;
        
        if (otherParams == null) 
            return params.isEmpty() || params == null;
        
        if (params.size() != otherParams.size())
            return false;
        
        for (int i = 0; i < params.size(); i++) { // comparar tipo de cada parametro
            DataType a = this.params.get(i).getTipo();
            DataType b = otherParams.get(i).getTipo();

            if (a != b) 
                return false;
        }
        
        return true;
    }
}
