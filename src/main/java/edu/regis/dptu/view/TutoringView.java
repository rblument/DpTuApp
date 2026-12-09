package edu.regis.dptu.view;

import java.awt.GridBagConstraints;

import javax.swing.JLabel;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import edu.regis.dptu.model.Mode;
import edu.regis.dptu.model.Problem;
import edu.regis.dptu.model.ProblemKind;
import edu.regis.dptu.util.ResourceMgr;

/**
 * The single tutoring view for See One and Do One. The mode controls which features are enabled.
 * Replaces SeeOneView and DoOneView. Teach One keeps its own view (TeachOneView).
 */
public class TutoringView extends GPanel implements ModeView {
    private static final Logger log = LoggerFactory.getLogger(TutoringView.class);

    /** SEE_ONE or DO_ONE. */
    private Mode mode;

    private VariablesView variablesView;
    private JLabel subproblemView;
    private CodeView codeView;
    private BacktrackingCodeView backtrackingCodeView;

    private ProblemInputView problemInputView;
    private SubSequenceView subSeqView;

    private SubproblemTableView tableView;
    private StepViewPanel stepViewPanel;

    private Runnable onCompletedTaskSend;

    public TutoringView(Mode mode) {
        TutoringView.log.info("Initializing TutoringView for mode {}", mode);
        initializeComponents();
        layoutComponents();
        applyMode(mode);
    }

    /**
     * Sets this view's mode. This is the one place to enable or disable controls per mode.
     *
     * <p>LCS: the two input strings show in every mode but can't be edited. Do One (LCS): Run Steps
     * off and Variables hidden.
     *
     * @param mode SEE_ONE or DO_ONE
     */
    public void applyMode(Mode mode) {
        this.mode = mode;
        TutoringView.log.debug("TutoringView mode set to {}", mode);
        applyInputRules();
        applyDoOneRules();
    }

    /**
     * LCS: shows the two sequences in every mode, but the student can't edit them.
     *
     * <p>Runs after setModel because ProblemInputView builds a new LCSInputView each time.
     */
    private void applyInputRules() {
        LCSInputView lcsInputView = problemInputView.getLcsInputView();
        if (lcsInputView != null) {
            lcsInputView.setInputEnabled(false);
        }
    }

    /**
     * Do One, LCS only: turns off Run Steps and hides the Variables panel so the student works out
     * each step themselves.
     */
    private void applyDoOneRules() {
        Problem problem = stepViewPanel.getModel();
        boolean lock =
                mode == Mode.DO_ONE
                        && problem != null
                        && problem.getType() == ProblemKind.LCS_PROBLEM;
        stepViewPanel.setRunStepsAllowed(!lock);
        variablesView.setVisible(!lock);
    }

    /**
     * Returns this view's mode.
     *
     * @return SEE_ONE or DO_ONE
     */
    public Mode getMode() {
        return mode;
    }

    public void setModel(Problem currentProblem) {
        problemInputView.setModel(currentProblem);
        applyInputRules();
        subSeqView.setModel(currentProblem);
        stepViewPanel.setModel(currentProblem);
        codeView.setModel(currentProblem);
        backtrackingCodeView.setModel(currentProblem);
        variablesView.setModel(currentProblem);
        tableView.setModel(currentProblem);
        applyDoOneRules();

        updateView(currentProblem);
    }

    public void updateView(Problem currentProblem) {
        TutoringView.log.info("TutoringView updating view");

        revalidate();
        repaint();
    }

    /**
     * Injects the action that should occur when the current problem/task is completed.
     *
     * <p>NOTE: Temporary design. Eventually completion reporting should be handled by a
     * controller/service layer rather than a view.
     *
     * @param r callback executed once when the problem finishes
     */
    public void setOnCompletedTaskSend(Runnable r) {
        this.onCompletedTaskSend = r;
        codeView.setOnTaskCompleted(r);
    }

    private void initializeComponents() {
        TutoringView.log.info("TutoringView initializing components");
        variablesView = new VariablesView();
        subproblemView = new JLabel(ResourceMgr.instance().string("seeOne.subproblemView.title"));

        problemInputView =
                new ProblemInputView(
                        problem -> {
                            tableView.setModel(problem);
                            subSeqView.setModel(problem);
                            stepViewPanel.setModel(problem);
                            codeView.setModel(problem);
                            backtrackingCodeView.setModel(problem);
                            variablesView.setModel(problem);
                        });

        subSeqView = new SubSequenceView(); // Original init
        tableView = new SubproblemTableView();
        codeView = new CodeView(); // Original init
        backtrackingCodeView = new BacktrackingCodeView();
        stepViewPanel = new StepViewPanel();
    }

    public void layoutComponents() {
        addc(
                problemInputView,
                0,
                0,
                2,
                1,
                0.0,
                0.0,
                GridBagConstraints.NORTHWEST,
                GridBagConstraints.HORIZONTAL,
                5,
                5,
                5,
                5);
        addc(
                codeView,
                0,
                1,
                1,
                1,
                0.0,
                0.0,
                GridBagConstraints.NORTHWEST,
                GridBagConstraints.HORIZONTAL,
                5,
                5,
                5,
                5);
        addc(
                backtrackingCodeView,
                0,
                1,
                1,
                1,
                0.0,
                0.0,
                GridBagConstraints.NORTHWEST,
                GridBagConstraints.HORIZONTAL,
                5,
                5,
                5,
                5);
        // ToDo: Is tableView and subproblemView trying to do the same thing?
        addc(
                tableView,
                1,
                1,
                1,
                1,
                0.0,
                0.0,
                GridBagConstraints.SOUTH,
                GridBagConstraints.HORIZONTAL,
                5,
                5,
                5,
                5); // Original
        addc(
                subproblemView,
                2,
                1,
                1,
                1,
                0.0,
                0.0,
                GridBagConstraints.NORTHWEST,
                GridBagConstraints.VERTICAL,
                5,
                5,
                5,
                5); // Original
        addc(
                subSeqView,
                3,
                1,
                1,
                1,
                0.5,
                0.0,
                GridBagConstraints.NORTHWEST,
                GridBagConstraints.BOTH,
                5,
                5,
                5,
                5); // Original
        // addc(xView, 3, 1, 1, 1, 0.0, 0.0, GridBagConstraints.NORTHWEST,
        // GridBagConstraints.VERTICAL, 5, 5, 5, 5);       // Original
        addc(
                variablesView,
                0,
                2,
                1,
                1,
                0.0,
                0.0,
                GridBagConstraints.NORTHWEST,
                GridBagConstraints.HORIZONTAL,
                5,
                5,
                5,
                5);

        addc(
                stepViewPanel,
                1,
                2,
                2,
                1,
                1.0,
                0.0,
                GridBagConstraints.NORTHWEST,
                GridBagConstraints.HORIZONTAL,
                5,
                5,
                5,
                5); // Original
    }

    public void showBacktrackingPanel(boolean backtrackingOn) {
        if (backtrackingOn) {
            codeView.setVisible(false);
            backtrackingCodeView.setVisible(true);
        } else {
            backtrackingCodeView.setVisible(false);
            codeView.setVisible(true);
        }
    }
}
