package Java;

import java.util.*;

public class FuerzaBruta {

    static boolean evaluateFormula(List<List<Integer>> formula, int[] assignment) {
        for (List<Integer> clause : formula) {
            boolean clauseSatisfied = false;
            for (int literal : clause) {
                int var = Math.abs(literal) - 1;
                if (literal > 0 && assignment[var] == 1) { clauseSatisfied = true; break; }
                if (literal < 0 && assignment[var] == 0) { clauseSatisfied = true; break; }
            }
            if (!clauseSatisfied) return false;
        }
        return true;
    }

    static int[] bruteForceSAT(List<List<Integer>> formula, int numVars) {
        long total = 1L << numVars;
        for (long mask = 0; mask < total; mask++) {
            int[] assignment = new int[numVars];
            for (int i = 0; i < numVars; i++)
                assignment[i] = (int)((mask >> i) & 1);
            if (evaluateFormula(formula, assignment))
                return assignment;
        }
        return null;
    }

    static List<List<Integer>> generate3SAT(int numVars, int numClauses, Random rand) {
        List<List<Integer>> formula = new ArrayList<>();
        List<Integer> vars = new ArrayList<>();
        for (int i = 1; i <= numVars; i++) vars.add(i);
        for (int j = 0; j < numClauses; j++) {
            Collections.shuffle(vars, rand);
            List<Integer> clause = new ArrayList<>();
            for (int k = 0; k < 3; k++) {
                int v = vars.get(k);
                clause.add(rand.nextBoolean() ? v : -v);
            }
            formula.add(clause);
        }
        return formula;
    }

    public static void main(String[] args) {
        System.out.println("=== Fuerza Bruta SAT (Java) ===\n");
        Random rand = new Random(42);
        int[] sizes = {5, 10, 15, 18};
        for (int n : sizes) {
            int m = (int)(4.3 * n);
            List<List<Integer>> formula = generate3SAT(n, m, rand);
            long start = System.nanoTime();
            int[] assignment = bruteForceSAT(formula, n);
            double elapsed = (System.nanoTime() - start) / 1e6;
            String result = (assignment != null) ? "SAT" : "UNSAT";
            System.out.printf("n=%2d, m=%3d | %s | Tiempo: %.2f ms%n", n, m, result, elapsed);
            if (assignment != null)
                System.out.printf("         Asignacion: %s%n", Arrays.toString(assignment));
        }
    }
}