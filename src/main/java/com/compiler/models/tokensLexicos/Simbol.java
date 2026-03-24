package com.compiler.models.tokensLexicos;
import com.interaction.contextual.types.DataType;
import com.interaction.contextual.types.FormatType;
import com.vm.logic.data.toks.SimboloIR;

public class Simbol extends TokenValor {

    private SimboloIR representacionIntermedia; //AQUI SE ENCUENTRA SU VALOR EN CASO DE SER INICIALIZADO.
    private boolean initialized;

    public Simbol( Token token, DataType dataType ) {
        super( token, dataType, FormatType.SIMBOLO );
        initialized = false;
    }

    public Simbol( TokenValor valor ) {
        super( valor );
        this.representacionIntermedia = null;
    }

    public  void setValor(SimboloIR simboloIR) { this.representacionIntermedia = simboloIR; }
    private SimboloIR getValor() {
        return representacionIntermedia;
    }

    public boolean isInitialized() {
        return initialized;
    }
    public void setInitialized(boolean initialized) {
        this.initialized = initialized;
    }

}