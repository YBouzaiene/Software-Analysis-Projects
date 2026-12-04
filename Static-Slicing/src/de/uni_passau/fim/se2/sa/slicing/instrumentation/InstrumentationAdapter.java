package de.uni_passau.fim.se2.sa.slicing.instrumentation;

import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
/** With the Help of LLM */

class InstrumentationAdapter extends ClassVisitor {

  InstrumentationAdapter(int pAPI, ClassWriter pClassWriter) {
    super(pAPI, pClassWriter);
  }

  @Override
  public MethodVisitor visitMethod(
      int pAccess, String pName, String pDescriptor, String pSignature, String[] pExceptions) {
    MethodVisitor mv = super.visitMethod(pAccess, pName, pDescriptor, pSignature, pExceptions);
    return new MethodVisitor(api, mv) {
      @Override
      public void visitLineNumber(int pLine, Label pStart) {
        // First call the original visitLineNumber to preserve line number info
        super.visitLineNumber(pLine, pStart);
        
        // Then inject a call to CoverageTracker.trackLineVisit(pLine)
        // This adds bytecode equivalent to: CoverageTracker.trackLineVisit(pLine);
        
        // Load the line number onto the stack
        mv.visitLdcInsn(pLine);
        
        // Call CoverageTracker.trackLineVisit(int)
        mv.visitMethodInsn(
            Opcodes.INVOKESTATIC,
            "de/uni_passau/fim/se2/sa/slicing/coverage/CoverageTracker",
            "trackLineVisit",
            "(I)V",
            false
        );
      }
    };
  }
}
