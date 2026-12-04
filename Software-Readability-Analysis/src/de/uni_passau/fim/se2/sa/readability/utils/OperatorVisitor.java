package de.uni_passau.fim.se2.sa.readability.utils;

import com.github.javaparser.ast.expr.BinaryExpr;
import com.github.javaparser.ast.expr.ConditionalExpr;
import com.github.javaparser.ast.expr.UnaryExpr;
import com.github.javaparser.ast.expr.InstanceOfExpr;
import com.github.javaparser.ast.expr.AssignExpr;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;
import com.github.javaparser.ast.body.VariableDeclarator;

import java.util.HashMap;
import java.util.Map;

public class OperatorVisitor extends VoidVisitorAdapter<Void> {

    public enum OperatorType {
        ASSIGNMENT,         // x=y
        BINARY,             // x+y
        UNARY,              // -x, ++x
        CONDITIONAL,        // ?
        TYPE_COMPARISON,    // instanceof
    }

    /**
     * Maps operator types to the number of their occurrences in the given code snippet.
     */
    private final Map<OperatorType, Integer> operatorsPerMethod;

    public OperatorVisitor() {
        operatorsPerMethod = new HashMap<>();
    }
    @Override
    public void visit(AssignExpr n, Void arg) {
        incrementOperator(OperatorType.ASSIGNMENT);
        super.visit(n, arg);
    }

    @Override
    public void visit(VariableDeclarator n, Void arg) {
        // Count variable declarations as assignments
        incrementOperator(OperatorType.ASSIGNMENT);
        super.visit(n, arg);
    }

    @Override
    public void visit(BinaryExpr n, Void arg) {
        incrementOperator(OperatorType.BINARY);
        super.visit(n, arg);
    }

    @Override
    public void visit(UnaryExpr n, Void arg) {
        incrementOperator(OperatorType.UNARY);
        super.visit(n, arg);
    }

    @Override
    public void visit(ConditionalExpr n, Void arg) {
        incrementOperator(OperatorType.CONDITIONAL);
        super.visit(n, arg);
    }

    @Override
    public void visit(InstanceOfExpr n, Void arg) {
        incrementOperator(OperatorType.TYPE_COMPARISON);
        super.visit(n, arg);
    }

    private void incrementOperator(OperatorType type) {
        int count = operatorsPerMethod.getOrDefault(type, 0);
        operatorsPerMethod.put(type, count + 1);
    }

    public Map<OperatorType, Integer> getOperatorsPerMethod() {
        return operatorsPerMethod;
    }
}
