package rs.ac.bg.etf.pp1;

import rs.ac.bg.etf.pp1.ast.*;


public class CounterVisitor extends VisitorAdaptor {
	protected int count;
	protected boolean methodDeclStarted = false;
	
	public int getCount() {
		return count;
	}
	
	// only need var counter because param count is always 0
	public static class VarCounter extends CounterVisitor{
		
		// count of local variables starts moment method is declared
		public void visit(VariableDeclList variableDeclList) {
			methodDeclStarted = true;
		}
		
		public void visit(VarNoArrDecl varDecl) {
			if(methodDeclStarted)
				count++;
		}
		
		public void visit(VarArrDecl varDeclArr) {
			if(methodDeclStarted)
				count++;
		}
		
		public void visit(VarNoArrList varNoArrList) {
			if(methodDeclStarted)
				count++;
		}
		
		public void visit(VarArrList varArrList) {
			if(methodDeclStarted)
				count++;
		}
	}
}
