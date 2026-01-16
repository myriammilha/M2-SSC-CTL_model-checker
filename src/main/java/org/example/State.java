import java.util.Set;
import java.util.HashSet;
import java.util.Map;
import java.util.HashMap;
import java.util.Collections;

/**
 * The State class represents the structure of a state in an automaton model.
 * It contains an identifier and a set of atomic proposition that can be empty.
 * It also contains a map that maps a formula with a boolean : true if the state satisfies it, false if not.
 * 
 * @author Myriam MILHA
 */
public class State {
    private final String id;
    private final Set<String> labels;
    private final Map<Formula, Boolean> satisfaction;

    /**Constructor of a State
     * @param id the identifier of the state
     */
    public State(String id) {
        this.id = id;
        this.labels = new HashSet<>();
        this.satisfaction = new HashMap<>();
    }

    /**Adds an atomic proposition to a state
     * @param label the atomic proposition to be inserted in the state
     */
    public void addLabel(String label) {
        if (label != null && !label.trim().isEmpty()) {
            labels.add(label.trim());
        }
    }

    /**Tests if a state has a given atomic proposition
     * @param label the atomic proposition
     * @return true if the states contains the atomic proposition, false if not
     */
    public boolean hasLabel(String label) {
        return labels.contains(label);
    }


   //this one set if a state verifies a formula or not keeping in mind that we do the thing recursively it's very important to have such functions

    /**Sets the satisfaction of the formula to the state
     * 
     * @param formula the formula for which we set the satisfaction
     * @param value the vaule of the formula's satisfaction for the state 
     * 
     */
    public void setSatisfies(Formula formula, boolean value) {
        satisfaction.put(formula, value);
    }

    /**Gets the satisfaction of a formula for the state
     * @param formula the formula for which we check the satisfaction
     * @return true if we know that the formula is satisfied, ie satisfaction.getValue(formula) == true, false if the formula is not satisfied or we don't know
     */
    public boolean satisfies(Formula formula) {
        return satisfaction.getOrDefault(formula, false);
    }

    /**Get the identifier of the state
     * @return the identifier of the state
     */
    public String getId() {
        return id;
    }

    /**Get all the atomic propositions of the state
     * @return the set of atomic propositions of the state
     */
    public Set<String> getLabels() {
        return Collections.unmodifiableSet(labels);
    }

    @Override
    public String toString() {
        return "State(" + id + ", labels=" + labels + ")";
    }
}
