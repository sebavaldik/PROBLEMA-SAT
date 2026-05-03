# sat_dpll.py
import time
import random
import copy

def unit_propagate(formula, assignment):
    """Aplica propagación de cláusulas unitarias hasta punto fijo."""
    changed = True
    while changed:
        changed = False
        for clause in formula:
            unassigned = []
            clause_true = False
            for literal in clause:
                var = abs(literal)
                if var in assignment:
                    val = assignment[var]
                    if (literal > 0 and val) or (literal < 0 and not val):
                        clause_true = True
                        break
                else:
                    unassigned.append(literal)
            if clause_true:
                continue
            if len(unassigned) == 0:
                return None  # Contradicción
            if len(unassigned) == 1:
                lit = unassigned[0]
                var = abs(lit)
                assignment[var] = (lit > 0)
                changed = True
    return assignment

def pure_literal_eliminate(formula, assignment):
    """Elimina literales puros."""
    literal_signs = {}
    for clause in formula:
        for literal in clause:
            var = abs(literal)
            if var not in assignment:
                if var not in literal_signs:
                    literal_signs[var] = set()
                literal_signs[var].add(literal > 0)
    for var, signs in literal_signs.items():
        if len(signs) == 1:
            assignment[var] = list(signs)[0]
    return assignment

def simplify(formula, assignment):
    """Simplifica la fórmula dado el estado actual de asignación."""
    new_formula = []
    for clause in formula:
        new_clause = []
        clause_satisfied = False
        for literal in clause:
            var = abs(literal)
            if var in assignment:
                val = assignment[var]
                if (literal > 0 and val) or (literal < 0 and not val):
                    clause_satisfied = True
                    break
            else:
                new_clause.append(literal)
        if not clause_satisfied:
            if len(new_clause) == 0:
                return None  # Cláusula vacía → contradicción
            new_formula.append(new_clause)
    return new_formula

def dpll(formula, assignment, num_vars):
    """Algoritmo DPLL recursivo."""
    # Unit Propagation
    assignment = unit_propagate(formula, assignment)
    if assignment is None:
        return None

    # Simplificar fórmula
    formula = simplify(formula, assignment)
    if formula is None:
        return None
    if len(formula) == 0:
        # Completar asignación con valores por defecto
        for i in range(1, num_vars + 1):
            if i not in assignment:
                assignment[i] = True
        return assignment

    # Pure Literal Elimination
    assignment = pure_literal_eliminate(formula, assignment)
    formula = simplify(formula, assignment)
    if formula is None:
        return None
    if len(formula) == 0:
        for i in range(1, num_vars + 1):
            if i not in assignment:
                assignment[i] = True
        return assignment

    # Elegir variable libre (primer literal de primera cláusula)
    branch_var = abs(formula[0][0])

    # Rama verdadera
    assign_true = copy.copy(assignment)
    assign_true[branch_var] = True
    result = dpll([c[:] for c in formula], assign_true, num_vars)
    if result is not None:
        return result

    # Rama falsa
    assign_false = copy.copy(assignment)
    assign_false[branch_var] = False
    return dpll([c[:] for c in formula], assign_false, num_vars)

def solve_dpll(formula, num_vars):
    result = dpll([c[:] for c in formula], {}, num_vars)
    if result is None:
        return False, None
    return True, [result.get(i+1, True) for i in range(num_vars)]

def generate_3sat(num_vars, num_clauses):
    formula = []
    for _ in range(num_clauses):
        vars_chosen = random.sample(range(1, num_vars + 1), 3)
        clause = [v if random.random() > 0.5 else -v for v in vars_chosen]
        formula.append(clause)
    return formula

if __name__ == "__main__":
    print("=== DPLL SAT (Python) ===\n")
    for n in [10, 15, 20, 25, 30]:
        m = int(4.3 * n)
        formula = generate_3sat(n, m)
        start = time.time()
        sat, assignment = solve_dpll(formula, n)
        elapsed = (time.time() - start) * 1000
        result = "SAT" if sat else "UNSAT"
        print(f"n={n:2d}, m={m:3d} | {result} | Tiempo: {elapsed:.2f} ms")