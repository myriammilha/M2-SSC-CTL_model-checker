/**
 * The transition class represent the transition from one state to another in an automaton model. 
 * Each Transition has an origin state called from, and a destination state called to. These attributes cannot get the value null.
 * A transition can also have a label that is used in case of synchronized automatons.
 * If a trabsition does not have a label, the label attribute gets the value null.
 * 
 * @author Myriam MILHA
 */

public class Transition {
    private final State from;
    private final State to;
    private final String label;

    /**Constructor of a Transition
     * @param f the origin state
     * @param t the destination state
     * @param label the label of the transition.
     * 
     * @exception IllegalArgumentException if one of the states is null
     */
    public Transition(State f, State t, String l){
        if(f == null || t == null){
            throw new IllegalArgumentException("states cannot be null");
        }
        
        from = f;
        to = t;
        label = l;
    }

    /**Get the origin state of the transition
     * @return the origin state of the transition
     */
    public State getFrom(){
        return from;
    }

    /**Get the destination state of the transition
     * @return the destination state of the transition
     */
    public State getTo(){
        return to;
    }

    /**Get the labe of the transition
     * @return the label of the transition, null if no label
     */
    public String getLabel(){
        return label;
    }

    @Override
    public String toString(){
        return "( "+ from + " -> " + to + ": " + label + ")\n";
    }
}