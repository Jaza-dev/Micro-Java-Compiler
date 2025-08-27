// generated with ast extension for cup
// version 0.8
// 20/7/2025 6:50:2


package rs.ac.bg.etf.pp1.ast;

public class MainMethodSignature extends MethodSignature {

    private String metName;

    public MainMethodSignature (String metName) {
        this.metName=metName;
    }

    public String getMetName() {
        return metName;
    }

    public void setMetName(String metName) {
        this.metName=metName;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("MainMethodSignature(\n");

        buffer.append(" "+tab+metName);
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [MainMethodSignature]");
        return buffer.toString();
    }
}
