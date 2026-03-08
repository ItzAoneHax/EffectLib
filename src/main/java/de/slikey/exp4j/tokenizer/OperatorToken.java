// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.exp4j.tokenizer;

import de.slikey.exp4j.operator.Operator;

public class OperatorToken extends Token
{
    private final Operator operator;
    
    public OperatorToken(final Operator op) {
        super(2);
        if (op == null) {
            throw new IllegalArgumentException("Operator is unknown for token.");
        }
        this.operator = op;
    }
    
    public Operator getOperator() {
        return this.operator;
    }
}
