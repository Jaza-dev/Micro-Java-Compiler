package rs.ac.bg.etf.pp1;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;
import rs.ac.bg.etf.pp1.ast.*;
import rs.etf.pp1.symboltable.*;
import rs.etf.pp1.symboltable.concepts.*;

public class SemanticAnalyzer extends VisitorAdaptor {
	

	Struct currentType = null;
	Obj mainMethod = null;
	
	Obj currentFunction = null;
	List<Expr> actParsList = new ArrayList<Expr>();
	
	boolean errorDetected = false;
	int varDeclCount = 0;
	int constDeclCount = 0;
	int printCallCount = 0;
	int globalVarCount;
	
	Logger log = Logger.getLogger(getClass());
	
    public boolean passed(){
    	return !errorDetected;
    }

	public void report_error(String message, SyntaxNode info) {
		errorDetected = true;
		StringBuilder msg = new StringBuilder(message);
		int line = (info == null) ? 0: info.getLine();
		if (line != 0)
			msg.append (" na liniji ").append(line);
		log.error(msg.toString());
	}

	public void report_info(String message, SyntaxNode info) {
		StringBuilder msg = new StringBuilder(message); 
		int line = (info == null) ? 0: info.getLine();
		if (line != 0)
			msg.append (" na liniji ").append(line);
		log.info(msg.toString());
	}
	
	// Programa declaration
	
	public void visit(ProgName progName) {
		progName.obj = Tab.insert(Obj.Prog, progName.getProgName(), Tab.noType);
		Tab.openScope();
	}
	
	public void visit(Program program) {
		globalVarCount = Tab.currentScope.getnVars();
		Tab.chainLocalSymbols(program.getProgName().obj);
		Tab.closeScope();
	}
	
    // Const declarations
	
    public void visit(ConstDecl constDecl) {
    	constDeclCount++;
		String constName = constDecl.getConstName();
		
		if(Tab.find(constName) != Tab.noObj) {
    		report_error("Semanticka greska na liniji " + constDecl.getLine() + " : konstanta je vec deklarisana. - ConstDecl", null);
    	}
		else {
			report_info("Deklarisana konstanta " + constName, constDecl);
			constDecl.obj = Tab.insert(Obj.Con, constName, currentType);
		}
		currentType = null;
	}

    public void visit(ConstListNotEmpty constListNotEmpty) {
    	constDeclCount++;
		String constName = constListNotEmpty.getConstName();
		if(Tab.find(constName)!= Tab.noObj) {
    		report_error("Semanticka greska na liniji " + constListNotEmpty.getLine() + " : konstanta je vec deklarisana - ConstListNotEmpty", null);
    	}
		else {
			report_info("Deklarisana konstanta "+ constName, constListNotEmpty);
			constListNotEmpty.obj = Tab.insert(Obj.Con, constName, currentType);
		}
    }
    
    public void visit(ConstNum constNum) {
		if(currentType != Tab.intType) {
			report_error("Semanticka greska na liniji " + constNum.getLine() + " : pokusaj dodele int vrednosti konstanti drugog tipa - ConstNum", null);
		}
	}
	
	public void visit(ConstChar constChar) {
		if(currentType != Tab.charType) {
			report_error("Semanticka greska na liniji " + constChar.getLine() + " : pokusaj dodele char vrednosti konstanti drugog tipa - ConstChar", null);
		}
	}

	public void visit(ConstBool constBool) {
		if(currentType != TabExtended.boolType) {
			report_error("Semanticka greska na liniji " + constBool.getLine() + ": pokusaj dodele bool vrednosti konstanti drugog tipa - ConstBool", null);
		}
	}
	
	// Variable declaration
	
	public void visit(VarNoArrDecl varNoArrDecl) {
		varDeclCount++;
		String varName = varNoArrDecl.getVarName();
		
		// checking if name exists in current scope
		if(Tab.currentScope().findSymbol(varName) != null) {
			report_error("Semanticka greska na liniji " + varNoArrDecl.getLine() + " : promenljiva je vec deklarisana. - VarNoArrDecl", null);
		} else {
			report_info("Deklarisana promenljiva "+ varName, varNoArrDecl);
			Tab.insert(Obj.Var, varName, currentType);
		}
		currentType = null;
	}
	
	public void visit(VarArrDecl varArrDecl) {
		varDeclCount++;
		String arrName = varArrDecl.getArrName();
		
		// checking if name exists in current scope
		if(Tab.currentScope().findSymbol(arrName) != null) {
			report_error("Semanticka greska na liniji " + varArrDecl.getLine() + " : niz je vec deklarisan - VarArrDecl", null);
		} else {
			report_info("Deklarisan niz " + arrName, varArrDecl);
			
			// struct node because it is array		
			Tab.insert(Obj.Var, arrName, new Struct(Struct.Array, currentType));
		}
		currentType = null;
	}
	
    public void visit(VarNoArrList varNoArrList) {
    	varDeclCount++;
    	String varName = varNoArrList.getVarName();
    	
    	// checking if name exists in current scope
		if(Tab.currentScope().findSymbol(varName) != null) {
			report_error("Semanticka greska na liniji " + varNoArrList.getLine() + " : promenljiva je vec deklarisana - VarNoArrList", null);
		} else {
			report_info("Deklarisana promenljiva "+ varName + " na liniji " + varNoArrList.getLine(), null);
	    	Tab.insert(Obj.Var, varName, currentType);	
		}
    }
	
    public void visit(VarArrList varArrList) {
    	varDeclCount++;
    	String arrName = varArrList.getArrName();
    	if(Tab.currentScope().findSymbol(arrName) != null) {
    		report_error("Semanticka greska na liniji " + varArrList.getLine() + " : promenljiva je vec prethodno deklarisana", null);
    	} else {
    		report_info("Deklarisan niz "+ arrName, varArrList);
    		
    		// struct node because it is array
    		Tab.insert(Obj.Var, arrName, new Struct(Struct.Array, currentType));
    	}
    }
    
	// Function definition - main
    
    public void visit(MainMethodSignature mainMethodSignature) {  	
    	// Tab.noType because it is always void main
    	mainMethod = Tab.insert(Obj.Meth, mainMethodSignature.getMetName(), Tab.noType);
    	mainMethodSignature.obj = mainMethod;
		Tab.openScope();
		report_info("Pocetak definicije funkcije " + mainMethodSignature.getMetName(), mainMethodSignature);		
	}
    
	public void visit(MethodDecl methodDecl) {
		// function scope is closing here, local symbols are chained
		Tab.chainLocalSymbols(mainMethod); 
		Tab.closeScope();
		
		mainMethod = null;
	} 
	
	// Statement
	
	public void visit(ReadStatement readStatement) {
		int designatorKind = readStatement.getDesignator().obj.getKind();
		if(designatorKind != Obj.Var && designatorKind != Obj.Elem) {
			report_error("Semanticka greska na liniji " + readStatement.getLine() + " : designator u read iskazu biti promenljiva ili element niza. - ReadStatement", null);
		}
		
		int designatorType = readStatement.getDesignator().obj.getType().getKind();
		if(designatorType != Struct.Int && designatorType != Struct.Char && designatorType != Struct.Bool) {
			report_error("Semanticka greska na liniji " + readStatement.getLine() + " : designator u read iskazu mora biti tipa int, char ili bool. - ReadStatement", null);
		}
	}
	
	public void visit(PrintStatement printStatement) {
		int exprType = printStatement.getExpr().struct.getKind();
		if(exprType != Struct.Int && exprType != Struct.Char && exprType != Struct.Bool && exprType != StructExtended.Set) {
			report_error("Semanticka greska na liniji " + printStatement.getLine() + " : expr u print iskazu mora biti tipa int, char, bool ili set. - PrintStatement", null);
		}
		printCallCount++;
	}
	
	public void visit(PrintStatementWithNum printStatementWithNum) {
		int type = printStatementWithNum.getExpr().struct.getKind();
		if(type != Struct.Int && type != Struct.Char && type != Struct.Bool && type != StructExtended.Set) {
			report_error("Semanticka greska na liniji " + printStatementWithNum.getLine() + " : expr u print iskazu mora biti tipa int, char, bool ili set. - PrintStatementWithNum", null);
		}
		printCallCount++;
	}
	
	// Designator
	
	public void visit(DesignatorIdent designatorIdent) {
		Obj obj = Tab.find(designatorIdent.getName());
		if(obj == Tab.noObj) {
			report_error("Semanticka greska na liniji " + designatorIdent.getLine()+ " : ime " + designatorIdent.getName() + " nije deklarisano. - DesignatorIdent", null);
		}
		designatorIdent.obj = obj;
		if(obj.getKind() == Obj.Meth)
			currentFunction = obj;
	}
	
	public void visit(DesignatorArr designatorArr) {
		String arrName = designatorArr.getDesignator().obj.getName();
		Obj arr = Tab.find(arrName);
		if(arr == Tab.noObj || arr.getType().getKind() != Struct.Array) {
			report_error("Semanticka greska na liniji " + designatorArr.getLine()+ " : ne postoji niz " + arrName + " - DesignatorArr", null);
		}
		
		if(designatorArr.getExpr().struct.getKind() != Struct.Int) {
			report_error("Semanticka greska na liniji " + designatorArr.getLine()+ " : izraz u uglastim zagradama mora biti tipa int - DesignatorArr", null);			
		}
		
		// it is element of an array, temp obj that represetns one element of array
		designatorArr.obj = new Obj(Obj.Elem, arrName, arr.getType().getElemType());
	}
	
	public void vist(DesignatorStatementAssign designatorStatementAssign) {
		int designatorKind = designatorStatementAssign.getDesignator().obj.getKind();
		if(designatorKind != Obj.Var && designatorKind != Obj.Elem) {
			report_error("Semanticka greska na liniji " + designatorStatementAssign.getLine() + " : designator u iskazu mora biti promenljiva ili element niza. - DesignatorStatementAssign", null);
		}
		
		// compatibility check
		if(!designatorStatementAssign.getExpr().struct.assignableTo(designatorStatementAssign.getDesignator().obj.getType())) {
    		report_error("Semanticka greska na liniji " + designatorStatementAssign.getLine() + " : tipovi su nekompatibilni pri dodeli vrednosti! - DesignatorStatementAssign", null);
		}
	}
	
	public void visit(DesignatorStatementInc designatorStatementInc) {
		int designatorKind = designatorStatementInc.getDesignator().obj.getKind();
		if(designatorKind != Obj.Var && designatorKind != Obj.Elem) {
			report_error("Semanticka greska na liniji " + designatorStatementInc.getLine() + " : designator u iskazu mora biti promenljiva ili element niza. - DesignatorStatementInc", null);
		}
		int designatorType = designatorStatementInc.getDesignator().obj.getType().getKind();
		if(designatorType != Struct.Int) {
			report_error("Semanticka greska na liniji " + designatorStatementInc.getLine() + " : designator u iskazu mora biti tipa int. - DesignatorStatementInc", null);
		}
	}
	
	public void visit(DesignatorStatementDec designatorStatementDec) {
		int designatorKind = designatorStatementDec.getDesignator().obj.getKind();
		if(designatorKind != Obj.Var && designatorKind != Obj.Elem) {
			report_error("Semanticka greska na liniji " + designatorStatementDec.getLine() + " : designator u iskazu mora biti promenljiva ili element niza. - DesignatorStatementDec", null);
		}
		int designatorType = designatorStatementDec.getDesignator().obj.getType().getKind();
		if(designatorType != Struct.Int) {
			report_error("Semanticka greska na liniji " + designatorStatementDec.getLine() + " : designator u iskazu mora biti tipa int. - DesignatorStatementInc", null);
		}
	}
	
	public void visit(DesignatorStatementFunc designatorStatementFunc) {
		if(designatorStatementFunc.getDesignator().obj.getKind() != Obj.Meth) {
			report_error("Semanticka greska na liniji " + designatorStatementFunc.getLine() + " : designator nije globalna funkcija glavnog programa. - DesignatorStatementFunc", null);
		}
	}
	
	public void visit(DesignatorStatementSet designatorStatementSet) {
		int des1Type = designatorStatementSet.getDesignator().obj.getType().getKind();
		int des2Type = designatorStatementSet.getDesignator1().obj.getType().getKind();
		int des3Type = designatorStatementSet.getDesignator2().obj.getType().getKind();
		if (des1Type != StructExtended.Set || des2Type != StructExtended.Set || des3Type != StructExtended.Set) {
			report_error("Semanticka greska na liniji " + designatorStatementSet.getLine() + " : sve promenljive moraju biti tipa set. - DesignatorStatementSet", null);
		}
	}
	
	// Expr
	
	public void visit(ExprMinus exprMinus) {
		if(exprMinus.getTerm().struct.getKind() == Struct.Int) {
			exprMinus.struct = exprMinus.getTerm().struct;		
		} else {
			report_error("Semanticka greska na liniji " + exprMinus.getLine() + " : tip mora biti int - exprMinus", null);
			exprMinus.struct = Tab.noType;
		}
	}
	
	public void visit(ExprRegular exprRegular) {
		exprRegular.struct = exprRegular.getTerm().struct;
	}
	
	public void visit(ExprAdd exprAdd) {
		if(!exprAdd.getExpr().struct.compatibleWith(exprAdd.getTerm().struct)) {
			report_error("Semanticka greska na liniji " + exprAdd.getLine() + " : tipovi su nekompatibilni u izrazu za sabiranje - ExprAdd", null);
		}
		else {
			if(exprAdd.getExpr().struct.getKind() == Struct.Int && exprAdd.getTerm().struct.getKind() == Struct.Int) {
				exprAdd.struct = exprAdd.getExpr().struct;
			}
			else {
				report_error("Semanticka greska na liniji " + exprAdd.getLine() + " : u izrazu za sabiranje tipovi moraju biti int. - ExprAdd", null);
			}
		}
	}
	
	// ActPars
	
	public void visit(ActParsNotEmpty actParsNotEmpty) {
		
		//obj node stores number of args in level field
    	if(Tab.find(currentFunction.getName()).getLevel() != actParsList.size()) {
    		report_error("Semanticka greska na liniji " + actParsNotEmpty.getLine() + " : broj stvarnih i formalnih parametara nije isti. - ActParsNotEmpty", null);
    	}
    	
    	Collection<Obj> formalPars = currentFunction.getLocalSymbols();
    	int i = 0;
    	
		for(Obj formalPar : formalPars) {
			if(!formalPar.getType().assignableTo(actParsList.get(i).struct)) {
				report_error("Semanticka greska na liniji " + actParsNotEmpty.getLine() + " : stvarni argument nije istog tipa kao formalni. - ActParsNotEmpty", null);
				break;
			}
			i++;
		}
    	
    	actParsList = new ArrayList<Expr>();
    	currentFunction = null;
	}
	
	public void visit(ActParsExpr actParsExpr) {
		actParsList.add(actParsExpr.getExpr());
	}
	
	public void visit(ActParsExprList actParsExprList) {
    	actParsList.add(actParsExprList.getExpr());
	}
	
	// Term
	
	public void visit(TermMul termMul) {
		if(termMul.getFactor().struct == Tab.intType && termMul.getTerm().struct == Tab.intType) {
			termMul.struct = termMul.getFactor().struct;
		}
		else {
			report_error("Semanticka greska na liniji "+ termMul.getLine()+" : u izrazu za mnozenje tipovi moraju biti int. - TermMul", null);
		}
	}
	
	public void visit(TermNoMul termNoMul) {
		termNoMul.struct = termNoMul.getFactor().struct;
	}
	
	// Factor
	
	public void visit(FactorDesignator factorDesignator) {
		factorDesignator.struct = factorDesignator.getDesignator().obj.getType();
	}
	
	public void visit(FactorFunc factorFunc) {
		if(factorFunc.getDesignator().obj.getKind() != Obj.Meth) {
			report_error("Semanticka greska na liniji " + factorFunc.getLine() + " : factor nije globalna funkcija glavnog programa. - FactorFunc", null);
		} else {
			factorFunc.struct = factorFunc.getDesignator().obj.getType();
		}
	}
	
	public void visit(FactorNumber factorNumber) {
		factorNumber.struct = Tab.intType;
	}
	
	public void visit(FactorChar factorChar) {
		factorChar.struct = Tab.charType;
	}
	
	public void visit(FactorBool factorBool) {
		factorBool.struct = TabExtended.boolType;
	}
	
	public void visit(FactorNew factorNew) {
		if(factorNew.getExpr().struct.getKind() != Struct.Int) {
			report_error("Semanticka greska na liniji "+ factorNew.getLine() + " : vrednost u uglastim zagradama mora biti tipa int. - FactorNew", null);
		}
		
		if(factorNew.getType().struct.getKind() == StructExtended.Set) {
			// creating set
			factorNew.struct = TabExtended.setType;
		} else {
			// creating array
			factorNew.struct = new Struct(Struct.Array, factorNew.getType().struct);
		}
	}
	
	public void visit(FactorParen factorExpr) {
		factorExpr.struct = factorExpr.getExpr().struct;
	}
	
	// Type
	
	public void visit(Type type) {
		Obj typeNode = Tab.find(type.getTypeName());
		if(typeNode == Tab.noObj) {
    		report_error("Nije pronadjen tip " + type.getTypeName() + " u tabeli simbola!", null);
			type.struct = Tab.noType;
		} else {
			if(Obj.Type == typeNode.getKind()) {
				type.struct = typeNode.getType();
				currentType = typeNode.getType();
			} else {
    			report_error("Greska: Ime " + type.getTypeName() + " ne predstavlja tip!", type);
    			type.struct = Tab.noType;
			}
		}
	}
}
