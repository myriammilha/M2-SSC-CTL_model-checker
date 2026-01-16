import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Quick CTL parser
 * Author       : Étienne André
 * Created      : 2024/10/08
 */



/**
 * Formula is an abstract class representing a CTL formula that will be evaluated in a given automaton model.
 * Every class that extends it is a different type of CTL formula 
 */
public abstract class Formula {
    public abstract String toString();
    public abstract boolean evaluate(State state, Model model);

    protected void markPred(State state, Model model) {
        state.setSatisfies(this, evaluate(state, model));
    }
}

/**
 * an AtomicProposition is a Formula formed by an only atomic proposition.
 */
class AtomicProposition extends Formula {
    private String name;

    public AtomicProposition(String name) {
        this.name = name;
    }



    @Override
    public String toString() {
        return name;
    }
    @Override
    public boolean evaluate(State state, Model model) {
        // Case 1: φ = p
        return state.hasLabel(name);
    }
}

//------------------------------------------------------------
// TRUE / FALSE constants
//------------------------------------------------------------

/**
 * TrueFormula is a Formula representing the boolean constant True.
 */
class TrueFormula extends Formula {
    @Override
    public String toString() {
        return "TRUE";
    }
    @Override
    public boolean evaluate(State state, Model model) {
        return true;
    }
}

/**
 * FalseFormula is a Formula representing the boolean constant False.
 */
class FalseFormula extends Formula {
    @Override
    public String toString() {
        return "FALSE";
    }
    @Override
    public boolean evaluate(State state, Model model) {
        return false;
    }
}


//------------------------------------------------------------
// Logical operators (AND, OR, IMPLIES)
//------------------------------------------------------------
// Negation (NOT)
/**
 * NotFormula is a Formula representing the unary operator NOT.
 */
class NotFormula extends Formula {
    private Formula formula;

    public NotFormula(Formula formula) {
        this.formula = formula;
    }

    public Formula getFormula() {
        return formula;
    }

    @Override
    public String toString() {
        return "NOT " + formula;
    }
    @Override
    public boolean evaluate(State state, Model model) {
        // Case 2: φ = ¬ψ
        formula.markPred(state, model);
        return !state.satisfies(formula);
    }
}

/**
 * AndFormula is a Formula representing the binary operator AND.
 */
class AndFormula extends Formula {
    private Formula left, right;

    public AndFormula(Formula left, Formula right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public String toString() {
        return "(" + left + " AND " + right + ")";
    }
    @Override
    public boolean evaluate(State state, Model model) {
        // Case 3: φ = ψ1 ∧ ψ2
        left.markPred(state, model);
        right.markPred(state, model);
        return state.satisfies(left) && state.satisfies(right);
    }
}

/**
 * OrFormula is a Formula representing the binary OR.
 */
class OrFormula extends Formula {
    private Formula left, right;

    public OrFormula(Formula left, Formula right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public String toString() {
        return "(" + left + " OR " + right + ")";
    }
    @Override
    public boolean evaluate(State state, Model model) {
        // Case 4: φ = ψ1 v ψ2
        left.markPred(state, model);
        right.markPred(state, model);
        return state.satisfies(left) || state.satisfies(right);
    }
}

/**
 * ImpliesFormula is a Formula representing the binary operator =>.
 */
class ImpliesFormula extends Formula {
    private Formula left, right;

    public ImpliesFormula(Formula left, Formula right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public String toString() {
        return "(" + left + " => " + right + ")";
    }
    @Override
    public boolean evaluate(State state, Model model) {
        // Case 5: φ = ψ1 => ψ2
        left.markPred(state, model);
        right.markPred(state, model);
        return !state.satisfies(left) || state.satisfies(right);
    }
}

//------------------------------------------------------------
// Temporal operators (EX, AX, EF, etc.)
//------------------------------------------------------------

/**
 * EFFormula is a Formula representing the temporal operator EF.
 */
class EFFormula extends Formula {
    private Formula formula;

    public EFFormula(Formula formula) {
        this.formula = formula;
    }

    @Override
    public String toString() {
        return "EF " + formula;
    }
    @Override
    public boolean evaluate(State state, Model model) {
        // EFψ = E(TRUE U ψ)
        Formula trueFormula = new TrueFormula();
        Formula euFormula = new EUFormula(trueFormula, formula);
        return euFormula.evaluate(state, model);
    }
}

/**
 * EGFormula is a Formula representing the temporal operator EG.
 */
class EGFormula extends Formula {
    private Formula formula;

    public EGFormula(Formula formula) {
        this.formula = formula;
    }

    @Override
    public String toString() {
        return "EG " + formula;
    }
    @Override
    public boolean evaluate(State state, Model model) {
        // EGψ = ¬(AF ¬ψ)
        Formula notFormula = new NotFormula(formula);
        Formula affFormula = new AFFormula(notFormula);
        Formula EGFormula = new NotFormula(affFormula);
        return EGFormula.evaluate(state, model);
    }
}

/**
 * EUFormula is a Formula representing the temporal operator EU.
 */
class EUFormula extends Formula {
    private Formula phi, psi;

    public EUFormula(Formula phi, Formula psi) {
        this.phi = phi;
        this.psi = psi;
    }

    @Override
    public String toString() {
        return "E (" + phi + ") U (" + psi + ")";
    }
    @Override
    public boolean evaluate(State state, Model model) {
        // Case 5: φ = E(ψ₁ U ψ₂)

        Set<State> satisfied = new HashSet<>();
        Set<State> workList = new HashSet<>();

        for (State s : model.getAllStates()) {
            phi.markPred(s, model);
            psi.markPred(s, model);

            if (s.satisfies(psi)) {
                satisfied.add(s);
                workList.add(s);
            }
        }

        while (!workList.isEmpty()) {
            State s = workList.iterator().next();
            workList.remove(s);

            for (State pred : model.getPredecessors(s)) {
                if (!satisfied.contains(pred) && pred.satisfies(phi)) {
                    satisfied.add(pred);
                    workList.add(pred);
                }
            }
        }

        boolean result = satisfied.contains(state);
        state.setSatisfies(this, result);
        return result;
    }
}


/**
 * EXFormula is a Formula representing the temporal operator EX.
 */
class EXFormula extends Formula {
    private Formula formula;

    public EXFormula(Formula formula) {
        this.formula = formula;
    }

    @Override
    public String toString() {
        return "EX " + formula;
    }
    @Override
    public boolean evaluate(State state, Model model) {
        // Case 4: φ = EXψ

        for (State s : model.getAllStates()) {
            formula.markPred(s, model);
        }

        Set<State> nextStates = model.getNextStates(state);
        for (State nextState : nextStates) {
            if (nextState.satisfies(formula)) {
                state.setSatisfies(this, true);
                return true;
            }
        }

        state.setSatisfies(this, false);
        return false;
    }
}

/**
 * AFFormula is a Formula representing the temporal operator AF.
 */
class AFFormula extends Formula {
    private Formula formula;

    public AFFormula(Formula formula) {
        this.formula = formula;
    }

    @Override
    public String toString() {
        return "AF " + formula;
    }
    @Override
    public boolean evaluate(State state, Model model) {
        // AFψ = A(TRUE U ψ)
        Formula trueFormula = new TrueFormula();
        Formula afFormula = new AUFormula(trueFormula, formula);
        return afFormula.evaluate(state, model);
    }

}

/**
 * AGFormula is a Formula representing the temporal operator AG.
 */
class AGFormula extends Formula {
    private Formula formula;

    public AGFormula(Formula formula) {
        this.formula = formula;
    }

    @Override
    public String toString() {
        return "AG " + formula;
    }
    @Override
    public boolean evaluate(State state, Model model) {
        // AGψ = ¬(EF ¬ψ)
        Formula notformula = new NotFormula(formula);
        Formula efFormula = new EFFormula(notformula);
        Formula AGFormula = new NotFormula(efFormula);
        return AGFormula.evaluate(state, model);
    }
}

/**
 * AUFormula is a Formula representing the temporal operator AU.
 */
class AUFormula extends Formula {
    private Formula phi, psi;

    public AUFormula(Formula phi, Formula psi) {
        this.phi = phi;
        this.psi = psi;
    }

    @Override
    public String toString() {
        return "A (" + phi + ") U (" + psi + ")";
    }
    @Override
    public boolean evaluate(State state, Model model) {
        // Case 6: φ = A(ψ₁ U ψ₂)

        Set<State> satisfied = new HashSet<>();
        Set<State> workList = new HashSet<>();
        Map<State, Integer> count = new HashMap<>();


        for (State s : model.getAllStates()) {

            phi.markPred(s, model);
            psi.markPred(s, model);


            count.put(s, model.getNextStates(s).size());


            if (s.satisfies(psi)) {
                satisfied.add(s);
                workList.add(s);
            }
        }


        while (!workList.isEmpty()) {

            State s = workList.iterator().next();
            workList.remove(s);


            for (State pred : model.getPredecessors(s)) {
                if (!satisfied.contains(pred) && pred.satisfies(phi)) {

                    count.put(pred, count.get(pred) - 1);


                    if (count.get(pred) == 0) {
                        satisfied.add(pred);
                        workList.add(pred);
                    }
                }
            }
        }


        boolean result = satisfied.contains(state);
        state.setSatisfies(this, result);
        return result;
    }
}

/**
 * AXFormula is a Formula representing the temporal operator AX.
 */
class AXFormula extends Formula {
    private Formula formula;

    
    public AXFormula(Formula formula) {
        this.formula = formula;
    }

    @Override
    public String toString() {
        return "AX " + formula;
    }
    @Override
    public boolean evaluate(State state, Model model) {
        // AXψ = ¬(EX ¬ψ)
        Formula notformula = new NotFormula(formula);
        Formula exFormula = new EXFormula(notformula);
        Formula AXFormula = new NotFormula(exFormula);
        return AXFormula.evaluate(state, model);
    }
}
