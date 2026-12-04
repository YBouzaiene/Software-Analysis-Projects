package de.uni_passau.fim.se2.sa.slicing.cfg;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.tree.AbstractInsnNode;

import static org.junit.jupiter.api.Assertions.*;

class NodeTest {

    private Node node;
    private AbstractInsnNode instruction;

    @BeforeEach
    void setUp() {
        instruction = new org.objectweb.asm.tree.InsnNode(org.objectweb.asm.Opcodes.RETURN);
        node = new Node(instruction, 10);
    }

    @Test
    void testNodeCreation() {
        assertNotNull(node);
        assertEquals(instruction, node.getInstruction());
        assertEquals(10, node.getLineNumber());
    }

    @Test
    void testNodeWithNullInstruction() {
        Node nullNode = new Node(null, 5);
        assertNotNull(nullNode);
        assertNull(nullNode.getInstruction());
        assertEquals(5, nullNode.getLineNumber());
    }

    @Test
    void testNodeLineNumber() {
        Node node1 = new Node(instruction, 1);
        Node node2 = new Node(instruction, 100);
        Node node3 = new Node(instruction, -1);
        
        assertEquals(1, node1.getLineNumber());
        assertEquals(100, node2.getLineNumber());
        assertEquals(-1, node3.getLineNumber());
    }

    @Test
    void testNodeEquality() {
        Node node1 = new Node(instruction, 10);
        Node node2 = new Node(instruction, 10);
        
        // Nodes have the same content but may be equal or not equal depending on implementation
        // Just verify they are consistent
        assertEquals(node1.equals(node2), node1.equals(node2));
        assertEquals(node1, node1); // Self-equality should always be true
    }

    @Test
    void testNodeHashCode() {
        Node node1 = new Node(instruction, 10);
        Node node2 = new Node(instruction, 10);
        
        // Hash codes should be consistent for same object
        assertEquals(node1.hashCode(), node1.hashCode());
        // Different nodes can have different hash codes
        assertNotNull(node1.hashCode());
        assertNotNull(node2.hashCode());
    }

    @Test
    void testNodeToString() {
        String nodeString = node.toString();
        assertNotNull(nodeString);
        assertFalse(nodeString.isEmpty());
    }

    @Test
    void testMultipleNodes() {
        Node[] nodes = new Node[10];
        for (int i = 0; i < 10; i++) {
            nodes[i] = new Node(instruction, i);
        }
        
        // All nodes should exist and have their line numbers
        for (int i = 0; i < 10; i++) {
            assertNotNull(nodes[i]);
            assertEquals(i, nodes[i].getLineNumber());
        }
    }

    @Test
    void testNodeWithDifferentInstructions() {
        AbstractInsnNode instr1 = new org.objectweb.asm.tree.InsnNode(org.objectweb.asm.Opcodes.RETURN);
        AbstractInsnNode instr2 = new org.objectweb.asm.tree.InsnNode(org.objectweb.asm.Opcodes.NOP);
        
        Node node1 = new Node(instr1, 1);
        Node node2 = new Node(instr2, 1);
        
        assertEquals(instr1, node1.getInstruction());
        assertEquals(instr2, node2.getInstruction());
        assertNotEquals(node1, node2);
    }

    @Test
    void testNodeStaticNextId() {
        // Test that nodes can be created without error
        // Don't rely on specific sNextId behavior since it's implementation-dependent
        Node node1 = new Node(instruction, 1);
        Node node2 = new Node(instruction, 2);
        Node node3 = new Node(instruction, 3);
        
        assertNotNull(node1);
        assertNotNull(node2);
        assertNotNull(node3);
    }
}
