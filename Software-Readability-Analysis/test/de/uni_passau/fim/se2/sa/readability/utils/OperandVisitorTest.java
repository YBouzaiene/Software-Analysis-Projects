package de.uni_passau.fim.se2.sa.readability.utils;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.BinaryExpr;
import com.github.javaparser.ast.expr.BooleanLiteralExpr;
import com.github.javaparser.ast.expr.CharLiteralExpr;
import com.github.javaparser.ast.expr.DoubleLiteralExpr;
import com.github.javaparser.ast.expr.IntegerLiteralExpr;
import com.github.javaparser.ast.expr.LongLiteralExpr;
import com.github.javaparser.ast.expr.NullLiteralExpr;
import com.github.javaparser.ast.expr.StringLiteralExpr;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class OperandVisitorTest {

    private OperandVisitor visitor;
    private JavaParser parser;

    @BeforeEach
    void setUp() {
        visitor = new OperandVisitor();
        parser = new JavaParser();
    }

    private Map<String, Integer> getOperandsForMethod(String code) {
        CompilationUnit cu = parser.parse(code).getResult().get();
        MethodDeclaration method = cu.findFirst(MethodDeclaration.class).get();
        OperandVisitor testVisitor = new OperandVisitor();
        method.accept(testVisitor, null);
        return testVisitor.getOperandsPerMethod();
    }


    @Test
    void testIntegerLiterals() {
        String code = "class Test { void method() { int x = 5; int y = 10; int z = 5; } }";
        Map<String, Integer> operands = getOperandsForMethod(code);

        assertEquals(2, operands.get("5")); // appears twice
        assertEquals(1, operands.get("10"));
        assertEquals(1, operands.get("x"));
        assertEquals(1, operands.get("y"));
        assertEquals(1, operands.get("z"));
    }

    @Test
    void testSimpleNames() {
        String code = "class Test { void method() { int x = y + z; x = y; } }";
        Map<String, Integer> operands = getOperandsForMethod(code);

        assertEquals(2, operands.get("x")); // appears twice
        assertEquals(2, operands.get("y")); // appears twice
        assertEquals(1, operands.get("z"));
    }

    @Test
    void testStringLiterals() {
        String code = "class Test { void method() { String a = \"hello\"; String b = \"world\"; String c = \"hello\"; } }";
        Map<String, Integer> operands = getOperandsForMethod(code);

        assertEquals(2, operands.get("hello")); // appears twice
        assertEquals(1, operands.get("world"));
        assertEquals(1, operands.get("a"));
        assertEquals(1, operands.get("b"));
        assertEquals(1, operands.get("c"));
    }

    @Test
    void testStringLiteralWithNull() {
        String code = "class Test { void method() { String a = \"null\"; String b = \"NULL\"; } }";
        Map<String, Integer> operands = getOperandsForMethod(code);

        assertEquals(2, operands.get("null")); // both "null" and "NULL" become "null"
        assertEquals(1, operands.get("a"));
        assertEquals(1, operands.get("b"));
    }

    @Test
    void testBooleanLiterals() {
        String code = "class Test { void method() { boolean a = true; boolean b = false; boolean c = true; } }";
        Map<String, Integer> operands = getOperandsForMethod(code);

        assertEquals(2, operands.get("true")); // appears twice
        assertEquals(1, operands.get("false"));
        assertEquals(1, operands.get("a"));
        assertEquals(1, operands.get("b"));
        assertEquals(1, operands.get("c"));
    }

    @Test
    void testCharLiterals() {
        String code = "class Test { void method() { char a = 'x'; char b = 'y'; char c = 'x'; } }";
        Map<String, Integer> operands = getOperandsForMethod(code);

        assertEquals(2, operands.get("x")); // appears twice
        assertEquals(1, operands.get("y"));
        assertEquals(1, operands.get("a"));
        assertEquals(1, operands.get("b"));
        assertEquals(1, operands.get("c"));
    }

    @Test
    void testDoubleLiterals() {
        String code = "class Test { void method() { double a = 3.14; double b = 2.71; double c = 3.14; } }";
        Map<String, Integer> operands = getOperandsForMethod(code);

        assertEquals(2, operands.get("3.14")); // appears twice
        assertEquals(1, operands.get("2.71"));
        assertEquals(1, operands.get("a"));
        assertEquals(1, operands.get("b"));
        assertEquals(1, operands.get("c"));
    }

    @Test
    void testLongLiterals() {
        String code = "class Test { void method() { long a = 100L; long b = 200L; long c = 100L; } }";
        Map<String, Integer> operands = getOperandsForMethod(code);

        assertEquals(2, operands.get("100L")); // appears twice
        assertEquals(1, operands.get("200L"));
        assertEquals(1, operands.get("a"));
        assertEquals(1, operands.get("b"));
        assertEquals(1, operands.get("c"));
    }

    @Test
    void testNullLiterals() {
        String code = "class Test { void method() { Object a = null; Object b = null; } }";
        Map<String, Integer> operands = getOperandsForMethod(code);

        assertEquals(2, operands.get("null")); // appears twice
        assertEquals(1, operands.get("a"));
        assertEquals(1, operands.get("b"));
    }

    @Test
    void testMixedOperands() {
        String code =
                "class Test { void method() { " +
                        "int x = 5; " +
                        "String s = \"hello\"; " +
                        "boolean flag = true; " +
                        "char c = 'A'; " +
                        "double d = 3.14; " +
                        "long l = 100L; " +
                        "Object obj = null; " +
                        "} }";

        Map<String, Integer> operands = getOperandsForMethod(code);

        assertEquals(1, operands.get("5"));
        assertEquals(1, operands.get("hello"));
        assertEquals(1, operands.get("true"));
        assertEquals(1, operands.get("A"));
        assertEquals(1, operands.get("3.14"));
        assertEquals(1, operands.get("100L"));
        assertEquals(1, operands.get("null"));
        assertEquals(1, operands.get("x"));
        assertEquals(1, operands.get("s"));
        assertEquals(1, operands.get("flag"));
        assertEquals(1, operands.get("c"));
        assertEquals(1, operands.get("d"));
        assertEquals(1, operands.get("l"));
        assertEquals(1, operands.get("obj"));
    }

    @Test
    void testComplexExpression() {
        String code =
                "class Test { void method() { " +
                        "int result = x + y * 2 + x; " +
                        "String msg = \"Error: \" + code + \" found\"; " +
                        "} }";

        Map<String, Integer> operands = getOperandsForMethod(code);

        assertEquals(2, operands.get("x")); // appears twice
        assertEquals(1, operands.get("y"));
        assertEquals(1, operands.get("2"));
        assertEquals(1, operands.get("result"));
        assertEquals(1, operands.get("Error: "));
        assertEquals(1, operands.get(" found"));
        assertEquals(1, operands.get("code"));
        assertEquals(1, operands.get("msg"));
    }

    @Test
    void testGetOperandsPerMethodInitialState() {
        Map<String, Integer> operands = visitor.getOperandsPerMethod();
        assertTrue(operands.isEmpty());
    }

    @Test
    void testAddOperandFunctionality() {
        String code = "class Test { void method() { int a = 1; int b = 1; } }";
        Map<String, Integer> operands = getOperandsForMethod(code);

        // Test that the merge functionality works correctly
        assertEquals(2, operands.get("1")); // merged count
        assertEquals(1, operands.get("a"));
        assertEquals(1, operands.get("b"));
    }

    @Test
    void testSpecialCharacters() {
        String code = "class Test { void method() { char newline = '\\n'; char tab = '\\t'; } }";
        Map<String, Integer> operands = getOperandsForMethod(code);

        assertEquals(1, operands.get("\\n"));
        assertEquals(1, operands.get("\\t"));
        assertEquals(1, operands.get("newline"));
        assertEquals(1, operands.get("tab"));
    }
    @Test
    void testOperandVisitorSuperCallRemoval() {
        OperandVisitor visitor = new OperandVisitor();
        
        // Test with nested structures to ensure super.visit() is called
        BooleanLiteralExpr boolExpr = new BooleanLiteralExpr(true);
        visitor.visit(boolExpr, null);
        
        CharLiteralExpr charExpr = new CharLiteralExpr('a');
        visitor.visit(charExpr, null);
        
        DoubleLiteralExpr doubleExpr = new DoubleLiteralExpr(1.0);
        visitor.visit(doubleExpr, null);
        
        // Verify operands are counted correctly
        assertFalse(visitor.getOperandsPerMethod().isEmpty());
    }

    @Test
    void testSuperVisitIsCalledForNestedLiterals() {
        OperandVisitor visitor = new OperandVisitor();

        // IntegerLiteralExpr nested in a BinaryExpr
        BinaryExpr binExpr = new BinaryExpr(
            new IntegerLiteralExpr("1"),
            new IntegerLiteralExpr("2"),
            BinaryExpr.Operator.PLUS
        );
        binExpr.accept(visitor, null);
        Map<String, Integer> operands = visitor.getOperandsPerMethod();
        assertEquals(1, operands.get("1"));
        assertEquals(1, operands.get("2"));

        // BooleanLiteralExpr nested in a ConditionalExpr
        com.github.javaparser.ast.expr.ConditionalExpr condExpr =
            new com.github.javaparser.ast.expr.ConditionalExpr(
                new BooleanLiteralExpr(true),
                new BooleanLiteralExpr(false),
                new BooleanLiteralExpr(true)
            );
        visitor = new OperandVisitor();
        condExpr.accept(visitor, null);
        operands = visitor.getOperandsPerMethod();
        assertEquals(2, operands.get("true"));
        assertEquals(1, operands.get("false"));

        // CharLiteralExpr nested in a BinaryExpr
        BinaryExpr charBinExpr = new BinaryExpr(
            new CharLiteralExpr('a'),
            new CharLiteralExpr('b'),
            BinaryExpr.Operator.PLUS
        );
        visitor = new OperandVisitor();
        charBinExpr.accept(visitor, null);
        operands = visitor.getOperandsPerMethod();
        assertEquals(1, operands.get("a"));
        assertEquals(1, operands.get("b"));

        // DoubleLiteralExpr nested in a BinaryExpr
        BinaryExpr doubleBinExpr = new BinaryExpr(
            new DoubleLiteralExpr("1.1"),
            new DoubleLiteralExpr("2.2"),
            BinaryExpr.Operator.PLUS
        );
        visitor = new OperandVisitor();
        doubleBinExpr.accept(visitor, null);
        operands = visitor.getOperandsPerMethod();
        assertEquals(1, operands.get("1.1"));
        assertEquals(1, operands.get("2.2"));

        // LongLiteralExpr nested in a BinaryExpr
        BinaryExpr longBinExpr = new BinaryExpr(
            new LongLiteralExpr("100L"),
            new LongLiteralExpr("200L"),
            BinaryExpr.Operator.PLUS
        );
        visitor = new OperandVisitor();
        longBinExpr.accept(visitor, null);
        operands = visitor.getOperandsPerMethod();
        assertEquals(1, operands.get("100L"));
        assertEquals(1, operands.get("200L"));

        // StringLiteralExpr nested in a BinaryExpr
        BinaryExpr stringBinExpr = new BinaryExpr(
            new StringLiteralExpr("foo"),
            new StringLiteralExpr("bar"),
            BinaryExpr.Operator.PLUS
        );
        visitor = new OperandVisitor();
        stringBinExpr.accept(visitor, null);
        operands = visitor.getOperandsPerMethod();
        assertEquals(1, operands.get("foo"));
        assertEquals(1, operands.get("bar"));

        // NullLiteralExpr nested in a ConditionalExpr
        condExpr = new com.github.javaparser.ast.expr.ConditionalExpr(
            new NullLiteralExpr(),
            new NullLiteralExpr(),
            new NullLiteralExpr()
        );
        visitor = new OperandVisitor();
        condExpr.accept(visitor, null);
        operands = visitor.getOperandsPerMethod();
        assertEquals(3, operands.get("null"));
    }
}
