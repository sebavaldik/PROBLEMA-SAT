#include <iostream>
#include <vector>
#include <unordered_map>
#include <set>
#include <chrono>
#include <random>
#include <algorithm>
#include <optional>
using namespace std;
using namespace chrono;

using Formula = vector<vector<int>>;
using Assignment = unordered_map<int, bool>;

optional<Formula> simplify(const Formula& formula, const Assignment& assignment) {
    Formula newFormula;
    for (const auto& clause : formula) {
        vector<int> newClause;
        bool satisfied = false;
        for (int literal : clause) {
            int var = abs(literal);
            auto it = assignment.find(var);
            if (it != assignment.end()) {
                bool val = it->second;
                if ((literal > 0 && val) || (literal < 0 && !val)) { satisfied = true; break; }
            } else {
                newClause.push_back(literal);
            }
        }
        if (!satisfied) {
            if (newClause.empty()) return nullopt; // Contradicción
            newFormula.push_back(newClause);
        }
    }
    return newFormula;
}

optional<Assignment> unitPropagate(Formula& formula, Assignment assignment) {
    bool changed = true;
    while (changed) {
        changed = false;
        for (const auto& clause : formula) {
            vector<int> unassigned;
            bool satisfied = false;
            for (int literal : clause) {
                int var = abs(literal);
                auto it = assignment.find(var);
                if (it != assignment.end()) {
                    if ((literal > 0 && it->second) || (literal < 0 && !it->second)) { satisfied = true; break; }
                } else {
                    unassigned.push_back(literal);
                }
            }
            if (satisfied) continue;
            if (unassigned.empty()) return nullopt;
            if (unassigned.size() == 1) {
                int lit = unassigned[0];
                assignment[abs(lit)] = (lit > 0);
                changed = true;
            }
        }
        if (changed) {
            auto simplified = simplify(formula, assignment);
            if (!simplified) return nullopt;
            formula = *simplified;
        }
    }
    return assignment;
}

void pureLiteralEliminate(const Formula& formula, Assignment& assignment) {
    unordered_map<int, set<bool>> signs;
    for (const auto& clause : formula)
        for (int literal : clause) {
            int var = abs(literal);
            if (assignment.find(var) == assignment.end())
                signs[var].insert(literal > 0);
        }
    for (const auto& [var, s] : signs)
        if (s.size() == 1) assignment[var] = *s.begin();
}

optional<Assignment> dpll(Formula formula, Assignment assignment, int numVars) {
    auto upResult = unitPropagate(formula, assignment);
    if (!upResult) return nullopt;
    assignment = *upResult;

    auto simplified = simplify(formula, assignment);
    if (!simplified) return nullopt;
    formula = *simplified;

    if (formula.empty()) {
        for (int i = 1; i <= numVars; i++) assignment.emplace(i, true);
        return assignment;
    }

    pureLiteralEliminate(formula, assignment);
    simplified = simplify(formula, assignment);
    if (!simplified) return nullopt;
    formula = *simplified;

    if (formula.empty()) {
        for (int i = 1; i <= numVars; i++) assignment.emplace(i, true);
        return assignment;
    }

    int branchVar = abs(formula[0][0]);

    // Rama verdadera
    Assignment assignTrue = assignment;
    assignTrue[branchVar] = true;
    auto result = dpll(formula, assignTrue, numVars);
    if (result) return result;

    // Rama falsa
    Assignment assignFalse = assignment;
    assignFalse[branchVar] = false;
    return dpll(formula, assignFalse, numVars);
}

Formula generate3SAT(int numVars, int numClauses, mt19937& rng) {
    Formula formula;
    vector<int> vars(numVars);
    iota(vars.begin(), vars.end(), 1);
    uniform_int_distribution<int> sign(0, 1);
    for (int j = 0; j < numClauses; j++) {
        shuffle(vars.begin(), vars.end(), rng);
        formula.push_back({sign(rng) ? vars[0] : -vars[0],
                           sign(rng) ? vars[1] : -vars[1],
                           sign(rng) ? vars[2] : -vars[2]});
    }
    return formula;
}

int main() {
    cout << "=== DPLL SAT (C++) ===" << endl << endl;
    mt19937 rng(42);
    vector<int> sizes = {10, 15, 20, 25, 30};
    for (int n : sizes) {
        int m = static_cast<int>(4.3 * n);
        Formula formula = generate3SAT(n, m, rng);
        auto start = high_resolution_clock::now();
        auto result = dpll(formula, {}, n);
        auto end = high_resolution_clock::now();
        double elapsed = duration<double, milli>(end - start).count();
        printf("n=%2d, m=%3d | %s | Tiempo: %.2f ms\n",
               n, m, result.has_value() ? "SAT" : "UNSAT", elapsed);
    }
    return 0;
}