import org.antlr.v4.runtime.tree.TerminalNode;
import java.util.*;
import java.util.function.Consumer;

public class MyVisitor extends RuBaseVisitor<Object> {
    private final Map<String, Object> variables = new HashMap<>();
    private final Map<String, Funcion> funciones = new HashMap<>();
    private final Deque<Map<String, Object>> pilaVariables = new ArrayDeque<>();

    private static class Funcion {
        List<String> parametros;
        RuParser.Bloque_de_sentenciaContext cuerpo;
        Funcion(List<String> parametros, RuParser.Bloque_de_sentenciaContext cuerpo) {
            this.parametros = parametros;
            this.cuerpo = cuerpo;
        }
    }

    private static class Retorno extends RuntimeException {
        Object valor;
        Retorno(Object valor) { this.valor = valor; }
    }

    private final Consumer<String> salida;
    public MyVisitor(Consumer<String> salida) {
        this.salida = salida;
    }

    private void pushContext() {
        pilaVariables.push(new HashMap<>(variables));
    }
    private void popContext() {
        variables.clear();
        variables.putAll(pilaVariables.pop());
    }

    @Override public Object visitPrograma(RuParser.ProgramaContext ctx) {
        return visit(ctx.bloque());
    }

    @Override public Object visitBloque(RuParser.BloqueContext ctx) {
        for (RuParser.SentenciaContext s : ctx.sentencia()) {
            visit(s);
        }
        return null;
    }

    @Override public Object visitSentencia(RuParser.SentenciaContext ctx) {
        if (ctx.asignacion() != null) return visit(ctx.asignacion());
        if (ctx.declaracion() != null) return visit(ctx.declaracion());
        if (ctx.definicion_funcion() != null) return visit(ctx.definicion_funcion());
        if (ctx.llamada_funcion_PC() != null) return visit(ctx.llamada_funcion_PC());
        if (ctx.retorno() != null) return visit(ctx.retorno());
        if (ctx.sentencia_if() != null) return visit(ctx.sentencia_if());
        if (ctx.sentencia_while() != null) return visit(ctx.sentencia_while());
        if (ctx.sentencia_for() != null) return visit(ctx.sentencia_for());
        if (ctx.log() != null) return visit(ctx.log());
        if (ctx.imprimir() != null) return visit(ctx.imprimir());
        if (ctx.OTRO() != null) System.err.println("Desconocido: " + ctx.OTRO().getText());
        return null;
    }

    @Override public Object visitAsignacion(RuParser.AsignacionContext ctx) {
        variables.put(ctx.ID().getText(), visit(ctx.expr()));
        return null;
    }

    @Override public Object visitDeclaracion(RuParser.DeclaracionContext ctx) {
        Object valor = ctx.expr() != null ? visit(ctx.expr()) : null;
        variables.put(ctx.ID().getText(), valor);
        return null;
    }

    @Override public Object visitDefinicion_funcion(RuParser.Definicion_funcionContext ctx) {
        List<String> params = ctx.parametros() != null
                ? ctx.parametros().ID().stream().map(TerminalNode::getText).toList()
                : new ArrayList<>();
        funciones.put(ctx.ID().getText(), new Funcion(params, ctx.bloque_de_sentencia()));
        return null;
    }

    @Override public Object visitLlamada_funcion(RuParser.Llamada_funcionContext ctx) {
        Funcion f = funciones.get(ctx.ID().getText());
        if (f == null) throw new RuntimeException("No definido: " + ctx.ID().getText());

        List<Object> args = ctx.argumentos() != null ? (List<Object>) visit(ctx.argumentos()) : new ArrayList<>();
        if (args.size() != f.parametros.size())
            throw new RuntimeException("Cantidad incorrecta de argumentos en " + ctx.ID().getText());

        pushContext();
        for (int i = 0; i < f.parametros.size(); i++) variables.put(f.parametros.get(i), args.get(i));
        Object resultado = null;
        try { visit(f.cuerpo); } catch (Retorno r) { resultado = r.valor; }
        popContext();
        return resultado;
    }

    @Override public Object visitLlamada_funcion_PC(RuParser.Llamada_funcion_PCContext ctx) {
        visit(ctx.llamada_funcion());
        return null;
    }

    @Override public Object visitArgumentos(RuParser.ArgumentosContext ctx) {
        List<Object> args = new ArrayList<>();
        for (RuParser.ExprContext e : ctx.expr()) args.add(visit(e));
        return args;
    }

    @Override public Object visitRetorno(RuParser.RetornoContext ctx) {
        throw new Retorno(visit(ctx.expr()));
    }

    @Override public Object visitSentencia_if(RuParser.Sentencia_ifContext ctx) {
        Object condicion = visit(ctx.bloque_condicional(0).expr());
        if (!(condicion instanceof Boolean)) {
            throw new RuntimeException("Error: La condición del if debe ser booleana");
        }
        if ((Boolean) condicion) {
            visit(ctx.bloque_condicional(0));
            return null;
        }
        for (int i = 1; i < ctx.bloque_condicional().size(); i++) {
            condicion = visit(ctx.bloque_condicional(i).expr());
            if (!(condicion instanceof Boolean)) {
                throw new RuntimeException("Error: La condición del else if debe ser booleana");
            }
            if ((Boolean) condicion) {
                // aqui
                visit(ctx.bloque_condicional(i));
                return null;
            }
        }
        if (ctx.bloque_de_sentencia() != null) {
            visit(ctx.bloque_de_sentencia());
        }
        return null;
    }

    @Override public Object visitSentencia_while(RuParser.Sentencia_whileContext ctx) {
        while (true) {
            Object condicion = visit(ctx.expr());
            if (!(condicion instanceof Boolean)) {
                throw new RuntimeException("Error: La condición del while debe ser booleana");
            }
            if (!(Boolean) condicion) {
                break;
            }
            visit(ctx.bloque_de_sentencia());
        }
        return null;
    }

    @Override public Object visitSentencia_for(RuParser.Sentencia_forContext ctx) {
        if (ctx.declaracion_for() != null) {
            String nombreVar = ctx.declaracion_for().ID().getText();
            Object valor = null;
            if (ctx.declaracion_for().expr() != null) {
                valor = visit(ctx.declaracion_for().expr());
            }
            variables.put(nombreVar, valor);
        } else if (ctx.asignacion_simple() != null) {
            visit(ctx.asignacion_simple());
        }
        while (true) {
            boolean condicion = true;
            if (ctx.expr() != null) {
                Object condVal = visit(ctx.expr());
                if (!(condVal instanceof Boolean)) {
                    throw new RuntimeException("Error: la condición del for debe ser booleana");
                }
                condicion = (Boolean) condVal;
            }

            if (!condicion) break;
            visit(ctx.bloque_de_sentencia());
            if (ctx.actualizacion() != null) {
                visit(ctx.actualizacion());
            }
        }

        return null;
    }

    @Override
    public Object visitAsignacion_simple(RuParser.Asignacion_simpleContext ctx) {
        String nombreVar = ctx.ID().getText();
        Object valor = visit(ctx.expr());
        variables.put(nombreVar, valor);
        return null;
    }

    @Override
    public Object visitIncremento(RuParser.IncrementoContext ctx) {
        String var = ctx.ID().getText();
        Object actual = variables.getOrDefault(var, 0);
        if (actual instanceof Integer) {
            variables.put(var, (Integer) actual + 1);
        } else if (actual instanceof Double) {
            variables.put(var, (Double) actual + 1.0);
        } else {
            throw new RuntimeException("Variable no numérica para incremento: " + var);
        }
        return null;
    }

    @Override
    public Object visitDecremento(RuParser.DecrementoContext ctx) {
        String var = ctx.ID().getText();
        Object actual = variables.getOrDefault(var, 0);
        if (actual instanceof Integer) {
            variables.put(var, (Integer) actual - 1);
        } else if (actual instanceof Double) {
            variables.put(var, (Double) actual - 1.0);
        } else {
            throw new RuntimeException("Variable no numérica para decremento: " + var);
        }
        return null;
    }

    @Override
    public Object visitActualizacion(RuParser.ActualizacionContext ctx) {
        for (var child : ctx.children) {
            if (child instanceof RuParser.Asignacion_simpleContext) {
                visit((RuParser.Asignacion_simpleContext) child);
            } else if (child instanceof RuParser.IncrementoContext) {
                visit((RuParser.IncrementoContext) child);
            } else if (child instanceof RuParser.DecrementoContext) {
                visit((RuParser.DecrementoContext) child);
            } else if (child instanceof RuParser.ExprContext) {
                visit((RuParser.ExprContext) child);
            }
        }
        return null;
    }


    @Override public Object visitLog(RuParser.LogContext ctx) {
        System.out.println("LOG: " + visit(ctx.expr()));
        return null;
    }

    @Override public Object visitImprimir(RuParser.ImprimirContext ctx) {
        Object valor = visit(ctx.expr());
        salida.accept((valor != null ? valor.toString() : "nulo") + "\n");
        return null;
    }

    @Override public Object visitMenosUnarioExpr(RuParser.MenosUnarioExprContext ctx) {
        Object val = visit(ctx.expr());
        if (val instanceof Integer) return -((Integer) val);
        if (val instanceof Double) return -((Double) val);
        return null;
    }

    @Override public Object visitNotExpr(RuParser.NotExprContext ctx) {
        Object valor = visit(ctx.expr());
        if (!(valor instanceof Boolean)) {
            throw new RuntimeException("Error: Operandos deben ser numéricos para !");
        }
        return !(Boolean) valor;
    }

    @Override public Object visitMultiplicacionExpr(RuParser.MultiplicacionExprContext ctx) {
        Object izquierda = visit(ctx.expr(0));
        Object derecha = visit(ctx.expr(1));

        if (!(izquierda instanceof Number) || !(derecha instanceof Number)) {
            throw new RuntimeException("Error: Operandos deben ser numéricos para " + ctx.op.getText());
        }

        double a = ((Number) izquierda).doubleValue();
        double b = ((Number) derecha).doubleValue();

        return switch (ctx.op.getText()) {
            case "*" -> a * b;
            case "/" -> a / b;
            case "%" -> a % b;
            default -> throw new RuntimeException("Operador desconocido: " + ctx.op.getText());
        };
    }

    @Override public Object visitOrExpr(RuParser.OrExprContext ctx) {
        Object izq = visit(ctx.expr(0));
        if ((Boolean) izq) return true;
        return (Boolean) visit(ctx.expr(1));
    }

    @Override public Object visitAndExpr(RuParser.AndExprContext ctx) {
        Object izquierda = visit(ctx.expr(0));
        Object derecha = visit(ctx.expr(1));

        if (!(izquierda instanceof Boolean) || !(derecha instanceof Boolean)) {
            throw new RuntimeException("Error: Operandos deben ser booleanos para &&");
        }

        return (Boolean) izquierda && (Boolean) derecha;
    }

    @Override public Object visitPowExpr(RuParser.PowExprContext ctx) {
        Object izquierda = visit(ctx.expr(0));
        Object derecha = visit(ctx.expr(1));
        if (!(izquierda instanceof Number) || !(derecha instanceof Number)) {
            throw new RuntimeException("Error: Operandos deben ser numéricos para ^");
        }
        double izq = ((Number) izquierda).doubleValue();
        double der = ((Number) derecha).doubleValue();
        return Math.pow(izq, der);
    }

    @Override public Object visitIgualdadExpr(RuParser.IgualdadExprContext ctx) {
        Object a = visit(ctx.expr(0)), b = visit(ctx.expr(1));
        return switch (ctx.op.getText()) {
            case "==" -> Objects.equals(a, b);
            case "!=" -> !Objects.equals(a, b);
            default -> null;
        };
    }

    @Override public Object visitRelacionalExpr(RuParser.RelacionalExprContext ctx) {
        Object izqVal = visit(ctx.expr(0));
        Object derVal = visit(ctx.expr(1));

        if (!(izqVal instanceof Number) || !(derVal instanceof Number)) {
            throw new RuntimeException("Error: Operandos deben ser numéricos para " + ctx.op.getText());
        }

        double a = ((Number) izqVal).doubleValue();
        double b = ((Number) derVal).doubleValue();

        return switch (ctx.op.getText()) {
            case ">=" -> a >= b;
            case "<=" -> a <= b;
            case "<"  -> a < b;
            case ">"  -> a > b;
            default -> null;
        };
    }

    @Override public Object visitAditivaExpr(RuParser.AditivaExprContext ctx) {
        Object izquierda = visit(ctx.expr(0));
        Object derecha = visit(ctx.expr(1));

        if (!(izquierda instanceof Number) || !(derecha instanceof Number)) {
            throw new RuntimeException("Error: Operandos deben ser numéricos para " + ctx.op.getText());
        }

        double a = ((Number) izquierda).doubleValue();
        double b = ((Number) derecha).doubleValue();

        return switch (ctx.op.getText()) {
            case "+" -> a + b;
            case "-" -> a - b;
            default -> throw new RuntimeException("Operador desconocido: " + ctx.op.getText());
        };
    }

    @Override public Object visitParExpr(RuParser.ParExprContext ctx) {
        return visit(ctx.expr());
    }

    @Override public Object visitNumberAtom(RuParser.NumberAtomContext ctx) {
        return ctx.INT() != null ? Integer.parseInt(ctx.INT().getText())
                                 : Double.parseDouble(ctx.FLOAT().getText());
    }

    @Override public Object visitBooleanAtom(RuParser.BooleanAtomContext ctx) {
        return Boolean.parseBoolean(ctx.getText());
    }

    @Override public Object visitIdAtom(RuParser.IdAtomContext ctx) {
        return variables.getOrDefault(ctx.ID().getText(), 0);
    }

    @Override public Object visitStringAtom(RuParser.StringAtomContext ctx) {
        return ctx.STRING().getText().substring(1, ctx.STRING().getText().length() - 1);
    }

    @Override public Object visitNilAtom(RuParser.NilAtomContext ctx) {
        return null;
    }
}
