package rs.ac.bg.etf.pp1;

import rs.ac.bg.etf.pp1.CounterVisitor.VarCounter;
import rs.ac.bg.etf.pp1.ast.*;
import rs.etf.pp1.mj.runtime.Code;
import rs.etf.pp1.symboltable.Tab;
import rs.etf.pp1.symboltable.concepts.Obj;

public class CodeGenerator extends VisitorAdaptor {
	
	int printSetFuncAdr = 0;
	int printSetWithNumFuncAdr = 0;
	int addAllFuncAdr = 0;
	
	public CodeGenerator() {
		
/*--------------- 		LEN 		--------------------*/
		Obj obj = Tab.find("len");
		obj.setAdr(Code.pc);	
		Code.put(Code.enter);
		Code.put(obj.getLevel());
		Code.put(obj.getLocalSymbols().size());
		Code.put(Code.load_n);
		Code.put(Code.arraylength);
		Code.put(Code.exit);
		Code.put(Code.return_);
		
/*--------------- 		CHR 		--------------------*/
		obj = Tab.find("chr");
		obj.setAdr(Code.pc);
		Code.put(Code.enter);
		Code.put(obj.getLevel());
		Code.put(obj.getLocalSymbols().size());
		Code.put(Code.load_n);
		Code.put(Code.exit);
		Code.put(Code.return_);
		
/*--------------- 		ORD 		--------------------*/
		obj = Tab.find("ord");
		obj.setAdr(Code.pc);
		Code.put(Code.enter);
		Code.put(obj.getLevel());
		Code.put(obj.getLocalSymbols().size());
		Code.put(Code.load_n);
		Code.put(Code.exit);
		Code.put(Code.return_);
		
/*--------------- 		ADD 	   --------------------*/
		obj = Tab.find("add");
		obj.setAdr(Code.pc);
		Code.put(Code.enter);
		Code.put(obj.getLevel() + 1);
		Code.put(obj.getLocalSymbols().size() + 1);

		// check if its end of set
		Code.put(Code.load_2); //i
		Code.loadConst(1);
		Code.put(Code.add);
		Code.put(Code.store_2); // i + 1
		
		Code.put(Code.load_2); // i
		Code.put(Code.load_n);
		Code.put(Code.arraylength); // set size
		Code.put(Code.jcc); // if(i == size) return - we are at end of arr
		Code.put2(21);
		
		Code.put(Code.load_n); 
		Code.put(Code.load_2);
		Code.put(Code.aload); // set[i]
		Code.put(Code.load_1);	// num	
		Code.put(Code.jcc); // if(set[i]==num) return - set stores only unique numbers
		Code.put2(14);		
		
		Code.put(Code.load_n);
		Code.put(Code.load_2);
		Code.put(Code.aload); // set[i]
		Code.loadConst(0);    // 0
		Code.put(Code.jcc + 1); // else if(set[i]!=0) go to set[i+1] else add element
		Code.put2(-21);

		Code.put(Code.load_n);
		Code.put(Code.load_2);
		Code.put(Code.load_1);
		Code.put(Code.astore); // else add element
		
		Code.put(Code.exit);
		Code.put(Code.return_);
		
/*--------------- 	  ADDALL  	--------------------*/
		obj = Tab.find("addAll");
		obj.setAdr(Code.pc);
		addAllFuncAdr = Code.pc;
		Code.put(Code.enter);
		Code.put(obj.getLevel() + 3);
		Code.put(obj.getLocalSymbols().size() + 3);
		// load_n = set, load_1 = array, load_2 = i_set, load_3 = i_array
		
		// i_set++
		Code.put(Code.load_2); // i_set
		Code.loadConst(1);
		Code.put(Code.add);
		Code.put(Code.store_2); // i_set + 1

		// if(i_set == size) return - we are at end of arr
		Code.put(Code.load_2); // i_set
		Code.put(Code.load_n);
		Code.put(Code.arraylength); // set size
		Code.put(Code.jcc); 
		Code.put2(58); // return
		
		// if(set[i_set] != 0)
		Code.put(Code.load_n);
		Code.put(Code.load_2);
		Code.put(Code.aload); // set[i]
		Code.loadConst(0);    // 0
		Code.put(Code.jcc + 1);
		Code.put2(-14); // go back to i_set++
			
		// i_array++
		Code.put(Code.load_3); // i_array
		Code.loadConst(1);
		Code.put(Code.add);
		Code.put(Code.store_3); // i_array + 1
		
		// if(i_array == size) return else check set[i_set...] == arr[i_array]
		Code.put(Code.load_3); // i_array
		Code.put(Code.load_1);
		Code.put(Code.arraylength); // array size
		Code.put(Code.jcc); // if(i_array == size) return 
		Code.put2(41); // return
		
		// for(if(set[0..size] == arr[i_array]) return)
		// tmp=-1 -> set_size
		Code.loadConst(-1);
		Code.put(Code.store);
		Code.put(4);
		
		// tmp = tmp+1
		Code.put(Code.load);
		Code.put(4);
		Code.loadConst(1);
		Code.put(Code.add);
		Code.put(Code.store);
		Code.put(4);
		
		// check if(temp == set_size) go to add element
		Code.put(Code.load);
		Code.put(4); 
		Code.put(Code.load_n);
		Code.put(Code.arraylength); // set size
		Code.put(Code.jcc); // if(temp == size) all set[temp..] are != arr[i_arr]
		Code.put2(16); // go to add element
		
		// set[temp]
		Code.put(Code.load_n);
		Code.put(Code.load);
		Code.put(4);
		Code.put(Code.aload);
		// arr[i_arr]
		Code.put(Code.load_1);
		Code.put(Code.load_3);
		Code.put(Code.aload);
		
		// if(set[temp] != arr[i_arr]) 
		Code.put(Code.jcc + 1); // go to temp++
		Code.put2(-20);
		Code.put(Code.jmp); // else set[temp] == arr[i_arr] go next i_arr++
		Code.put2(-36);  // go to i_arr++
		
		// set[i_set] = arr[i_array]
		Code.put(Code.load_n); 
		Code.put(Code.load_2);
		Code.put(Code.load_1); 
		Code.put(Code.load_3);
		Code.put(Code.aload);
		Code.put(Code.astore);
		
		// go to i_set++
		Code.put(Code.jmp);
		Code.put2(-62); // i_set++
	
		Code.put(Code.exit);
		Code.put(Code.return_);
		
/*--------------- 	PRINTSET		--------------------*/
		printSetFuncAdr = Code.pc;
		Code.put(Code.enter);
		Code.put(2);
		Code.put(2);
		
		Code.put(Code.load_1); //i
		Code.loadConst(1);
		Code.put(Code.add);
		Code.put(Code.store_1); // i + 1
		
		Code.put(Code.load_1); // i
		Code.put(Code.load_n);
		Code.put(Code.arraylength); // set size
		Code.put(Code.jcc); // if(i == size) return - we are at end of arr
		Code.put2(11);
		
		Code.put(Code.load_n);
		Code.put(Code.load_1);
		Code.put(Code.aload);
		Code.loadConst(5);
		Code.put(Code.print); // print(set[i])
		
		Code.put(Code.jmp);
		Code.put2(-15); // jmp back for next i
		
		Code.put(Code.exit);
		Code.put(Code.return_);
		
/*--------------- 	PRINTSET WITH NUM		--------------------*/
		printSetWithNumFuncAdr = Code.pc;
		Code.put(Code.enter);
		Code.put(3);
		Code.put(3);
		
		Code.put(Code.load_1); //i
		Code.loadConst(1);
		Code.put(Code.add);
		Code.put(Code.store_1); // i + 1
		
		Code.put(Code.load_1); // i
		Code.put(Code.load_n);
		Code.put(Code.arraylength); // set size
		Code.put(Code.jcc); // if(i == size) return - we are at end of arr
		Code.put2(11);
		
		Code.put(Code.load_n);
		Code.put(Code.load_1);
		Code.put(Code.aload);
		Code.put(Code.load_2);
		Code.put(Code.print); // print(set[i])
		
		Code.put(Code.jmp);
		Code.put2(-15); // jmp back for next i
		
		Code.put(Code.exit);
		Code.put(Code.return_);
	}

	private int mainPc;
	
	public int getMainPc() {
		return mainPc;
	}
	
	// Constants
	
	// converts node that can be int, char or bool to int
	public int parse(SyntaxNode node) {
		if(node instanceof ConstChar)
			return ((ConstChar)node).getCharValue();	
		else if(node instanceof ConstNum)
			return ((ConstNum)node).getNumValue();
		else if(node instanceof ConstBool)
			return ((ConstBool)node).getBoolValue() ? 1 : 0;
		else
			return -1;
	}
	
	public void visit(ConstDecl constDecl) { 
		// const store value in adr field
		constDecl.obj.setAdr(parse(constDecl.getConstVal()));
	}
	
	public void visit(ConstListNotEmpty constListNotEmpty) {
		// const store value in adr field
		constListNotEmpty.obj.setAdr(parse(constListNotEmpty.getConstVal()));
	}
	
	// Main function
	
	public void visit(MainMethodSignature mainMethodSignature) {
		mainPc = Code.pc;
		mainMethodSignature.obj.setAdr(Code.pc);
		
		SyntaxNode methodNode = mainMethodSignature.getParent();
		VarCounter varCnt = new VarCounter();
		methodNode.traverseTopDown(varCnt);
		
		Code.put(Code.enter);
		Code.put(0); // number of formal params, only main() so its always 0
		Code.put(varCnt.getCount()); // formal params(always 0) + num of local variabls 	
	}
	
	public void visit(MethodDecl methodDecl) {
		Code.put(Code.exit);
		Code.put(Code.return_);
	}
	
	// Statements
	
	public void visit(ReadStatement readStatement) {
		if(readStatement.getDesignator().obj.getType() == Tab.charType) {
			// char Type
			Code.put(Code.bread);
		} else {
			// int, bool
			Code.put(Code.read);
		}
		Code.store(readStatement.getDesignator().obj);
	}
	
	public void visit(PrintStatement printStatement) {
		if(printStatement.getExpr().struct == Tab.charType) {
			// char Type
			Code.loadConst(1);
			Code.put(Code.bprint);
		} else if(printStatement.getExpr().struct == TabExtended.setType) {
			// set Type
			
			// call function, set_adr is already on exprstack
			Code.loadConst(-1);
			int funcOffset = printSetFuncAdr - Code.pc;
			Code.put(Code.call);
			Code.put2(funcOffset);

		} else {
			// int, bool
			Code.loadConst(5);
			Code.put(Code.print);
		}
	}
	
	public void visit(PrintStatementWithNum printStatementWithNum) {
		int width = printStatementWithNum.getNumConst();
		if(printStatementWithNum.getExpr().struct == Tab.charType) {
			// char Type
			Code.loadConst(width);
			Code.put(Code.bprint);
		} else if(printStatementWithNum.getExpr().struct == TabExtended.setType) {
			// set Type
			
			// call function, set adr is already on exprstack
			Code.loadConst(-1);
			Code.loadConst(width);
			int funcOffset = printSetWithNumFuncAdr - Code.pc;
			Code.put(Code.call);
			Code.put2(funcOffset);
		} else {
			// int, bool
			Code.loadConst(width);
			Code.put(Code.print);
		}
	}
	
	// DesignatorStatement
	
	public void visit(DesignatorStatementAssign designatorStatementAssign) {
		// Expr value is already on Expr stack, i just store that value into desginator
		Code.store(designatorStatementAssign.getDesignator().obj);
	}
	
	public void visit(DesignatorStatementInc designatorStatementInc) {
		Code.loadConst(1);
		Code.put(Code.add);
		Code.store(designatorStatementInc.getDesignator().obj);
	}
	
	public void visit(DesignatorStatementDec designatorStatementDec) {
		Code.loadConst(1);
		Code.put(Code.sub);
		Code.store(designatorStatementDec.getDesignator().obj);
	}
	
	// Designator
	
	public void visit(DesignatorIdent designatorIdent) {
		SyntaxNode parent = designatorIdent.getParent();
		if(!(parent instanceof DesignatorStatementAssign || parent instanceof ReadStatement ||
				parent instanceof DesignatorStatementFunc || parent instanceof FactorFunc)) {
			// if its lvalue or function its not needed on expr stack
			Code.load(designatorIdent.obj);
		}
	}
	
	public void visit(DesignatorArr designatorArr) {
		SyntaxNode parent = designatorArr.getParent();
		if(!(parent instanceof DesignatorStatementAssign || parent instanceof ReadStatement)) {
			// if its lvalue its not needed on expr stack
			Code.load(designatorArr.obj);
		}
	}
	
	public void visit(DesignatorStatementFunc designatorStatementFunc) {
		// Actual params are already on expr stack because they are expr
		// global functions are declared on start of execution on expr stack so offset is negative
		if(designatorStatementFunc.getDesignator().obj.getName().equals("add")) {
			// third -fake- temp local variable used as counter
			Code.loadConst(-1);
		}
		if(designatorStatementFunc.getDesignator().obj.getName().equals("addAll")) {
			// third and forth -fake- temp local variables used as counters
			Code.loadConst(-1);
			Code.loadConst(-1);
			Code.loadConst(0);
		}
		int funcOffset = designatorStatementFunc.getDesignator().obj.getAdr() - Code.pc;
		Code.put(Code.call);
		Code.put2(funcOffset);
		
		// function called like this are not used in expr so return value should be removed
		if (!designatorStatementFunc.getDesignator().obj.getType().equals(Tab.noType)) Code.put(Code.pop);
	}
	
	public void visit(DesignatorStatementSet designatorStatementSet) {
		// addAll(set_dest, set1);
		Code.put(Code.pop);
		Code.loadConst(-1);
		Code.loadConst(-1);
		Code.loadConst(0);
		int funcOffset = addAllFuncAdr - Code.pc;
		Code.put(Code.call);
		Code.put2(funcOffset);
		
		// addAll(set_dest, set2);
		Code.load(designatorStatementSet.getDesignator().obj);
		Code.load(designatorStatementSet.getDesignator2().obj);
		Code.loadConst(-1);
		Code.loadConst(-1);
		Code.loadConst(0);
		funcOffset = addAllFuncAdr - Code.pc;
		Code.put(Code.call);
		Code.put2(funcOffset);
	}
	
	// Expr
	
	public void visit(ExprMinus exprMinus) {
		// term is on expr stack
		Code.put(Code.neg);
	}
	
	public void visit(ExprAdd exprAdd) {
		// both terms are already on expr stack
		if(exprAdd.getAddop() instanceof Plus)
			Code.put(Code.add);
		else
			Code.put(Code.sub);
	}
	
	// Term
	
	public void visit(TermMul termMul) {
		// both terms are already on expr stack
		if(termMul.getMulop() instanceof Mul)
			Code.put(Code.mul);
		else if(termMul.getMulop() instanceof Div)
			Code.put(Code.div);
		else
			Code.put(Code.rem);
	}
	
	// Factor
	
	public void visit(FactorFunc factorFunc) {
		// Actual params are already on expr stack because they are expr
		if(factorFunc.getDesignator().obj.getName().equals("add")) {
			// third -fake- temp local variable used as counter
			Code.loadConst(-1);
		}
		if(factorFunc.getDesignator().obj.getName().equals("addAll")) {
			// third and forth -fake- temp local variables used as counters
			Code.loadConst(-1);
			Code.loadConst(-1);
			Code.loadConst(0);
		}
		int funcOffset = factorFunc.getDesignator().obj.getAdr() - Code.pc;
		Code.put(Code.call);
		Code.put2(funcOffset);
	}
	
	public void visit(FactorNumber factorNumber) {
		Code.loadConst(factorNumber.getN1());
	}
	
	public void visit(FactorChar factorChar) {
		Code.loadConst(factorChar.getC1());
	}
	
	public void visit(FactorBool factorBool) {
		Code.loadConst(factorBool.getB1() == true ? 1 : 0);
	}
	
	public void visit(FactorNew factorNew) {
		// n (expr) is already on stack
		Code.put(Code.newarray);
		if(factorNew.getType().struct == Tab.charType) {
			Code.put(0);
		} else {
			// set = int array, bool, int
			Code.put(1);
		}
	}

}
