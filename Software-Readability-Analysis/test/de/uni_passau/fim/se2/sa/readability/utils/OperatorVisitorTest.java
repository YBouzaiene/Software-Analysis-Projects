package de.uni_passau.fim.se2.sa.readability.utils;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.InstanceOfExpr;
import com.github.javaparser.ast.expr.UnaryExpr;

import de.uni_passau.fim.se2.sa.readability.utils.OperatorVisitor.OperatorType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class OperatorVisitorTest {

    private OperatorVisitor visitor;
    private JavaParser parser;

    @BeforeEach
    void setUp() {
        visitor = new OperatorVisitor();
        parser = new JavaParser();
    }

    private Map<OperatorType, Integer> getOperatorsForMethod(String code) {
        CompilationUnit cu = parser.parse(code).getResult().get();
        MethodDeclaration method = cu.findFirst(MethodDeclaration.class).get();
        OperatorVisitor testVisitor = new OperatorVisitor();
        method.accept(testVisitor, null);
        return testVisitor.getOperatorsPerMethod();
    }

    @Test
    void testEmptyMethod() {
        String code = "class Test { void method() { } }";
        Map<OperatorType, Integer> operators = getOperatorsForMethod(code);
        assertTrue(operators.isEmpty());
    }

    @Test
    void testAssignmentOperators() {
        String code = "class Test { void method() { x = 5; y += 10; z -= 3; } }";
        Map<OperatorType, Integer> operators = getOperatorsForMethod(code);
        
        assertEquals(3, operators.get(OperatorType.ASSIGNMENT));
    }

    @Test
    void testVariableDeclarators() {
        String code = "class Test { void method() { int x = 5; String s = \"hello\"; boolean flag; } }";
        Map<OperatorType, Integer> operators = getOperatorsForMethod(code);
        
        assertEquals(3, operators.get(OperatorType.ASSIGNMENT)); // All declarations count as assignments
    }

    @Test
    void testBinaryOperators() {
        String code = "class Test { void method() { int result = a + b - c * d / e % f; } }";
        Map<OperatorType, Integer> operators = getOperatorsForMethod(code);
        
        assertEquals(1, operators.get(OperatorType.ASSIGNMENT)); // int result = ...
        assertEquals(5, operators.get(OperatorType.BINARY)); // +, -, *, /, %
    }

    @Test
    void testLogicalBinaryOperators() {
        String code = "class Test { void method() { boolean result = a && b || c == d != e < f > g <= h >= i; } }";
        Map<OperatorType, Integer> operators = getOperatorsForMethod(code);
        
        assertEquals(1, operators.get(OperatorType.ASSIGNMENT));
        assertEquals(8, operators.get(OperatorType.BINARY)); // &&, ||, ==, !=, <, >, <=, >=
    }

    @Test
    void testUnaryOperators() {
        String code = "class Test { void method() { int x = -y; ++z; w--; boolean flag = !condition; } }";
        Map<OperatorType, Integer> operators = getOperatorsForMethod(code);
        
        assertEquals(2, operators.get(OperatorType.ASSIGNMENT)); // int x = ..., boolean flag = ...
        assertEquals(4, operators.get(OperatorType.UNARY)); // -, ++, --, !
    }

    @Test
    void testConditionalOperators() {
        String code = "class Test { void method() { int x = a > b ? 1 : 2; int y = c ? d : e ? f : g; } }";
        Map<OperatorType, Integer> operators = getOperatorsForMethod(code);
        
        assertEquals(2, operators.get(OperatorType.ASSIGNMENT));
        assertEquals(1, operators.get(OperatorType.BINARY)); // >
        assertEquals(3, operators.get(OperatorType.CONDITIONAL)); // Two ternary operators
    }

    @Test
    void testInstanceOfOperators() {
        String code = "class Test { void method() { boolean result = obj instanceof String; if(x instanceof Integer) { } } }";
        Map<OperatorType, Integer> operators = getOperatorsForMethod(code);
        
        assertEquals(1, operators.get(OperatorType.ASSIGNMENT));
        assertEquals(2, operators.get(OperatorType.TYPE_COMPARISON)); // Two instanceof
    }

    @Test
    void testMixedOperators() {
        String code = 
            "class Test { void method() { " +
            "int x = 5; " +                          // ASSIGNMENT
            "int y = a + b; " +                      // ASSIGNMENT, BINARY
            "boolean flag = !condition; " +          // ASSIGNMENT, UNARY
            "String result = obj instanceof String ? \"yes\" : \"no\"; " + // ASSIGNMENT, TYPE_COMPARISON, CONDITIONAL
            "++counter; " +                          // UNARY
            "} }";
        
        Map<OperatorType, Integer> operators = getOperatorsForMethod(code);
        
        assertEquals(4, operators.get(OperatorType.ASSIGNMENT));
        assertEquals(1, operators.get(OperatorType.BINARY));
        assertEquals(2, operators.get(OperatorType.UNARY));
        assertEquals(1, operators.get(OperatorType.CONDITIONAL));
        assertEquals(1, operators.get(OperatorType.TYPE_COMPARISON));
    }

    @Test
    void testComplexExpression() {
        String code = 
            "class Test { void method() { " +
            "int result = (a > b && c < d) ? ++x : --y + z * w; " +
            "} }";
        
        Map<OperatorType, Integer> operators = getOperatorsForMethod(code);
        
        assertEquals(1, operators.get(OperatorType.ASSIGNMENT)); // result =
        assertEquals(5, operators.get(OperatorType.BINARY)); // >, &&, <, +, *
        assertEquals(2, operators.get(OperatorType.UNARY)); // ++, --
        assertEquals(1, operators.get(OperatorType.CONDITIONAL)); // ?:
    }

    @Test
    void testBitwiseOperators() {
        String code = "class Test { void method() { int result = a & b | c ^ d << e >> f >>> g; } }";
        Map<OperatorType, Integer> operators = getOperatorsForMethod(code);
        
        assertEquals(1, operators.get(OperatorType.ASSIGNMENT));
        assertEquals(6, operators.get(OperatorType.BINARY)); // &, |, ^, <<, >>, >>>
    }

    @Test
    void testGetOperatorsPerMethodInitialState() {
        Map<OperatorType, Integer> operators = visitor.getOperatorsPerMethod();
        assertTrue(operators.isEmpty());
    }

    @Test
    void testIncrementOperatorFunctionality() {
        String code = "class Test { void method() { x = y = z = 1; } }";
        Map<OperatorType, Integer> operators = getOperatorsForMethod(code);
        
        // Three assignment operations
        assertEquals(3, operators.get(OperatorType.ASSIGNMENT));
    }

    @Test
    void testNestedConditionals() {
        String code = "class Test { void method() { int x = a ? b ? c : d : e ? f : g; } }";
        Map<OperatorType, Integer> operators = getOperatorsForMethod(code);
        
        assertEquals(1, operators.get(OperatorType.ASSIGNMENT));
        assertEquals(3, operators.get(OperatorType.CONDITIONAL)); // Three ternary operators
    }

    @Test
    void testArrayOperations() {
        String code = "class Test { void method() { int[] arr = new int[5]; arr[0] = 10; int x = arr[1] + arr[2]; } }";
        Map<OperatorType, Integer> operators = getOperatorsForMethod(code);
        
        assertEquals(3, operators.get(OperatorType.ASSIGNMENT)); // arr declaration, arr[0] =, int x =
        assertEquals(1, operators.get(OperatorType.BINARY)); // +
    }

    @Test
    void testStringConcatenation() {
        String code = "class Test { void method() { String msg = \"Hello\" + \" \" + \"World\"; } }";
        Map<OperatorType, Integer> operators = getOperatorsForMethod(code);
        
        assertEquals(1, operators.get(OperatorType.ASSIGNMENT));
        assertEquals(2, operators.get(OperatorType.BINARY)); // Two + operators
    }

    @Test
    void testCompoundAssignments() {
        String code = "class Test { void method() { x += 5; y -= 3; z *= 2; w /= 4; v %= 6; } }";
        Map<OperatorType, Integer> operators = getOperatorsForMethod(code);
        
        assertEquals(5, operators.get(OperatorType.ASSIGNMENT)); // All compound assignments
    }

    @Test
    void testMultipleInstanceOf() {
        String code = 
            "class Test { void method() { " +
            "if(obj instanceof String && data instanceof Integer) { " +
            "result = item instanceof Object; " +
            "} } }";
        
        Map<OperatorType, Integer> operators = getOperatorsForMethod(code);
        
        assertEquals(1, operators.get(OperatorType.ASSIGNMENT));
        assertEquals(1, operators.get(OperatorType.BINARY)); // &&
        assertEquals(3, operators.get(OperatorType.TYPE_COMPARISON)); // Three instanceof
    }
    @Test
    void testOperatorVisitorSuperCallRemoval() {
        OperatorVisitor visitor = new OperatorVisitor();
        
        InstanceOfExpr instanceOfExpr = new InstanceOfExpr();
        visitor.visit(instanceOfExpr, null);
        
        UnaryExpr unaryExpr = new UnaryExpr();
        visitor.visit(unaryExpr, null);
        
        // Verify operators are counted
        assertFalse(visitor.getOperatorsPerMethod().isEmpty());
    }
}
