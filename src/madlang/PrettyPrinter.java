package madlang;

import madlang.ast.Ast;
import madlang.ast.Expr;
import madlang.ast.Stmt;

/**
 * Pretty printer entry point for CS536 MadLang.
 *
 * P1 requirement: implement PrettyPrinter.pretty(program) to return a canonical
 * source representation of the given AST.
 */
public final class PrettyPrinter {
    private PrettyPrinter() {}

    public static String pretty(Ast.Program program) {
        Printer p = new Printer();
        return p.printProgram(program);
    }

    private static final class Printer implements Stmt.Visitor<String>, Expr.Visitor<String> {
        private final StringBuilder out = new StringBuilder();
        private int indent = 0;

        String printProgram(Ast.Program program) {
            for (Ast.Decl d : program.decls) {
                if (d instanceof Ast.GlobalVarDecl g) {
                    out.append(g.name).append(": ").append(g.type.toSource());
                    if (g.initOrNull != null) {
                        out.append(" = ").append(g.initOrNull.accept(this));
                    }
                    out.append(";\n");
                } else if (d instanceof Ast.FunDecl f) {
                    out.append(funDeclToString(f)).append("\n");
                }
            }
            return out.toString();
        }

        private String funDeclToString(Ast.FunDecl f) {
            StringBuilder sb = new StringBuilder();
            sb.append("fn ").append(f.name).append("(");

            for (int i = 0; i < f.params.size(); i++) {
                Ast.Param p = f.params.get(i);
                if (i > 0) sb.append(", ");
                sb.append(p.name).append(": ").append(p.type.toSource());
            }

            sb.append("): ").append(f.returnType.toSource()).append(" ");
            sb.append(f.body.accept(this));
            return sb.toString();
        }

        @Override
        public String visitBlockStmt(Stmt.Block s) {
            StringBuilder sb = new StringBuilder();
            sb.append("{\n");
            indent++;

            for (Stmt inner : s.stmts) {
                sb.append("  ".repeat(indent));
                sb.append(inner.accept(this));
                sb.append("\n");
            }

            indent--;
            sb.append("  ".repeat(indent));
            sb.append("}");
            return sb.toString();
        }

        @Override
        public String visitVarDefStmt(Stmt.VarDef s) {
            String out = s.name + ": " + s.type.toSource();
            if (s.initOrNull != null) out += " = " + s.initOrNull.accept(this);
            return out + ";";
        }

        @Override
        public String visitFunDefStmt(Stmt.FunDef s) {
            return funDeclToString(s.fun);
        }

        @Override
        public String visitAssignStmt(Stmt.Assign s) {
            return s.name + " = " + s.rhs.accept(this) + ";";
        }

        @Override
        public String visitIfStmt(Stmt.If s) {
            StringBuilder sb = new StringBuilder();
            sb.append("if (").append(s.cond.accept(this)).append(") ");
            sb.append(s.thenBranch.accept(this));
            if (s.elseBranchOrNull != null) {
                sb.append(" else ");
                sb.append(s.elseBranchOrNull.accept(this));
            }
            return sb.toString();
        }

        @Override
        public String visitWhileStmt(Stmt.While s) {
            return "while (" + s.cond.accept(this) + ") " + s.body.accept(this);
        }

        @Override
        public String visitReturnStmt(Stmt.Return s) {
            return "return " + s.value.accept(this) + ";";
        }

        @Override
        public String visitExprStmt(Stmt.ExprStmt s) {
            return s.expr.accept(this) + ";";
        }

        @Override
        public String visitIntLitExpr(Expr.IntLit e) {
            return Integer.toString(e.value);
        }

        @Override
        public String visitBoolLitExpr(Expr.BoolLit e) {
            return Boolean.toString(e.value);
        }

        @Override
        public String visitVarExpr(Expr.Var e) {
            return e.name;
        }

        @Override
        public String visitUnaryExpr(Expr.Unary e) {
            return e.op.toSource() + e.expr.accept(this);
        }

        @Override
        public String visitBinaryExpr(Expr.Binary e) {
            return "("
                    + e.left.accept(this)
                    + " " + e.op.toSource() + " "
                    + e.right.accept(this)
                    + ")";
        }

        @Override
        public String visitCallExpr(Expr.Call e) {
            StringBuilder sb = new StringBuilder();
            sb.append(e.callee).append("(");
            for (int i = 0; i < e.args.size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append(e.args.get(i).accept(this));
            }
            sb.append(")");
            return sb.toString();
        }
    }
}
