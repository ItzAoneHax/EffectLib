// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.exp4j.tokenizer;

import de.slikey.exp4j.function.Function;

public class FunctionToken extends Token
{
    private final Function function;
    
    public FunctionToken(final Function function) {
        super(3);
        this.function = function;
    }
    
    public Function getFunction() {
        return this.function;
    }
}
