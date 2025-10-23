package analyzer.visitors;

import java.util.ArrayList;
import java.util.List;
import org.eclipse.jdt.core.dom.*;

//identifier les appels de méthodes (m() et super.m()) dans le code
public class MethodInvocationVisitor extends ASTVisitor {
    private List<MethodInvocation> appels = new ArrayList<>();
    private List<SuperMethodInvocation> appelsSuper = new ArrayList<>();

    private List<String> classesCible = new ArrayList<>();

    @Override
    public boolean visit(MethodInvocation node) {
        appels.add(node);
        // Si la méthode est appelée sur un objet (ex: car.drive())
        if (node.getExpression() != null) {
            classesCible.add(node.getExpression().toString());
        } else {
            classesCible.add("this");
        }
        return super.visit(node);
    }

    @Override
    public boolean visit(SuperMethodInvocation node) {
        appelsSuper.add(node);
        classesCible.add("super");
        return super.visit(node);
    }

    public List<MethodInvocation> getAppels() {
        return appels;
    }

    public List<SuperMethodInvocation> getAppelsSuper() {
        return appelsSuper;
    }
    public List<String> getClassesCible() {
        return classesCible;
    }
}
