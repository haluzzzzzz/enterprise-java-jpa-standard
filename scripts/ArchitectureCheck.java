import com.sun.source.tree.*;
import com.sun.source.util.*;
import javax.tools.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class ArchitectureCheck extends TreePathScanner<Void, Void> {
    private final Trees trees;
    private int violations;

    ArchitectureCheck(JavacTask task) { trees = Trees.instance(task); }

    private void flag(Tree node, String rule) {
        var unit = getCurrentPath().getCompilationUnit();
        long offset = trees.getSourcePositions().getStartPosition(unit, node);
        System.err.printf("%s:%d %s%n", unit.getSourceFile().getName(),
                unit.getLineMap().getLineNumber(offset), rule);
        violations++;
    }

    @Override
    public Void visitVariable(VariableTree v, Void unused) {
        var parent = getCurrentPath().getParentPath().getLeaf();
        if (parent instanceof ClassTree type) {
            for (var annotation : v.getModifiers().getAnnotations()) {
                if (annotation.getAnnotationType().toString().matches("(.*[.])?(Autowired|Inject|Resource)")) {
                    flag(v, "FIELD_INJECTION");
                }
            }
            if (type.getSimpleName().toString().endsWith("Controller")
                    && v.getType().toString().endsWith("Repository")) {
                flag(v, "CONTROLLER_REPOSITORY");
            }
        }
        return super.visitVariable(v, unused);
    }

    @Override
    public Void visitMethodInvocation(MethodInvocationTree call, Void unused) {
        if (call.getMethodSelect() instanceof MemberSelectTree method
                && method.getExpression().toString().matches("(?i).*(repository|repo)")) {
            for (var path = getCurrentPath().getParentPath(); path != null; path = path.getParentPath()) {
                var node = path.getLeaf();
                if (node instanceof ForLoopTree || node instanceof EnhancedForLoopTree
                        || node instanceof WhileLoopTree || node instanceof DoWhileLoopTree) {
                    flag(call, "REPOSITORY_IN_LOOP");
                    break;
                }
            }
        }
        return super.visitMethodInvocation(call, unused);
    }

    public static void main(String[] args) throws Exception {
        var compiler = ToolProvider.getSystemJavaCompiler();
        var diagnostics = new DiagnosticCollector<JavaFileObject>();
        try (var manager = compiler.getStandardFileManager(diagnostics, null, StandardCharsets.UTF_8);
             var paths = Files.walk(Path.of(args[0]))) {
            var sources = paths.filter(p -> p.toString().endsWith(".java")).toList();
            if (sources.isEmpty()) throw new IllegalArgumentException("No Java files");
            var task = (JavacTask) compiler.getTask(null, manager, diagnostics,
                    List.of("-proc:none"), null, manager.getJavaFileObjectsFromPaths(sources));
            var check = new ArchitectureCheck(task);
            for (var unit : task.parse()) check.scan(unit, null);
            for (var problem : diagnostics.getDiagnostics()) {
                if (problem.getKind() == Diagnostic.Kind.ERROR) {
                    throw new IllegalArgumentException(problem.toString());
                }
            }
            if (check.violations > 0) System.exit(1);
            System.out.println("Checked " + sources.size() + " Java files");
        }
    }
}
