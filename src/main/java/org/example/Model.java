import java.util.Set;
import java.util.HashSet;
import java.util.Map;
import java.util.HashMap;
import java.util.Collections;
import java.util.stream.Collectors;


/**
 * The Model class represents the structure of an automaton model. It contains three attributes:
 * a set of states representing the states of the model,
 * a set of transitions representing the transitions between two states of the model,
 * the initial state of the automaton.
 * The states stored in every transitions and the inital state must be contained in the sett of states of the automaton.
 * 
 * @author Myriam MILHA
 */

public class Model {
    private final Set<State> states;
    private final Set<Transition> transitions;
    private State initialState;

    /**Constructor of an empty model
     */
    public Model() {
        states = new HashSet<>();
        transitions = new HashSet<>();
    }

    /** Add a state in the model structure
     * @param state the state to be added
     */
    public void addState(State state) {
        states.add(state);
    }

    /** Add a transition in the model structure
     * @param from the origin state
     * @param to the destination state
     * @param label the label of the transition
     * 
     * @exception IllegalArgumentException if from or to not contained in the attribute states
     */
    public void addTransition(State from, State to, String label) {
        if (!states.contains(from) || !states.contains(to)) {
            throw new IllegalArgumentException("Both states must be in the model before adding a transition");
        }
        transitions.add(new Transition(from,to,label));
    }


    /** Set the initial state of the model
     * 
     * @param state the state to be put as the initial state
     * 
     * @exception IllegalArgumentException if state is not contained in the attribute states
     */
    public void setInitialState(State state) {
        if (!states.contains(state)) {
            throw new IllegalArgumentException("Initial state must be in the model");
        }
        this.initialState = state;
    }

    //this function is for getting all the states that could be reached from the current state in on step
    //this is very important later when we wanna do the A and E and basically most of the operators
    //because we implemented only some 6 algorithms and the others are done recursively
    /** get the set of states that are successors of the state put in argument
     * 
     * @param state the state to which we want to get the successors
     * @return the set of all successors to state
     * 
     * @exception IllegalArgumentException if state is not contained in the attribute states
     * 
     */
    public Set<State> getNextStates(State state){
        if (!states.contains(state)) {
            throw new IllegalArgumentException("state must be in the model");
        }
        return transitions.stream()
                          .filter(x -> x.getFrom().equals(state))
                          .map(Transition::getTo)
                          .collect(Collectors.toSet());
    }

    /**Get the set of states of the model
     * @return the set of states of the model
     */
    public Set<State> getAllStates() {
        return Collections.unmodifiableSet(states);
    }

    /**Get the sinitial state of the model
     * @return initial state of the model
     */
    public State getInitialState() {
        return initialState;
    }

    /** get the set of states that are predessesor of the state put in argument
     * 
     * @param state the state to which we want to get the predecessors
     * @return the set of all predecessors to state
     * 
     * @exception IllegalArgumentException if state is not contained in the attribute states
     * 
     */
    public Set<State> getPredecessors(State state){
        if (!states.contains(state)) {
            throw new IllegalArgumentException("state must be in the model");
        }
        return transitions.stream()
                          .filter(x -> x.getTo().equals(state))
                          .map(Transition::getFrom)
                          .collect(Collectors.toSet());
    }
    public Set<Transition> getTransitions() {
        return Collections.unmodifiableSet(transitions);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Model{\n");
        sb.append("  Initial state: ").append(initialState).append("\n");
        sb.append("  States: ").append(states.size()).append("\n");
        sb.append("  Transitions:\n");
        sb.append(transitions).append("\n");
        
        sb.append("}");
        return sb.toString();



    }
}