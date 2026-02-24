package madlang.test;

import java.util.Arrays;

import madlang.PrettyPrinter;
import madlang.ast.Ast;
import madlang.ast.Expr;
import madlang.ast.Stmt;

public final class TestPrograms {
  private TestPrograms() {}

  public static void runAll() {
    System.out.println("== test1 ==");
    System.out.print(PrettyPrinter.pretty(test1()));

    System.out.println("== test2 ==");
    System.out.print(PrettyPrinter.pretty(test2()));

    System.out.println("== test_netid ==");
    System.out.print(PrettyPrinter.pretty(test3()));
  }

  /**
   * x: int = 123;
   *
   * fn f(a: int, b: int): int {
   *   return -a + a * b - b;
   * }
   */
  public static Ast.Program test1() {
    Ast.GlobalVarDecl xDecl = new Ast.GlobalVarDecl(
      "x",
      Ast.Type.INT,
      new Expr.IntLit(123)
    );
    Ast.Param aParam = new Ast.Param("a", Ast.Type.INT);
    Ast.Param bParam = new Ast.Param("b", Ast.Type.INT);
    Expr expr =
      new Expr.Binary(
        new Expr.Binary(
          new Expr.Unary(
            Expr.UnOp.NEG,
            new Expr.Var("a")
          ),
          Expr.BinOp.ADD,
          new Expr.Binary(
            new Expr.Var("a"),
            Expr.BinOp.MUL,
            new Expr.Var("b")
          )
        ),
        Expr.BinOp.SUB,
        new Expr.Var("b")
      );
    Stmt.Block fBody = new Stmt.Block(
      Arrays.asList(
        new Stmt.Return(expr)
      )
    );
    Ast.FunDecl fDecl = new Ast.FunDecl(
      "f",
      Arrays.asList(aParam, bParam),
      Ast.Type.INT,
      fBody
    );
    return new Ast.Program(
      Arrays.<Ast.Decl>asList(xDecl, fDecl)
    );
  }

  /**
   * TODO: hard-code the AST for the example in README.md.
   */
  public static Ast.Program test2() {

    Ast.Param xParam = new Ast.Param("x", Ast.Type.INT);
    Ast.Param yParam = new Ast.Param("y", Ast.Type.INT);

    // r = r + 10;
    Stmt.Assign rPlus10 =
            new Stmt.Assign(
                    "r",
                    new Expr.Binary(
                            new Expr.Var("r"),
                            Expr.BinOp.ADD,
                            new Expr.IntLit(10)
                    )
            );

    // return y * y;
    Stmt.Return innerReturn =
            new Stmt.Return(
                    new Expr.Binary(
                            new Expr.Var("y"),
                            Expr.BinOp.MUL,
                            new Expr.Var("y")
                    )
            );

    Stmt.Block innerBody =
            new Stmt.Block(
                    Arrays.asList(rPlus10, innerReturn)
            );

    Ast.FunDecl innerDecl =
            new Ast.FunDecl(
                    "Inner",
                    Arrays.asList(yParam),
                    Ast.Type.INT,
                    innerBody
            );

    // r = r + Inner(i);
    Stmt.Assign rPlusInner =
            new Stmt.Assign(
                    "r",
                    new Expr.Binary(
                            new Expr.Var("r"),
                            Expr.BinOp.ADD,
                            new Expr.Call(
                                    "Inner",
                                    Arrays.asList(new Expr.Var("i"))
                            )
                    )
            );

    Stmt.Block ifBody =
            new Stmt.Block(
                    Arrays.asList(rPlusInner)
            );

    // if (i % 2 == 0) { ... }
    Stmt.If ifStmt =
            new Stmt.If(
                    new Expr.Binary(
                            new Expr.Binary(
                                    new Expr.Var("i"),
                                    Expr.BinOp.MOD,
                                    new Expr.IntLit(2)
                            ),
                            Expr.BinOp.EQ,
                            new Expr.IntLit(0)
                    ),
                    ifBody,
                    null
            );

    // i = i + 1;
    Stmt.Assign iPlus1 =
            new Stmt.Assign(
                    "i",
                    new Expr.Binary(
                            new Expr.Var("i"),
                            Expr.BinOp.ADD,
                            new Expr.IntLit(1)
                    )
            );

    Stmt.Block whileBody =
            new Stmt.Block(
                    Arrays.asList(ifStmt, iPlus1)
            );

    // while (i < x) { ... }
    Stmt.While whileStmt =
            new Stmt.While(
                    new Expr.Binary(
                            new Expr.Var("i"),
                            Expr.BinOp.LT,
                            new Expr.Var("x")
                    ),
                    whileBody
            );

    Stmt.VarDef rDef =
            new Stmt.VarDef("r", Ast.Type.INT, new Expr.IntLit(0));

    Stmt.VarDef iDef =
            new Stmt.VarDef("i", Ast.Type.INT, new Expr.IntLit(0));

    Stmt.Return outerReturn =
            new Stmt.Return(new Expr.Var("r"));

    Stmt.Block outerBody =
            new Stmt.Block(
                    Arrays.asList(
                            rDef,
                            iDef,
                            new Stmt.FunDef(innerDecl),
                            whileStmt,
                            outerReturn
                    )
            );

    Ast.FunDecl outerDecl =
            new Ast.FunDecl(
                    "Outer",
                    Arrays.asList(xParam),
                    Ast.Type.INT,
                    outerBody
            );

    Stmt.VarDef mainRDef =
            new Stmt.VarDef(
                    "r",
                    Ast.Type.INT,
                    new Expr.Call(
                            "Outer",
                            Arrays.asList(new Expr.IntLit(5))
                    )
            );

    Stmt.ExprStmt outputCall =
            new Stmt.ExprStmt(
                    new Expr.Call(
                            "output",
                            Arrays.asList(new Expr.Var("r"))
                    )
            );

    Stmt.Block mainBody =
            new Stmt.Block(
                    Arrays.asList(
                            mainRDef,
                            outputCall,
                            new Stmt.Return(new Expr.IntLit(0))
                    )
            );

    Ast.FunDecl mainDecl =
            new Ast.FunDecl(
                    "main",
                    Arrays.asList(),
                    Ast.Type.INT,
                    mainBody
            );

    return new Ast.Program(
            Arrays.<Ast.Decl>asList(outerDecl, mainDecl)
    );
  }


/**
 * TODO: Choose a program and hard-code its AST as a test case.
 *
 * Requirements:
 * 1. The constructed AST must represent a valid MadLang program.
 * 2. The program must contain your own NetID as an identifier
 *    (e.g., variable name, function name, or parameter name).
 * 3. Both the source program and its pretty-printed output should
 *    contain no more than 20 lines of code.
 */
public static Ast.Program test3() {

  // fn arsobol(x: int): int { return x + 1; }
  Ast.Param xParam = new Ast.Param("x", Ast.Type.INT);

  Stmt.Return ret =
          new Stmt.Return(
                  new Expr.Binary(
                          new Expr.Var("x"),
                          Expr.BinOp.ADD,
                          new Expr.IntLit(1)
                  )
          );

  Stmt.Block body =
          new Stmt.Block(
                  java.util.Arrays.asList(ret)
          );

  Ast.FunDecl arsobolFun =
          new Ast.FunDecl(
                  "arsobol",
                  java.util.Arrays.asList(xParam),
                  Ast.Type.INT,
                  body
          );

  return new Ast.Program(
          java.util.Arrays.<Ast.Decl>asList(arsobolFun)
  );
}


}
