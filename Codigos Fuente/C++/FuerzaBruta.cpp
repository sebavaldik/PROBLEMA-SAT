#include <iostream>
#include <vector>
#include <cmath>
#include <chrono>
#include <random>
#include <algorithm>
using namespace std;
using namespace chrono;

using Formula = vector<vector<int>>;
using Assignment = vector<int>;

bool evaluateFormula(const Formula& formula, const Assignment& assignment) {
    for (const auto& clause : formula) {
        bool satisfied = false;
        for (int literal : clause) {
            int var = abs(literal) - 1;
            if (literal > 0 && assignment[var] == 1) { satisfied = true; break; }
            if (literal < 0 && assignment[var] == 0) { satisfied = true; break; }
        }
        if (!satisfied) return false;
    }
    return true;
}

pair<bool, Assignment> bruteForceSAT(const Formula& formula, int numVars) {
    long long total = 1LL << numVars;
    Assignment assignment(numVars);
    for (long long mask = 0; mask < total; mask++) {
        for (int i = 0; i < numVars; i++)
            assignment[i] = (mask >> i) & 1;
        if (evaluateFormula(formula, assignment))
            return {true, assignment};
    }
    return {false, {}};
}

Formula generate3SAT(int numVars, int numClauses, mt19937& rng) {
    Formula formula;
    vector<int> vars(numVars);
    iota(vars.begin(), vars.end(), 1);
    uniform_int_distribution<int> sign_dist(0, 1);
    for (int j = 0; j < numClauses; j++) {
        shuffle(vars.begin(), vars.end(), rng);
        vector<int> clause(3);
        for (int k = 0; k < 3; k++)
            clause[k] = sign_dist(rng) ? vars[k] : -vars[k];
        formula.push_back(clause);
    }
    return formula;
}

int main() {
    cout << "=== Fuerza Bruta SAT (C++) ===" << endl << endl;
    mt19937 rng(42);
    vector<int> sizes = {5, 10, 15, 18};
    for (int n : sizes) {
        int m = static_cast<int>(4.3 * n);
        Formula formula = generate3SAT(n, m, rng);
        auto start = high_resolution_clock::now();
        auto [sat, assignment] = bruteForceSAT(formula, n);
        auto end = high_resolution_clock::now();
        double elapsed = duration<double, milli>(end - start).count();
        printf("n=%2d, m=%3d | %s | Tiempo: %.2f ms\n",
               n, m, sat ? "SAT" : "UNSAT", elapsed);
        if (sat) {
            cout << "         Asignacion: [";
            for (int i = 0; i < n; i++) cout << assignment[i] << (i<n-1?", ":"");
            cout << "]\n";
        }
    }
    return 0;
}