package de.uni_passau.fim.se2.sa.readability.utils;

import com.github.javaparser.ParseException;
import com.github.javaparser.ast.body.BodyDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.ConstructorDeclaration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ParserTest {
    @Test
    void testParseSimpleMethod() throws ParseException {
        String code = "public void testMethod() { System.out.println(\"Hello\"); }";
        BodyDeclaration<?> result = Parser.parseJavaSnippet(code);
        
        assertNotNull(result);
        assertTrue(result instanceof MethodDeclaration);
        MethodDeclaration method = (MethodDeclaration) result;
        assertEquals("testMethod", method.getNameAsString());
    }

    @Test
    void testParseFieldDeclaration() throws ParseException {
        String code = "private int count = 0;";
        BodyDeclaration<?> result = Parser.parseJavaSnippet(code);
        
        assertNotNull(result);
        assertTrue(result instanceof FieldDeclaration);
        FieldDeclaration field = (FieldDeclaration) result;
        assertEquals("count", field.getVariable(0).getNameAsString());
    }

    @Test
    void testParseConstructor() throws ParseException {
        String code = "public MyClass(int value) { this.value = value; }";
        BodyDeclaration<?> result = Parser.parseJavaSnippet(code);
        
        assertNotNull(result);
        assertTrue(result instanceof ConstructorDeclaration);
        ConstructorDeclaration constructor = (ConstructorDeclaration) result;
        assertEquals("MyClass", constructor.getNameAsString());
    }

    @Test
    void testParseComplexMethod() throws ParseException {
        String code = 
            "public int calculateSum(int[] numbers) {" +
            "    int sum = 0;" +
            "    for(int i = 0; i < numbers.length; i++) {" +
            "        sum += numbers[i];" +
            "    }" +
            "    return sum;" +
            "}";
        
        BodyDeclaration<?> result = Parser.parseJavaSnippet(code);
        
        assertNotNull(result);
        assertTrue(result instanceof MethodDeclaration);
        MethodDeclaration method = (MethodDeclaration) result;
        assertEquals("calculateSum", method.getNameAsString());
        assertEquals(1, method.getParameters().size());
    }

    @Test
    void testParseMethodWithAnnotations() throws ParseException {
        String code = 
            "@Override\n" +
            "@SuppressWarnings(\"unchecked\")\n" +
            "public String toString() { return \"test\"; }";
        
        BodyDeclaration<?> result = Parser.parseJavaSnippet(code);
        
        assertNotNull(result);
        assertTrue(result instanceof MethodDeclaration);
        MethodDeclaration method = (MethodDeclaration) result;
        assertEquals("toString", method.getNameAsString());
        assertEquals(2, method.getAnnotations().size());
    }

    @Test
    void testParseStaticMethod() throws ParseException {
        String code = "public static void main(String[] args) { System.out.println(\"Hello World\"); }";
        BodyDeclaration<?> result = Parser.parseJavaSnippet(code);
        
        assertNotNull(result);
        assertTrue(result instanceof MethodDeclaration);
        MethodDeclaration method = (MethodDeclaration) result;
        assertEquals("main", method.getNameAsString());
        assertTrue(method.isStatic());
        assertTrue(method.isPublic());
    }

    

    @Test
    void testParseMethodWithComments() throws ParseException {
        String code = 
            "/**\n" +
            " * This method does something\n" +
            " */\n" +
            "public void doSomething() {\n" +
            "    // Implementation here\n" +
            "    System.out.println(\"doing something\");\n" +
            "}";
        
        BodyDeclaration<?> result = Parser.parseJavaSnippet(code);
        
        assertNotNull(result);
        assertTrue(result instanceof MethodDeclaration);
        MethodDeclaration method = (MethodDeclaration) result;
        assertEquals("doSomething", method.getNameAsString());
        assertTrue(method.getJavadoc().isPresent());
    }
    @Test
    void testParseEmptyString() {
        assertThrows(ParseException.class, () -> Parser.parseJavaSnippet(""));
    }

    @Test
    void testParseInvalidJavaCode() {
        String invalidCode = "this is not valid java code";
        assertThrows(ParseException.class, () -> Parser.parseJavaSnippet(invalidCode));
    }

    @Test
    void testParseIncompleteMethod() {
        String incompleteCode = "public void method() {";
        assertThrows(ParseException.class, () -> Parser.parseJavaSnippet(incompleteCode));
    }

    @Test
    void testParseSyntaxError() {
        String syntaxError = "public void method() { int x = ; }";
        assertThrows(ParseException.class, () -> Parser.parseJavaSnippet(syntaxError));
    }

    @Test
    void testParseMethodWithGenericTypes() throws ParseException {
        String code = "public <T> List<T> createList(T... items) { return Arrays.asList(items); }";
        BodyDeclaration<?> result = Parser.parseJavaSnippet(code);
        
        assertNotNull(result);
        assertTrue(result instanceof MethodDeclaration);
        MethodDeclaration method = (MethodDeclaration) result;
        assertEquals("createList", method.getNameAsString());
        assertEquals(1, method.getTypeParameters().size());
    }

    @Test
    void testParseMethodWithExceptions() throws ParseException {
        String code = "public void riskyMethod() throws IOException, SQLException { /* implementation */ }";
        BodyDeclaration<?> result = Parser.parseJavaSnippet(code);
        
        assertNotNull(result);
        assertTrue(result instanceof MethodDeclaration);
        MethodDeclaration method = (MethodDeclaration) result;
        assertEquals("riskyMethod", method.getNameAsString());
        assertEquals(2, method.getThrownExceptions().size());
    }

    @Test
    void testParseAbstractMethod() throws ParseException {
        String code = "public abstract void abstractMethod();";
        BodyDeclaration<?> result = Parser.parseJavaSnippet(code);
        
        assertNotNull(result);
        assertTrue(result instanceof MethodDeclaration);
        MethodDeclaration method = (MethodDeclaration) result;
        assertEquals("abstractMethod", method.getNameAsString());
        assertTrue(method.isAbstract());
        assertFalse(method.getBody().isPresent());
    }

    @Test
    void testParseFieldWithInitializer() throws ParseException {
        String code = "private final String CONSTANT = \"value\";";
        BodyDeclaration<?> result = Parser.parseJavaSnippet(code);
        
        assertNotNull(result);
        assertTrue(result instanceof FieldDeclaration);
        FieldDeclaration field = (FieldDeclaration) result;
        assertEquals("CONSTANT", field.getVariable(0).getNameAsString());
        assertTrue(field.getVariable(0).getInitializer().isPresent());
        assertTrue(field.isFinal());
        assertTrue(field.isPrivate());
    }

    @Test
    void testParseComplexConstructor() throws ParseException {
        String code = 
            "public MyClass(String name, int age) throws IllegalArgumentException {" +
            "    if(name == null) throw new IllegalArgumentException(\"Name cannot be null\");" +
            "    this.name = name;" +
            "    this.age = age;" +
            "}";
        
        BodyDeclaration<?> result = Parser.parseJavaSnippet(code);
        
        assertNotNull(result);
        assertTrue(result instanceof ConstructorDeclaration);
        ConstructorDeclaration constructor = (ConstructorDeclaration) result;
        assertEquals("MyClass", constructor.getNameAsString());
        assertEquals(2, constructor.getParameters().size());
        assertEquals(1, constructor.getThrownExceptions().size());
    }

    @Test
    void testParseMethodWithLambda() throws ParseException {
        String code = 
            "public void processItems(List<String> items) {" +
            "    items.forEach(item -> System.out.println(item));" +
            "}";
        
        BodyDeclaration<?> result = Parser.parseJavaSnippet(code);
        
        assertNotNull(result);
        assertTrue(result instanceof MethodDeclaration);
        MethodDeclaration method = (MethodDeclaration) result;
        assertEquals("processItems", method.getNameAsString());
    }

    @Test
    void testParseEnumConstant() throws ParseException {
        String code = "MONDAY(1, \"Monday\"), TUESDAY(2, \"Tuesday\");";
        
        // This should fail as it's not a valid class body declaration
        assertThrows(ParseException.class, () -> Parser.parseJavaSnippet(code));
    }


    @Test
    void testParseResultNotSuccessful() {
        // Test cases that make parseResult.isSuccessful() return false
        String invalidSyntax = "public void method() { int x = ; }";
        assertThrows(ParseException.class, () -> Parser.parseJavaSnippet(invalidSyntax));
        
        String incompleteBraces = "public void method() {";
        assertThrows(ParseException.class, () -> Parser.parseJavaSnippet(incompleteBraces));
        
        String randomText = "this is not java code at all";
        assertThrows(ParseException.class, () -> Parser.parseJavaSnippet(randomText));
    }

    @Test
    void testParseResultEmpty() {
        // Test cases that make parseResult.getResult().isEmpty() return true
        String emptyString = "";
        assertThrows(ParseException.class, () -> Parser.parseJavaSnippet(emptyString));
        
        String whitespaceOnly = "   \n  \t  ";
        assertThrows(ParseException.class, () -> Parser.parseJavaSnippet(whitespaceOnly));
        
        String commentsOnly = "/* comment */ // another comment";
        assertThrows(ParseException.class, () -> Parser.parseJavaSnippet(commentsOnly));
    }

    @Test
    void testParseResultSuccessfulButEmpty() {
        // Edge case: parsing succeeds but result is empty
        String justSemicolon = ";";
        assertThrows(ParseException.class, () -> Parser.parseJavaSnippet(justSemicolon));
    }

    @Test
    void testParseResultSuccessfulAndNotEmpty() throws ParseException {
        // Test cases where both conditions are false (successful path)
        String validMethod = "public void test() {}";
        BodyDeclaration<?> result = Parser.parseJavaSnippet(validMethod);
        assertNotNull(result);
        
        String validField = "private int x;";
        result = Parser.parseJavaSnippet(validField);
        assertNotNull(result);
        
        String validConstructor = "public Test() {}";
        result = Parser.parseJavaSnippet(validConstructor);
        assertNotNull(result);
    }

    @Test
    void testBothConditionsTrue() {
        // Cases where both !parseResult.isSuccessful() AND parseResult.getResult().isEmpty() are true
        String totallyInvalid = "invalid { syntax error";
        assertThrows(ParseException.class, () -> Parser.parseJavaSnippet(totallyInvalid));
    }
}
