/*
 * DPTu: Dynamic Programming Tutor
 * 
 *  (C) Johanna & Richard Blumenthal, All rights reserved
 * 
 *  Unauthorized use, duplication or distribution without the authors'
 *  permission is strictly prohibited.
 * 
 *  Unless required by applicable law or agreed to in writing, this
 *  software is distributed on an "AS IS" basis without warranties
 *  or conditions of any kind, either expressed or implied.
 */
package edu.regis.dptu.test;
import java.util.function.BooleanSupplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import edu.regis.dptu.model.ProblemKind;
import edu.regis.dptu.model.TransitiveClosureProblem;
import edu.regis.dptu.model.TransitiveClosureProblem.EXECUTION_STATE;
import edu.regis.dptu.view.TransitiveClosureInputView;

/**
 * New Transitive Closure unit testing. Based off of other problem testing 
 * classes
 * @author curtis
 */
public class TransitiveClosureProblemTest {

    private static final int[][] SEEDED = {
        {0, 1, 1, 0},
        {0, 0, 0, 1},
        {0, 0, 0, 1},
        {0, 0, 0, 0}
    };

    private static final int[][] SEEDED_CLOSURE = {
        {0, 1, 1, 1},
        {0, 0, 0, 1},
        {0, 0, 0, 1},
        {0, 0, 0, 0}
    };

    private static final int MAX_STEPS = 10_000;

    private TransitiveClosureProblem problem;

    @BeforeEach
    public void setUp() {
        problem = new TransitiveClosureProblem(SEEDED);
    }

    private void stepUntil(BooleanSupplier condition) {
        for (int s = 0; s < MAX_STEPS; s++) {
            if (condition.getAsBoolean()) return;
            problem.step();
        }
        fail("Condition not reached within " + MAX_STEPS + " steps");
    }

    private void runToCompletion() {
        stepUntil(problem::hasFinished);
    }

    private static void assertMatrixEquals(int[][] expected, int[][] actual) {
        assertEquals(expected.length, actual.length);
        for (int i = 0; i < expected.length; i++)
            assertArrayEquals(expected[i], actual[i], "row " + i);
    }


    @Test
    public void testProblemKind() {
        assertEquals(ProblemKind.TRANSITIVE_CLOSURE, problem.getType());
    }

    @Test
    public void testInitialState() {
        assertEquals(4, problem.getN());
        assertEquals(EXECUTION_STATE.PRE, problem.getExecutionState());
        assertEquals(0, problem.getNextLineNumber());
        assertFalse(problem.hasFinished());
        assertFalse(problem.canStepBack());
        assertFalse(problem.backtrackReady());
        assertMatrixEquals(SEEDED, problem.getReachMatrix());
    }

    @Test
    public void testDefaultLabels() {
        assertArrayEquals(new String[] {"0", "1", "2", "3"}, problem.getLabels());
    }

    @Test
    public void testCustomLabels() {
        String[] labels = {"A", "B", "C", "D"};
        TransitiveClosureProblem p = new TransitiveClosureProblem(SEEDED, labels);
        labels[0] = "Z";
        assertArrayEquals(new String[] {"A", "B", "C", "D"}, p.getLabels());
    }

    @Test
    public void testAdjacencyDefensivelyCopied() {
        int[][] input = {{0, 1}, {0, 0}};
        TransitiveClosureProblem p = new TransitiveClosureProblem(input);
        input[1][0] = 1;
        p.getAdjacencyMatrix()[0][1] = 0;
        assertMatrixEquals(new int[][] {{0, 1}, {0, 0}}, p.getAdjacencyMatrix());
    }

    @Test
    public void testCodeStatementsLoaded() {
        assertEquals(6, problem.getCodeStatements().size());
        assertTrue(problem.getBacktrackingCodeStatements().isEmpty());
    }

    @Test
    public void testConstructorRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> new TransitiveClosureProblem(null));
    }

    @Test
    public void testConstructorRejectsEmpty() {
        assertThrows(
                IllegalArgumentException.class, () -> new TransitiveClosureProblem(new int[0][0]));
    }

    @Test
    public void testConstructorRejectsNonSquare() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new TransitiveClosureProblem(new int[][] {{0, 1}, {0}}));
    }

    @Test
    public void testConstructorRejectsNonBinaryCell() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new TransitiveClosureProblem(new int[][] {{0, 2}, {0, 0}}));
    }

    @Test
    public void testConstructorRejectsLabelCountMismatch() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new TransitiveClosureProblem(SEEDED, new String[] {"A", "B"}));
    }


    @Test
    public void testFirstStepsEnterEachLoop() {
        problem.step(); // line 0
        assertEquals(EXECUTION_STATE.K_LOOP, problem.getExecutionState());
        assertEquals(0, problem.getVariableValue("k"));
        assertEquals(1, problem.getNextLineNumber());
        assertTrue(problem.canStepBack());

        problem.step(); // line 1
        assertEquals(EXECUTION_STATE.I_LOOP, problem.getExecutionState());
        assertEquals(0, problem.getVariableValue("i"));
        assertEquals(2, problem.getNextLineNumber());

        problem.step(); // line 2
        assertEquals(EXECUTION_STATE.J_LOOP, problem.getExecutionState());
        assertEquals(0, problem.getVariableValue("j"));
        assertEquals(3, problem.getNextLineNumber());
    }

    @Test
    public void testLine3WithoutPathAdvancesJ() {
        problem.step();
        problem.step();
        problem.step();

        problem.step(); // line 3: reach[0][0] == 0, so no path through k=0
        assertEquals(1, problem.getVariableValue("j"));
        assertEquals(3, problem.getNextLineNumber());
        assertMatrixEquals(SEEDED, problem.getReachMatrix());
    }

    @Test
    public void testEndOfJLoopAdvancesI() {
        stepUntil(() -> problem.getVariableValue("i") == 1);
        assertEquals(0, problem.getVariableValue("k"));
        assertEquals(4, problem.getVariableValue("j"));
        assertEquals(2, problem.getNextLineNumber());
    }

    @Test
    public void testEndOfILoopAdvancesK() {
        stepUntil(() -> problem.getVariableValue("k") == 1);
        assertEquals(4, problem.getVariableValue("i"));
        assertEquals(1, problem.getNextLineNumber());
        assertFalse(problem.hasFinished());
    }

    @Test
    public void testFirstHitSetsReachCell() {
        stepUntil(() -> problem.getNextLineNumber() == 4);

        assertEquals(1, problem.getVariableValue("k"));
        assertEquals(0, problem.getVariableValue("i"));
        assertEquals(3, problem.getVariableValue("j"));
        assertEquals(0, problem.getReachMatrix()[0][3]);

        problem.step(); // line 4
        assertEquals(1, problem.getReachMatrix()[0][3]);
        assertEquals(4, problem.getVariableValue("j"));
        assertEquals(3, problem.getNextLineNumber());
    }

    @Test
    public void testFullRunReachesPost() {
        runToCompletion();
        assertTrue(problem.hasFinished());
        assertEquals(EXECUTION_STATE.POST, problem.getExecutionState());
        assertEquals(5, problem.getNextLineNumber());
        assertEquals(problem.getN(), problem.getVariableValue("k"));
    }

    @Test
    public void testFullRunStepCount() {
        int steps = 0;
        while (!problem.hasFinished()) {
            problem.step();
            steps++;
        }
        assertEquals(108, steps);
    }


    @Test
    public void testSeededGraphClosure() {
        runToCompletion();
        assertMatrixEquals(SEEDED_CLOSURE, problem.getReachMatrix());
    }

    @Test
    public void testAdjacencyUnchangedAfterRun() {
        runToCompletion();
        assertMatrixEquals(SEEDED, problem.getAdjacencyMatrix());
    }

    @Test
    public void testCycleClosureIsComplete() {
        problem = new TransitiveClosureProblem(new int[][] {{0, 1, 0}, {0, 0, 1}, {1, 0, 0}});
        runToCompletion();
        assertMatrixEquals(
                new int[][] {{1, 1, 1}, {1, 1, 1}, {1, 1, 1}}, problem.getReachMatrix());
    }

    @Test
    public void testDisconnectedGraphUnchanged() {
        int[][] adjacency = {{0, 1, 0}, {0, 0, 0}, {0, 0, 0}};
        problem = new TransitiveClosureProblem(adjacency);
        runToCompletion();
        assertMatrixEquals(adjacency, problem.getReachMatrix());
    }

    @Test
    public void testSingleVertex() {
        problem = new TransitiveClosureProblem(new int[][] {{0}});
        runToCompletion();
        assertMatrixEquals(new int[][] {{0}}, problem.getReachMatrix());
    }

    @Test
    public void testResetRestoresInitialState() {
        runToCompletion();
        problem.reset();

        assertEquals(EXECUTION_STATE.PRE, problem.getExecutionState());
        assertEquals(0, problem.getNextLineNumber());
        assertFalse(problem.hasFinished());
        assertFalse(problem.canStepBack());
        assertEquals(0, problem.getVariableValue("k"));
        assertEquals(0, problem.getVariableValue("i"));
        assertEquals(0, problem.getVariableValue("j"));
        assertMatrixEquals(SEEDED, problem.getReachMatrix());
    }

    @Test
    public void testRunAfterResetGivesSameClosure() {
        runToCompletion();
        problem.reset();
        runToCompletion();
        assertMatrixEquals(SEEDED_CLOSURE, problem.getReachMatrix());
    }

    @Test
    public void testUndoFirstStepReturnsToPre() {
        problem.step();
        problem.undo();

        assertEquals(EXECUTION_STATE.PRE, problem.getExecutionState());
        assertEquals(0, problem.getNextLineNumber());
        assertFalse(problem.canStepBack());
    }

    @Test
    public void testStepNotifiesListeners() {
        int[] count = {0};
        problem.addProblemListener(p -> count[0]++);
        problem.step();
        assertEquals(1, count[0]);
    }

    @Test
    public void testInputViewRoundTripsProblem() {
        TransitiveClosureProblem[] submitted = new TransitiveClosureProblem[1];
        TransitiveClosureInputView view =
                new TransitiveClosureInputView(
                        p -> submitted[0] = (TransitiveClosureProblem) p);

        view.setDefaults(new TransitiveClosureProblem(SEEDED, new String[] {"A", "B", "C", "D"}));
        view.submitInputs();

        assertNotNull(submitted[0]);
        assertMatrixEquals(SEEDED, submitted[0].getAdjacencyMatrix());
        assertArrayEquals(new String[] {"A", "B", "C", "D"}, submitted[0].getLabels());
    }
}

