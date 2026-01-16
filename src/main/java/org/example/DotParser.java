import java.io.*;
import java.nio.file.*;
import java.text.ParseException;
import java.util.*;
import java.util.regex.*;
import java.util.stream.Collectors;


/**The DotParser class is used for constructing the automaton made in a dot file. 
 * 
 * The automaton can either be a simple automaton, or a set of synchronized automatons. In the latest case, the parser construct the synchronized automaton.
 * The synchronized automatons is constructed with the transition labels given. If several transitions does not have a label, we did the choice to not synchronize them.
 * 
 * @author Myriam Milha
 * 
 */

public class DotParser {

    private static final Pattern NODE_PATTERN =
            Pattern.compile("\\s*(\\w+)\\s*\\[\\s*label\\s*=\\s*\"([^\"]*?)\"\\s*\\]\\s*;?");
    private static final Pattern INITIAL_NODE_PATTERN =
            Pattern.compile("\\s*(\\w+)\\s*\\[\\s*shape\\s*=\\s*box\\s*\\]\\s*;?");


    private List<Model> subModels;
    private Model currentModel;
    private Map<String, State> currentStateMap;
    private boolean insideSubgraph;

    /**Constructor of an empty DotParser
     */
    public DotParser() {
        this.subModels = new ArrayList<>();
        this.currentModel = new Model();
        this.currentStateMap = new HashMap<>();
    }

    /**
     * creates a new empty model. The model constructed before is stored in the attribute subModels
     */
    private void createNewModel() {
        subModels.add(currentModel);
        this.currentModel = new Model();
        this.currentStateMap = new HashMap<>();
        
    }

    /**Parses a .dot file to construct an automaton.
     * 
     * @param filename the name of the .dot file
     * @return a Model which is the automaton stored in filename  
     */
    public Model parseFile(String filename) throws ParseException {
        try{
            byte[] bytes = Files.readAllBytes(Paths.get(filename));
            String reader = new String (bytes);
            
            boolean insideDigraph = false;
            int braceCount = 0; // used in order to know when we are inside a subgraph

            reader = reader.replaceAll("/\\*([^*]|\\*+[^/])*\\*+/", "").trim(); //remove all comments of the form "/* ... */"
            String[]lines = reader.split(System.getProperty("line.separator"));
            for(String sline : lines){
                
                sline = sline.replaceAll("/{2}.*", "").trim(); //remove all comments of the form "//"
                String[] listLine = sline.split(";|((?=\\{)|(?<=\\{))|((?=\\})|(?<=\\}))"); //splits while keeping the braces, and remove the semicolons.
                for (String line : listLine) {

                    if (line.isEmpty()) continue;

                    if (line.contains("digraph")) {
                        insideDigraph = true;
                        continue;
                    }

                    if (line.contains("subgraph")) {
                        insideSubgraph = true;
                        braceCount = 0;
                        continue;
                    }


                    braceCount += line.chars().filter(ch -> ch == '{').count();
                    braceCount -= line.chars().filter(ch -> ch == '}').count();

                    if (braceCount == 0 && line.contains("}")) { //means we are at the end of a subgraph or of the file 
                        if (insideSubgraph) {
                            
                            insideSubgraph = false;
                            validateModel(currentModel);
                            createNewModel();
                            
                        } else {
                            insideDigraph = false;
                        }
                        continue;
                    }
                    

                    if (insideDigraph) {
                        parseLine(line);
                    }
                }
            }



            if (subModels.size() <= 1) {   //if we only have one model (ie we don't have synchronized models)
                if (subModels.isEmpty()) {
                    subModels.add(currentModel);
                }
                return subModels.get(0);
            }


            Model composedModel = composeModels();
            return composedModel;
        }
        catch(IOException e){
            return null;
        }
    }


    /**Parses a given line, whether it is a state line or transition line.
     * 
     * @param line the line to be parsed
     */
    private void parseLine(String line) throws ParseException {
        Matcher nodeMatcher = NODE_PATTERN.matcher(line);

        if (nodeMatcher.matches() && !line.contains("->")) { //if we have a state line
            String stateId = nodeMatcher.group(1);
            String labelString = nodeMatcher.group(2);
            createState(stateId, labelString);
            return;
        }

        Matcher initialMatcher = INITIAL_NODE_PATTERN.matcher(line);

        if (initialMatcher.matches()) { //if we have an initial state line
            String stateId = initialMatcher.group(1);
            if (!currentStateMap.containsKey(stateId)) {
                createState(stateId, "");
            }
            currentModel.setInitialState(currentStateMap.get(stateId));
            return;
        }

        if (line.contains("->")) { // if we have a transition line
            parseTransitions(line);
        }
    }

    /**Parses a transition line. the transition constructed will be added to the current Model.
     * 
     * @param line the transition line to be parsed 
     * @exception ParseException if a state of a transition is not contained in the current Model.
     */
    private void parseTransitions(String line) throws ParseException {

        String label = null;
        if (line.contains("label")) { //store the label of the transition if there is one
            int start = line.indexOf("\"");
            int end = line.lastIndexOf("\"");

            if (start != -1 || end != -1) {
                label = line.substring(start + 1, end);
                
            }
        }
        
        //remove superfluous symbols
        line = line.replaceAll("label", "").trim();
        line = line.replaceAll("=", "").trim();
        line = line.replaceAll("\\[|\\]", "").trim();
        line = line.replaceAll("\".*?\"", "").trim();
        line = line.replace(";", "").trim();

        String[] states = line.split("->");

        for (int i = 0; i < states.length - 1; i++) {
            String fromState = states[i].trim();
            String toState = states[i + 1].trim();


            if (!currentStateMap.containsKey(fromState)) {
                throw new ParseException("Undefined state in transition: " + fromState, 0);
            }
            if (!currentStateMap.containsKey(toState)) {
                throw new ParseException("Undefined state in transition: " + toState, 0);
            }

            currentModel.addTransition(
                    currentStateMap.get(fromState),
                    currentStateMap.get(toState),
                    label
            );
        }
    }


    /**Parses a state line. the State constructed will be added to the current Model.
     * @param line the state line to be parsed 
     */
    private void createState(String stateId, String labelString) {
        State state = new State(stateId);
        String[] labels = labelString.trim().split("\\s+");
        for (String label : labels) {
            if (!label.isEmpty()) {
                state.addLabel(label);
            }
        }
        currentStateMap.put(stateId, state);
        currentModel.addState(state);
    }

    /**Check if the Model well constructed.
     * 
     * @param model the Model to be checked
     * @exception ParseException if the model is not well constructed.
     */
    private void validateModel(Model model) throws ParseException {
        if (model.getInitialState() == null) {
            throw new ParseException("No initial state defined in the model", 0);
        }
        if (model.getAllStates().isEmpty()) {
            throw new ParseException("No states defined in the model", 0);
        }
    }

    /**Does the synchronized product of two models
     * 
     * @param mod1 the first Model
     * @param mo2 the second Model
     * @return the synchronized product of mod1 and mod2.
     */
    private Model compose2Models(Model mod1, Model mod2) {
        Model composedModel = new Model(); // where the sync automata will be stored
        Set<String> processedStateIds = new HashSet<>(); //state ids that are in the sync automata in construction
        Queue<List<State>> statesToProcess = new LinkedList<>(); //state pairs that need to be processed for the sync automata in construction

        List<State> initialStates = Arrays.asList(
                mod1.getInitialState(),
                mod2.getInitialState()
        );


        State compositeInitial = createCompositeState(initialStates);
        composedModel.addState(compositeInitial);
        composedModel.setInitialState(compositeInitial);
        statesToProcess.add(initialStates);
        processedStateIds.add(getCompositeStateId(initialStates));

        //Set of transition labels that are in both automatons :
        Set<String> sharedLabels = mod1.getTransitions().stream()
                                                       .map(Transition::getLabel)
                                                       .filter(l1 -> mod2.getTransitions().stream()
                                                                                         .map(Transition::getLabel)
                                                                                         .anyMatch(l2 -> (l1 != null && l2 != null && l1.equals(l2))))
                                                       .collect(Collectors.toSet());


        while (!statesToProcess.isEmpty()) {
            
            List<State> currentStates = statesToProcess.poll();
            State state1 = currentStates.get(0);
            State state2 = currentStates.get(1);
            State currentCompositeState = findStateById(composedModel, getCompositeStateId(currentStates));


            Set<Transition> trans1 = mod1.getTransitions().stream()
                    .filter(t -> t.getFrom().equals(state1))
                    .collect(Collectors.toSet());                       //transitions where the origin state is state1
            Set<Transition> trans2 = mod2.getTransitions().stream()
                    .filter(t -> t.getFrom().equals(state2))
                    .collect(Collectors.toSet());                       //transitions where the origin state is state2

            Set<String> sharedLabelsT = trans1.stream()
                    .map(Transition::getLabel)
                    .filter(l1 -> trans2.stream()
                            .map(Transition::getLabel)
                            .anyMatch(l2 -> l1 != null && l2 != null && l1.equals(l2) ))
                    .collect(Collectors.toSet());



            for (String label : sharedLabelsT) {                        //constructs the synchronized states
                Set<State> nextStates1 = getNextState(trans1, label);
                Set<State> nextStates2 = getNextState(trans2, label);
                for (State nextState1 : nextStates1) { 
                    for (State nextState2 : nextStates2){
                        List<State> newStates = Arrays.asList(nextState1, nextState2);
                        addNewCompositeState(composedModel, currentCompositeState, newStates,
                                label, statesToProcess, processedStateIds);
                    }
                }
            }


            //here, for each transition where the label is not contained in the label transition of the other model, we construct a non synchronized transition.
            for (Transition t1 : trans1) {
                
                if (!sharedLabels.contains(t1.getLabel())) {
                    List<State> newStates = Arrays.asList(t1.getTo(), state2);
                    addNewCompositeState(composedModel, currentCompositeState, newStates,
                            t1.getLabel(), statesToProcess, processedStateIds);
                }
            }
            for (Transition t2 : trans2) {

                if (!sharedLabels.contains(t2.getLabel())) {
                    List<State> newStates = Arrays.asList(state1, t2.getTo());
                    addNewCompositeState(composedModel, currentCompositeState, newStates,
                            t2.getLabel(), statesToProcess, processedStateIds);
                }
            }
        }
        return composedModel;
    }


    /**Does the synchronized product of all Models stored in the subModel List.
     * 
     * @return the synchronized product of all Models.
     */
    private Model composeModels(){
        Model res = subModels.get(0);
        subModels.remove(0);
        for (Model model : subModels ){
            res = compose2Models(res, model);
        }
        return res;
    }

    /**Gets the destination states of every transitions labeled with the parameter label
     * @param transitions the set of transition to filter
     * @param label the label of the transitions we need
     * @return the set of destination states wanted.
     */
    private Set<State> getNextState(Set<Transition> transitions, String label) {
        if(label == null){
            return transitions.stream()
                .filter(t -> t.getLabel() == null )
                .map(Transition::getTo)
                .collect(Collectors.toSet());
        }
        return transitions.stream()
                .filter(t -> t.getLabel() != null && t.getLabel().equals(label))
                .map(Transition::getTo)
                .collect(Collectors.toSet());
    }

    /**Constructs a transition for the synchronized automaton of two models, and the destination state if needed.
     * The destination states of the two automatons from which we do the synchronization are needed, in case the composite destination state is not in the synchronized model yet.
     * If so, we construct this state and add it to the synchronized model in construction
     * 
     * @param model the synchronized model in construction
     * @param fromState the origin state of the synchronized Model.
     * @param toStates the destination states of the two automatons from which we do the synchronization.
     * @param label the label of the transition to construct.
     * @param toProcess a queue list containing the states that have to be processed for the synchronized model. 
     * @param processed a set of states that are currently in the synchronized model in construction.
     *  
     */

    private void addNewCompositeState(Model model, State fromState, List<State> toStates,
                                      String label, Queue<List<State>> toProcess,
                                      Set<String> processed) {
        String newId = getCompositeStateId(toStates);
        if (!processed.contains(newId)) {
            State newState = createCompositeState(toStates);
            model.addState(newState);
            processed.add(newId);
            toProcess.add(toStates);
        }
        model.addTransition(fromState, findStateById(model, newId), label);
    }

    /**Constructs the state id of a new composed state that will be in a synchronized model.
     * @param states the states from which the new state id will be made
     * 
     * @return the id of the new state.
     */
    private String getCompositeStateId(List<State> states) {
        return states.stream()
                .map(State::getId)
                .collect(Collectors.joining("_"));
    }


    /**Constructs a state for the synchronized automaton of two models, from two states of each automaton.
     * @param states a list of two states from which the new state will be made
     * 
     * @return the new state constructed.
     */
    private State createCompositeState(List<State> states) {
        String compositeId = getCompositeStateId(states);
        State compositeState = new State(compositeId);

        for (State state : states) {
            for (String label : state.getLabels()) {
                compositeState.addLabel(label);
            }
        }

        return compositeState;
    }

    /**Finds a state from a model given an id
     * @param model the model from which we want the state
     * @param id the id of the searched state
     * 
     * @return the state searched, null if not found.
     */
    private State findStateById(Model model, String id) {
        return model.getAllStates().stream()
                .filter(s -> s.getId().equals(id))
                .findFirst()
                .orElse(null);
    }
}