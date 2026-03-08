// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.exp4j;

import de.slikey.exp4j.tokenizer.NumberToken;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.ExecutorService;
import de.slikey.exp4j.operator.Operator;
import de.slikey.exp4j.function.Function;
import java.util.List;
import de.slikey.exp4j.tokenizer.OperatorToken;
import de.slikey.exp4j.tokenizer.FunctionToken;
import de.slikey.exp4j.tokenizer.VariableToken;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Collections;
import java.util.HashMap;
import java.util.Set;
import java.util.Map;
import de.slikey.exp4j.tokenizer.Token;

public class Expression
{
    private final Token[] tokens;
    private final Map<String, Double> variables;
    private final Set<String> userFunctionNames;
    
    Expression(final Token[] tokens) {
        this.tokens = tokens;
        this.variables = new HashMap<String, Double>(4);
        this.userFunctionNames = Collections.emptySet();
    }
    
    Expression(final Token[] tokens, final Set<String> userFunctionNames) {
        this.tokens = tokens;
        this.variables = new HashMap<String, Double>(4);
        this.userFunctionNames = userFunctionNames;
    }
    
    public Expression setVariable(final String name, final double value) {
        this.checkVariableName(name);
        this.variables.put(name, value);
        return this;
    }
    
    private void checkVariableName(final String name) {
        if (this.userFunctionNames.contains(name)) {
            throw new IllegalArgumentException("The setVariable name '" + name + "' is invalid. Since there exists a function with the same name");
        }
    }
    
    public Expression setVariables(final Map<String, Double> variables) {
        for (final Map.Entry<String, Double> v : variables.entrySet()) {
            this.setVariable(v.getKey(), v.getValue());
        }
        return this;
    }
    
    public ValidationResult validate(final boolean checkVariablesSet) {
        final List<String> errors = new ArrayList<String>(0);
        if (checkVariablesSet) {
            for (final Token t : this.tokens) {
                if (t.getType() == 6) {
                    final String var = ((VariableToken)t).getName();
                    if (!this.variables.containsKey(var)) {
                        errors.add("The setVariable '" + var + "' has not been set");
                    }
                }
            }
        }
        int count = 0;
        for (final Token tok : this.tokens) {
            switch (tok.getType()) {
                case 1:
                case 6: {
                    ++count;
                    break;
                }
                case 3: {
                    final Function func = ((FunctionToken)tok).getFunction();
                    final int argsNum = func.getNumArguments();
                    if (argsNum > count) {
                        errors.add("Not enough arguments for '" + func.getName() + "'");
                    }
                    if (argsNum > 1) {
                        count -= argsNum - 1;
                        break;
                    }
                    break;
                }
                case 2: {
                    final Operator op = ((OperatorToken)tok).getOperator();
                    if (op.getNumOperands() == 2) {
                        --count;
                        break;
                    }
                    break;
                }
            }
            if (count < 1) {
                errors.add("Too many operators");
                return new ValidationResult(false, errors);
            }
        }
        if (count > 1) {
            errors.add("Too many operands");
        }
        return (errors.size() == 0) ? ValidationResult.SUCCESS : new ValidationResult(false, errors);
    }
    
    public ValidationResult validate() {
        return this.validate(true);
    }
    
    public Future<Double> evaluateAsync(final ExecutorService executor) {
        return executor.submit((Callable<Double>)new Callable<Double>() {
            @Override
            public Double call() throws Exception {
                return Expression.this.evaluate();
            }
        });
    }
    
    public double evaluate() {
        final ArrayStack output = new ArrayStack();
        for (int i = 0; i < this.tokens.length; ++i) {
            final Token t = this.tokens[i];
            if (t.getType() == 1) {
                output.push(((NumberToken)t).getValue());
            }
            else if (t.getType() == 6) {
                final String name = ((VariableToken)t).getName();
                final Double value = this.variables.get(name);
                if (value == null) {
                    throw new IllegalArgumentException("No value has been set for the setVariable '" + name + "'.");
                }
                output.push(value);
            }
            else if (t.getType() == 2) {
                final OperatorToken op = (OperatorToken)t;
                if (output.size() < op.getOperator().getNumOperands()) {
                    throw new IllegalArgumentException("Invalid number of operands available for '" + op.getOperator().getSymbol() + "' operator");
                }
                if (op.getOperator().getNumOperands() == 2) {
                    final double rightArg = output.pop();
                    final double leftArg = output.pop();
                    output.push(op.getOperator().apply(leftArg, rightArg));
                }
                else if (op.getOperator().getNumOperands() == 1) {
                    final double arg = output.pop();
                    output.push(op.getOperator().apply(arg));
                }
            }
            else if (t.getType() == 3) {
                final FunctionToken func = (FunctionToken)t;
                if (output.size() < func.getFunction().getNumArguments()) {
                    throw new IllegalArgumentException("Invalid number of arguments available for '" + func.getFunction().getName() + "' function");
                }
                final double[] args = new double[func.getFunction().getNumArguments()];
                for (int j = 0; j < func.getFunction().getNumArguments(); ++j) {
                    args[j] = output.pop();
                }
                output.push(func.getFunction().apply(this.reverseInPlace(args)));
            }
        }
        if (output.size() > 1) {
            throw new IllegalArgumentException("Invalid number of items on the output queue. Might be caused by an invalid number of arguments for a function.");
        }
        return output.pop();
    }
    
    private double[] reverseInPlace(final double[] args) {
        for (int len = args.length, i = 0; i < len / 2; ++i) {
            final double tmp = args[i];
            args[i] = args[len - i - 1];
            args[len - i - 1] = tmp;
        }
        return args;
    }
}
