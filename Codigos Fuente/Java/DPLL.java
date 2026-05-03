package Java;

import java.util.*;

public class DPLL {

    static List<List<Integer>> simplify(List<List<Integer>> formula, Map<Integer, Boolean> assignment) {
        List<List<Integer>> newFormula = new ArrayList<>();
        for (List<Integer> clause : formula) {
            List<Integer> newClause = new ArrayList<>();
            boolean satisfied = false;
            for (int literal : clause) {
                int var = Math.abs(literal);
                if (assignment.containsKey(var)) {
                    boolean val = assignment.get(var);
                    if ((literal > 0 && val) || (literal < 0 && !val)) { satisfied = true; break; }
                } else {
                    newClause.add(literal);
                }
            }
            if (!satisfied) {
                if (newClause.isEmpty()) return null; // Contradicción
                newFormula.add(newClause);
            }
        }
        return newFormula;
    }

    static Map<Integer, Boolean> unitPropagate(List<List<Integer>> formula, Map<Integer, Boolean> assignment) {
        boolean changed = true;
        while (changed) {
            changed = false;
            for (List<Integer> clause : formula) {
                List<Integer> unassigned = new ArrayList<>();
                boolean satisfied = false;
                for (int literal : clause) {
                    int var = Math.abs(literal);
                    if (assignment.containsKey(var)) {
                        boolean val = assignment.get(var);
                        if ((literal > 0 && val) || (literal < 0 && !val)) { satisfied = true; break; }
                    } else {
                        unassigned.add(literal);
                    }
                }
                if (satisfied) continue;
                if (unassigned.isEmpty()) return null; // Contradicción
                if (unassigned.size() == 1) {
                    int lit = unassigned.get(0);
                    assignment.put(Math.abs(lit), lit > 0);
                    changed = true;
                }
            }
            if (changed) { formula = simplify(formula, assignment); if (formula == null) return null; }
        }
        return assignment;
    }

    static Map<Integer, Boolean> pureLiteralEliminate(List<List<Integer>> formula, Map<Integer, Boolean> assignment) {
        Map<Integer, Set<Boolean>> signs = new HashMap<>();
        for (List<Integer> clause : formula)
            for (int literal : clause) {
                int var = Math.abs(literal);
                if (!assignment.containsKey(var))
                    signs.computeIfAbsent(var, k -> new HashSet<>()).add(literal > 0);
            }
        for (Map.Entry<Integer, Set<Boolean>> e : signs.entrySet())
            if (e.getValue().size() == 1)
                assignment.put(e.getKey(), e.getValue().iterator().next());
        return assignment;
    }

    static Map<Integer, Boolean> dpll(List<List<Integer>> formula, Map<Integer, Boolean> assignment, int numVars) {
        assignment = unitPropagate(formula, assignment);
        if (assignment == null) return null;

        formula = simplify(formula, assignment);
        if (formula == null) return null;
        if (formula.isEmpty()) {
            for (int i = 1; i <= numVars; i++) assignment.putIfAbsent(i, true);
            return assignment;
        }

        assignment = pureLiteralEliminate(formula, assignment);
        formula = simplify(formula, assignment);
        if (formula == null) return null;
        if (formula.isEmpty()) {
            for (int i = 1; i <= numVars; i++) assignment.putIfAbsent(i, true);
            return assignment;
        }

        int branchVar = Math.abs(formula.get(0).get(0));

        // Rama verdadera
        Map<Integer, Boolean> assignTrue = new HashMap<>(assignment);
        assignTrue.put(branchVar, true);
        Map<Integer, Boolean> result = dpll(deepCopy(formula), assignTrue, numVars);
        if (result != null) return result;

        // Rama falsa
        Map<Integer, Boolean> assignFalse = new HashMap<>(assignment);
        assignFalse.put(branchVar, false);
        return dpll(deepCopy(formula), assignFalse, numVars);
    }

    static List<List<Integer>> deepCopy(List<List<Integer>> formula) {
        List<List<Integer>> copy = new ArrayList<>();
        for (List<Integer> clause : formula) copy.add(new ArrayList<>(clause));
        return copy;
    }

    static List<List<Integer>> generate3SAT(int numVars, int numClauses, Random rand) {
        List<Integer> vars = new ArrayList<>();
        for (int i = 1; i <= numVars; i++) vars.add(i);
        List<List<Integer>> formula = new ArrayList<>();
        for (int j = 0; j < numClauses; j++) {
            Collections.shuffle(vars, rand);
            List<Integer> clause = new ArrayList<>();
            for (int k = 0; k < 3; k++) clause.add(rand.nextBoolean() ? vars.get(k) : -vars.get(k));
            formula.add(clause);
        }
        return formula;
    }

    public static void main(String[] args) {
        System.out.println("=== DPLL SAT (Java) ===\n");
        Random rand = new Random(42);
        int[] sizes = {10, 15, 20, 25, 30};
        for (int n : sizes) {
            int m = (int)(4.3 * n);
            List<List<Integer>> formula = generate3SAT(n, m, rand);
            long start = System.nanoTime();
            Map<Integer, Boolean> result = dpll(formula, new HashMap<>(), n);
            double elapsed = (System.nanoTime() - start) / 1e6;
            String status = (result != null) ? "SAT" : "UNSAT";
            System.out.printf("n=%2d, m=%3d | %s | Tiempo: %.2f ms%n", n, m, status, elapsed);
        }
    }
}
