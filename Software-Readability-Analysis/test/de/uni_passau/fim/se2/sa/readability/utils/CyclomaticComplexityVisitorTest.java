package de.uni_passau.fim.se2.sa.readability.utils;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.stmt.CatchClause;
import com.github.javaparser.ast.stmt.DoStmt;
import com.github.javaparser.ast.stmt.ForEachStmt;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CyclomaticComplexityVisitorTest {

    private CyclomaticComplexityVisitor visitor;
    private JavaParser parser;

    @BeforeEach
    void setUp() {
        visitor = new CyclomaticComplexityVisitor();
        parser = new JavaParser();
    }

    private int getComplexityForMethod(String code) {
        CompilationUnit cu = parser.parse(code).getResult().get();
        MethodDeclaration method = cu.findFirst(MethodDeclaration.class).get();
        CyclomaticComplexityVisitor testVisitor = new CyclomaticComplexityVisitor();
        method.accept(testVisitor, null);
        return testVisitor.getComplexity();
    }

    @Test
    void testBaseComplexity() {
        String code = "class Test { void method() { return; } }";
        assertEquals(1, getComplexityForMethod(code));
    }

    @Test
    void testIfStatement() {
        String code = "class Test { void method() { if(x > 0) { return; } } }";
        assertEquals(2, getComplexityForMethod(code));
    }

    @Test
    void testWhileLoop() {
        String code = "class Test { void method() { while(true) { break; } } }";
        assertEquals(2, getComplexityForMethod(code));
    }

    @Test
    void testForLoop() {
        String code = "class Test { void method() { for(int i=0; i<10; i++) { } } }";
        assertEquals(2, getComplexityForMethod(code));
    }

    @Test
    void testForEachLoop() {
        String code = "class Test { void method() { for(String s : list) { } } }";
        assertEquals(2, getComplexityForMethod(code));
    }

    @Test
    void testDoWhileLoop() {
        String code = "class Test { void method() { do { } while(true); } }";
        assertEquals(2, getComplexityForMethod(code));
    }

    @Test
    void testCatchClause() {
        String code = 
            "class Test { void method() { " +
            "try { System.out.println(); } " +
            "catch(Exception e) { } " +
            "} }";
        assertEquals(2, getComplexityForMethod(code));
    }

    @Test
    void testMultipleCatchClauses() {
        String code = 
            "class Test { void method() { " +
            "try { System.out.println(); } " +
            "catch(RuntimeException e) { } " +
            "catch(Exception e) { } " +
            "} }";
        assertEquals(3, getComplexityForMethod(code)); // 1 + 2 catch clauses
    }

    @Test
    void testConditionalExpression() {
        String code = "class Test { void method() { int x = a > b ? 1 : 2; } }";
        assertEquals(2, getComplexityForMethod(code));
    }

    @Test
    void testLogicalAndOperator() {
        String code = "class Test { void method() { if(a > 0 && b < 5) { } } }";
        assertEquals(3, getComplexityForMethod(code)); // 1 + if + &&
    }

    @Test
    void testLogicalOrOperator() {
        String code = "class Test { void method() { if(a > 0 || b < 5) { } } }";
        assertEquals(3, getComplexityForMethod(code)); // 1 + if + ||
    }

    @Test
    void testMultipleLogicalOperators() {
        String code = "class Test { void method() { if(a && b || c && d) { } } }";
        assertEquals(5, getComplexityForMethod(code)); // 1 + if + && + || + &&
    }

    @Test
    void testSwitchWithCases() {
        String code = 
            "class Test { void method() { " +
            "switch(x) { " +
            "case 1: break; " +
            "case 2: break; " +
            "default: break; " +
            "} } }";
        assertEquals(3, getComplexityForMethod(code)); // 1 + case1 + case2 (default not counted)
    }

    @Test
    void testSwitchWithDefaultOnly() {
        String code = 
            "class Test { void method() { " +
            "switch(x) { " +
            "default: break; " +
            "} } }";
        assertEquals(1, getComplexityForMethod(code)); // Only base complexity (default not counted)
    }

    @Test
    void testComplexMethod() {
        String code = 
            "class Test { void method() { " +
            "if(x > 0) { " +
            "for(int i = 0; i < x; i++) { " +
            "try { " +
            "while(condition && flag) { " +
            "if(y == 0) break; " +
            "} " +
            "} catch(Exception e) { " +
            "return; " +
            "} " +
            "} " +
            "} " +
            "} }";
        // Base: 1, if: +1, for: +1, while: +1, &&: +1, if: +1, catch: +1 = 7
        assertEquals(7, getComplexityForMethod(code));
    }

    @Test
    void testNestedConditionals() {
        String code = 
            "class Test { void method() { " +
            "if(a) { " +
            "if(b) { " +
            "if(c) { " +
            "return; " +
            "} " +
            "} " +
            "} " +
            "} }";
        assertEquals(4, getComplexityForMethod(code)); // 1 + 3 if statements
    }

    @Test
    void testTernaryOperatorNested() {
        String code = 
            "class Test { void method() { " +
            "int result = a > b ? (c > d ? 1 : 2) : 3; " +
            "} }";
        assertEquals(3, getComplexityForMethod(code)); // 1 + 2 ternary operators
    }

    @Test
    void testGetComplexityMethod() {
        visitor = new CyclomaticComplexityVisitor();
        assertEquals(1, visitor.getComplexity()); // Initial base complexity
    }

    @Test
    void testComplexSwitchStatement() {
        String code = 
            "class Test { void method() { " +
            "switch(x) { " +
            "case 1: " +
            "case 2: " +
            "if(y > 0) break; " +
            "case 3: " +
            "for(int i = 0; i < 5; i++) { } " +
            "break; " +
            "default: " +
            "while(true) break; " +
            "} } }";
        // Base: 1, case1: +1, case2: +1, if: +1, case3: +1, for: +1, while: +1 = 7
        assertEquals(7, getComplexityForMethod(code));
    }
    @Test
    void testCyclomaticComplexityVisitorSuperCallRemoval() {
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        
        // Test catch clause
        CatchClause catchClause = new CatchClause();
        visitor.visit(catchClause, null);
        
        // Test do-while
        DoStmt doStmt = new DoStmt();
        visitor.visit(doStmt, null);
        
        // Test for-each
        ForEachStmt forEachStmt = new ForEachStmt();
        visitor.visit(forEachStmt, null);
        
        // Verify complexity increases appropriately
        assertTrue(visitor.getComplexity() > 1);
    }

    @Test
    void testCatchClauseWithNestedIf() {
        String code =
            "class Test { void method() { " +
            "try { int x = 0; } " +
            "catch(Exception e) { if (e != null) { } } " +
            "} }";
        // 1 (method) + 1 (catch) + 1 (if) = 3
        assertEquals(3, getComplexityForMethod(code));
    }

    @Test
    void testDoWhileWithNestedIf() {
        String code =
            "class Test { void method() { do { if(x > 0) { } } while(true); } }";
        // 1 (method) + 1 (do-while) + 1 (if) = 3
        assertEquals(3, getComplexityForMethod(code));
    }

    @Test
    void testForEachWithNestedIf() {
        String code =
            "class Test { void method() { for(String s : list) { if(s != null) { } } } }";
        // 1 (method) + 1 (foreach) + 1 (if) = 3
        assertEquals(3, getComplexityForMethod(code));
    }
}
