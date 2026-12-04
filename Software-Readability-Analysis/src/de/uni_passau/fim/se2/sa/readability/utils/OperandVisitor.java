package de.uni_passau.fim.se2.sa.readability.utils;

import com.github.javaparser.ast.expr.*;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.VariableDeclarator;

import java.util.HashMap;
import java.util.Map;

public class OperandVisitor extends VoidVisitorAdapter<Void> {
    
    /**
     * Maps operand names to the number of their occurrences in the given code snippet.
     */
    private final Map<String, Integer> operandsPerMethod;

    public OperandVisitor() {
        operandsPerMethod = new HashMap<>();
    }


    @Override
    public void visit(IntegerLiteralExpr n, Void arg) {
        addOperand(n.getValue());
        super.visit(n, arg);
    }

    @Override
    public void visit(SimpleName n, Void arg) {
        addOperand(n.getIdentifier());
        super.visit(n, arg);
    }

    @Override
    public void visit(StringLiteralExpr n, Void arg) {
        String value = n.getValue();
        if (value.equalsIgnoreCase("null")) {
            addOperand("null");
        } else {
            addOperand(value);
        }
        super.visit(n, arg);
    }

    @Override
    public void visit(BooleanLiteralExpr n, Void arg) {
        addOperand(String.valueOf(n.getValue()));
        super.visit(n, arg);
    }

    @Override
    public void visit(CharLiteralExpr n, Void arg) {
        addOperand(n.getValue());
        super.visit(n, arg);
    }

    @Override
    public void visit(DoubleLiteralExpr n, Void arg) {
        addOperand(n.getValue());
        super.visit(n, arg);
    }

    @Override
    public void visit(LongLiteralExpr n, Void arg) {
        addOperand(n.getValue());
        super.visit(n, arg);
    }

    @Override
    public void visit(NullLiteralExpr n, Void arg) {
        addOperand("null");
        super.visit(n, arg);
    }

    private void addOperand(String operand) {
        operandsPerMethod.merge(operand, 1, Integer::sum);
    }

    public Map<String, Integer> getOperandsPerMethod() {
        return operandsPerMethod;
    }
}

