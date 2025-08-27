package rs.ac.bg.etf.pp1;

import rs.etf.pp1.symboltable.*;
import rs.etf.pp1.symboltable.concepts.*;

public class TabExtended extends Tab {
	
	public static final Struct boolType = new Struct(Struct.Bool);
	public static final StructExtended setType = new StructExtended(StructExtended.Set, intType);
	
	// global methods
	public static Obj addObj, addAllObj;
	
	public static void init() {
		Tab.init();
		Scope universe = Tab.currentScope;
		universe.addToLocals(new Obj(Obj.Type, "bool", TabExtended.boolType));
		universe.addToLocals(new Obj(Obj.Type, "set", TabExtended.setType));
		
		universe.addToLocals(addObj = new Obj(Obj.Meth, "add", noType, 0, 2));
		{
			openScope();
			currentScope.addToLocals(new Obj(Obj.Var, "a", setType, 0, 1));
			currentScope.addToLocals(new Obj(Obj.Var, "b", intType, 0, 1));
			addObj.setLocals(currentScope.getLocals());
			closeScope();
		}
		
		universe.addToLocals(addAllObj = new Obj(Obj.Meth, "addAll", noType, 0, 2));
		{
			openScope();
			currentScope.addToLocals(new Obj(Obj.Var, "a", setType, 0, 1));
			currentScope.addToLocals(new Obj(Obj.Var, "b", new Struct(Struct.Array, intType), 0, 1));
			addAllObj.setLocals(currentScope.getLocals());
			closeScope();
		}
	}

	
}