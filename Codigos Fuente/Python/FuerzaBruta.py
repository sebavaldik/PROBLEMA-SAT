# sat_brute_force.py
import time
import random

def evaluate_formula(formula, assignment):
    """Evalúa si una asignación satisface la fórmula."""
    for clause in formula:
        clause_satisfied = False
        for literal in clause:
            var = abs(literal)
            value = assignment[var - 1]
            if literal > 0 and value == 1:
                clause_satisfied = True
                break
            elif literal < 0 and value == 0:
                clause_satisfied = True
                break
        if not clause_satisfied:
            return False
    return True

def brute_force_sat(formula, num_vars):
    """Fuerza bruta: prueba las 2^n asignaciones posibles."""
    for mask in range(1 << num_vars):
        assignment = [(mask >> i) & 1 for i in range(num_vars)]
        if evaluate_formula(formula, assignment):
            return True, assignment
    return False, None

def generate_3sat(num_vars, num_clauses):
    """Genera una instancia 3-SAT aleatoria."""
    formula = []
    for _ in range(num_clauses):
        vars_chosen = random.sample(range(1, num_vars + 1), 3)
        clause = [v if random.random() > 0.5 else -v for v in vars_chosen]
        formula.append(clause)
    return formula

if __name__ == "__main__":
    print("=== Fuerza Bruta SAT (Python) ===\n")
    for n in [5, 10, 15, 18]:
        m = int(4.3 * n)
        formula = generate_3sat(n, m)
        start = time.time()
        sat, assignment = brute_force_sat(formula, n)
        elapsed = (time.time() - start) * 1000
        result = "SAT" if sat else "UNSAT"
        print(f"n={n:2d}, m={m:3d} | {result} | Tiempo: {elapsed:.2f} ms")
        if sat:
            print(f"         Asignación: {assignment}")