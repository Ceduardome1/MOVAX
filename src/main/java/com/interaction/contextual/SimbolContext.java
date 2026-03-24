package com.interaction.contextual;

import com.compiler.models.tokensLexicos.Simbol;

public class SimbolContext extends DataContext {

    private final String id;

    public SimbolContext(Simbol simbol) {
        super( simbol );
        this.id = simbol.getId();
    }

    public String getId() {
        return id;
    }

}