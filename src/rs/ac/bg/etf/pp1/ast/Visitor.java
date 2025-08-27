// generated with ast extension for cup
// version 0.8
// 20/7/2025 6:50:2


package rs.ac.bg.etf.pp1.ast;

public interface Visitor { 

    public void visit(Designator Designator);
    public void visit(Factor Factor);
    public void visit(Assignop Assignop);
    public void visit(Mulop Mulop);
    public void visit(DesignatorStatement DesignatorStatement);
    public void visit(VarList VarList);
    public void visit(Expr Expr);
    public void visit(ProgDeclList ProgDeclList);
    public void visit(VarDeclList VarDeclList);
    public void visit(MethodSignature MethodSignature);
    public void visit(VarDecl VarDecl);
    public void visit(ActParsOption ActParsOption);
    public void visit(Addop Addop);
    public void visit(Statement Statement);
    public void visit(ConstVal ConstVal);
    public void visit(Setop Setop);
    public void visit(ConstList ConstList);
    public void visit(Term Term);
    public void visit(ActPars ActPars);
    public void visit(StatementList StatementList);
    public void visit(Epsilon Epsilon);
    public void visit(Union Union);
    public void visit(Mod Mod);
    public void visit(Div Div);
    public void visit(Mul Mul);
    public void visit(Minus Minus);
    public void visit(Plus Plus);
    public void visit(Assign Assign);
    public void visit(Type Type);
    public void visit(FactorParen FactorParen);
    public void visit(FactorNew FactorNew);
    public void visit(FactorBool FactorBool);
    public void visit(FactorChar FactorChar);
    public void visit(FactorNumber FactorNumber);
    public void visit(FactorFunc FactorFunc);
    public void visit(FactorDesignator FactorDesignator);
    public void visit(TermNoMul TermNoMul);
    public void visit(TermMul TermMul);
    public void visit(ActParsExprList ActParsExprList);
    public void visit(ActParsExpr ActParsExpr);
    public void visit(ActParsEmpty ActParsEmpty);
    public void visit(ActParsNotEmpty ActParsNotEmpty);
    public void visit(ExprAdd ExprAdd);
    public void visit(ExprMinus ExprMinus);
    public void visit(ExprRegular ExprRegular);
    public void visit(DesignatorArr DesignatorArr);
    public void visit(DesignatorIdent DesignatorIdent);
    public void visit(DesignatorStatementSet DesignatorStatementSet);
    public void visit(DesignatorStatementDec DesignatorStatementDec);
    public void visit(DesignatorStatementInc DesignatorStatementInc);
    public void visit(DesignatorStatementFunc DesignatorStatementFunc);
    public void visit(DesignatorStatementAssign DesignatorStatementAssign);
    public void visit(StatementError StatementError);
    public void visit(PrintStatementWithNum PrintStatementWithNum);
    public void visit(PrintStatement PrintStatement);
    public void visit(ReadStatement ReadStatement);
    public void visit(StatementDesignator StatementDesignator);
    public void visit(StatementListEmpty StatementListEmpty);
    public void visit(StatementListNotEmpty StatementListNotEmpty);
    public void visit(VarDeclListEmpty VarDeclListEmpty);
    public void visit(VariableDeclList VariableDeclList);
    public void visit(MethodSignatureError MethodSignatureError);
    public void visit(MainMethodSignature MainMethodSignature);
    public void visit(MethodDecl MethodDecl);
    public void visit(EmptyVarList EmptyVarList);
    public void visit(VarArrList VarArrList);
    public void visit(VarNoArrList VarNoArrList);
    public void visit(VarArrDecl VarArrDecl);
    public void visit(VarNoArrDecl VarNoArrDecl);
    public void visit(ConstListEmpty ConstListEmpty);
    public void visit(ConstListNotEmpty ConstListNotEmpty);
    public void visit(ConstBool ConstBool);
    public void visit(ConstChar ConstChar);
    public void visit(ConstNum ConstNum);
    public void visit(ConstDecl ConstDecl);
    public void visit(ProgDeclError ProgDeclError);
    public void visit(ProgNoDecl ProgNoDecl);
    public void visit(ProgVarDecl ProgVarDecl);
    public void visit(ProgConstDecl ProgConstDecl);
    public void visit(ProgName ProgName);
    public void visit(Program Program);

}
