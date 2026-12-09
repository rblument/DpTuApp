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
package edu.regis.dptu.view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import edu.regis.dptu.model.LCSProblem;
import edu.regis.dptu.model.MatrixChainProblem;
import edu.regis.dptu.model.Problem;
import edu.regis.dptu.model.ProblemKind;
import edu.regis.dptu.model.ProblemListener;
import edu.regis.dptu.model.TransitiveClosureProblem;

/**
 * Creates Subproblem Table to view as student works through algorithm. Retains original appearance
 * and adds update functionality via ProblemListener. Fixes update logic by always calling
 * setValueAt and using fireTableDataChanged.
 *
 * @author Corey Brantley (Modified by Assistant for Update Logic)
 */
public class SubproblemTableView extends GPanel implements ProblemListener {
    private static final Logger log = LoggerFactory.getLogger(SubproblemTableView.class);

    private static final Color PIVOT_COLOR = new Color(204, 229, 255);
    private static final Color ACTIVE_CELL_COLOR = Color.YELLOW;
    private static final Color SET_CELL_COLOR = Color.GREEN;

    // Model representing the dynamic programming problem
    private Problem model;
    JTable table; // Table component to display subproblems
    JScrollPane sp; // Scroll pane containing the table
    Object[][] tableData; // 2D array holding table cell values
    String[] columnHeaders; // Array holding the table's column headers

    /** Constructor */
    public SubproblemTableView() {

        // Initialize Swing components and layout
        initializeComponents();
        layoutComponents();

        // Add mouse listener to detect cell clicks
        table.addMouseListener(
                new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        getCellClicked(e.getPoint(), table);
                    }
                });
    }

    /**
     * Sets the problem model and registers this view as a listener.
     *
     * @param model The Problem instance to observe
     */
    public void setModel(Problem model) {
        this.model = model;
        if (this.model != null) {
            this.model.addProblemListener(this);
            // When the Problem changes, we should updateStrings() to match
            ProblemKind pKind = model.getType();
            ArrayList<String> rowHeaders = new ArrayList<>();
            ArrayList<String> colHeaders = new ArrayList<>();
            switch (pKind) {
                case MATRIX_CHAIN:
                    // Lindy Tatum: Label rows and columns with numbers sized to the
                    // DP table
                    int[][] tableVariable =
                            (int[][])
                                    ((MatrixChainProblem) model)
                                            .getVariableObject(model.getTableVariable());
                    int rows = tableVariable.length;
                    int cols = tableVariable[0].length;
                    log.debug("Updating Matrix Chain Table with (rows={}, cols={})", rows, cols);
                    for (int i = 0; i < rows - 1; i++) rowHeaders.add(String.valueOf(i));
                    for (int i = 0; i < cols - 1; i++) colHeaders.add(String.valueOf(i));
                    updateStrings(rowHeaders, colHeaders);
                    break;
                case KNAPSACK_0_1:
                    // TODO
                    //                    // knapsackproblem class not implemented yet
                    //                    log.warn("SubproblemTableView: KNAPSACK_0_1 is not yet" +
                    // "supported.");
                    //                    setVisible(false);
                    break;
                case TRANSITIVE_CLOSURE:
                    String[] labels = ((TransitiveClosureProblem) model).getLabels();
                    log.debug("Updating Transitive Closure Table with n={}", labels.length);
                    for (String label : labels) {
                        rowHeaders.add(label);
                        colHeaders.add(label);
                    }
                    updateStrings(rowHeaders, colHeaders);
                    break;
                default: // i.e. LCS_PROBLEM
                    String rowStr = ((LCSProblem) model).getX();
                    String colStr = ((LCSProblem) model).getY();
                    for (int i = 0; i < rowStr.length(); i++) {
                        rowHeaders.add(Character.toUpperCase(rowStr.charAt(i)) + " (" + i + ")");
                    }
                    for (int i = 0; i < colStr.length(); i++) {
                        colHeaders.add(
                                "<html><center>"
                                        + Character.toUpperCase(colStr.charAt(i))
                                        + "<br>("
                                        + i
                                        + ")</center></html>");
                    }
                    updateStrings(rowHeaders, colHeaders);
            }
            TableColumnModel columnModel = table.getColumnModel();
            columnModel.getColumn(0).setPreferredWidth(150);
            updateView();

            setVisible(true);
        } else {
            setVisible(false);
        }
    }

    /**
     * Determines which cell was clicked based on a Point coordinate.
     *
     * @param point The mouse click location
     * @param table The JTable being clicked
     * @return A two-element array: [rowIndex, columnIndexAdjusted]
     */
    public int[] getCellClicked(Point point, JTable table) {
        int[] cellLocation = new int[2];
        cellLocation[0] = table.rowAtPoint(point);
        cellLocation[1] = table.columnAtPoint(point) - 1; // Adjust for header column
        if (cellLocation[0] <= -1 || cellLocation[1] < -1) {
            // Click was outside valid cells
            return new int[] {-1, -1};
        }
        return cellLocation;
    }

    /**
     * Updates a single cell's value in the JTable.
     *
     * @param i Row index (unadjusted)
     * @param j Column index (unadjusted)
     * @param newValue New integer value to display
     */
    public void updateCellValue(int i, int j, int newValue) {
        table.setValueAt(newValue, i, j + 1); // +1 to skip header column
    }

    /**
     * Retrieves a cell's current value from the JTable.
     *
     * @param i Row index (unadjusted)
     * @param j Column index (unadjusted)
     * @return The Object stored at the specified cell
     */
    public Object getCellValue(int i, int j) {
        return table.getValueAt(i, j + 1);
    }

    /** Initializes the JTable, its model, renderers, and JScrollPane. */
    private void initializeComponents() {
        // Custom JTable to render the first column as header style
        table =
                new JTable() {
                    @Override
                    public Component prepareRenderer(TableCellRenderer renderer, int row, int col) {
                        Component component = super.prepareRenderer(renderer, row, col);
                        if (col < 1) {
                            // Use header renderer for first column
                            return this.getTableHeader()
                                    .getDefaultRenderer()
                                    .getTableCellRendererComponent(
                                            this,
                                            this.getValueAt(row, col),
                                            false,
                                            false,
                                            row,
                                            col);
                        }
                        if (model instanceof TransitiveClosureProblem tc) {
                            component.setBackground(transitiveClosureCellColor(tc, row, col - 1));
                            return component;
                        }
                        // For highlighting during backtracking phase
                        int[][] bTable = (int[][]) model.getVariableObject("b");
                        switch (bTable[row][col - 1]) {
                            case 0:
                                component.setBackground(Color.GRAY); // miss
                                break;
                            case 1:
                                component.setBackground(Color.YELLOW); // hit
                                break;
                            case 2:
                                component.setBackground(Color.GREEN); // added
                                break;
                            default:
                                // i.e. if bTable[row][col] == -1
                                component.setBackground(Color.WHITE); // unvisited
                                break;
                        }

                        return component;
                    }
                };

        table.setAutoCreateRowSorter(false);
        //        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        // Set custom header renderer to center-align header text
        final JTableHeader header = table.getTableHeader();
        header.setDefaultRenderer(new HeaderRenderer(table));

        table.setModel(newReadOnlyTableModel());

        // Configure column widths and cell renderers
        /* TODO: this code doesn't seem to do anything? But I think it might
        be useful if someone wants to play with setAutoResizeMode. The table
        becomes unreadable with a long y-string.
        */
        TableColumnModel columnModel = table.getColumnModel();
        if (columnModel.getColumnCount() > 1) {
            CustomRenderer cellRenderer = new CustomRenderer(Color.BLACK);
            for (int i = 1; i < table.getColumnCount(); i++) {
                TableColumn col = columnModel.getColumn(i);
                col.setCellRenderer(cellRenderer);
                if (i == 1) {
                    col.setPreferredWidth(30);
                } else {
                    col.setPreferredWidth(40);
                }
            }
        }
        if (columnModel.getColumnCount() > 0) {
            // Set width for the first "header" column
            columnModel.getColumn(0).setPreferredWidth(150);
        }

        // Set header height
        table.getTableHeader().setPreferredSize(new Dimension(25, 45));

        // Wrap table in scroll pane for overflow
        sp = new JScrollPane(table);
        //        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        //        sp.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
    }

    /** Adds components to this panel using GridBagLayout constraints. */
    private void layoutComponents() {
        addc(
                sp,
                0,
                0,
                1,
                1,
                0.0,
                0.0,
                GridBagConstraints.NORTHWEST,
                GridBagConstraints.NONE,
                5,
                5,
                5,
                5);
    }

    /**
     * Constructs the table's column header labels based on input strings.
     *
     * @param strings ArrayList of Strings that become column labels
     */
    private void buildColumnHeaders(ArrayList<String> strings) {
        ProblemKind pKind = model.getType();
        List<String> headers = new ArrayList<String>();

        headers.add("table"); // Top-left corner label
        if (pKind == ProblemKind.LCS_PROBLEM) headers.add("-1"); // Base case column
        headers.addAll(strings);

        columnHeaders = headers.toArray(new String[headers.size()]);
    }

    /**
     * Builds the initial table data array with row labels and empty/default cells.
     *
     * @param strings ArrayList of Strings that become row labels
     */
    private void buildTableData(ArrayList<String> strings) {
        ProblemKind pKind = model.getType();
        List<Object[]> rows = new ArrayList<>();
        List<String> rowHeaders = new ArrayList<String>();

        if (pKind == ProblemKind.LCS_PROBLEM) rowHeaders.add("-1"); // Base case row label
        rowHeaders.addAll(strings);

        if (columnHeaders == null) {
            tableData = new Object[0][0];
            return;
        }
        // Create each row's data array
        for (int i = 0; i < rowHeaders.size(); i++) {
            Object[] toadd = new Object[columnHeaders.length];
            toadd[0] = rowHeaders.get(i);
            rows.add(toadd);
        }
        tableData = rows.toArray(new Object[0][]);
    }

    /** Called when the Problem model is updated. Ensures update on EDT. */
    @Override
    public void problemUpdated(Problem problem) {
        SwingUtilities.invokeLater(this::updateView);
    }

    /**
     * Refreshes the JTable contents based on the model's current DP table. Ensures all cells are
     * updated and fires a table data change event.
     */
    private void updateView() {
        if (model instanceof TransitiveClosureProblem tc) {
            updateTransitiveClosureView(tc);
            return;
        }
        // Validate model and required variables
        if (model == null
                || model.getTableVariable() == null
                || model.getVariableObject("n") == null
                || model.getVariableObject("m") == null) {
            return;
        }
        ProblemKind pKind = model.getType();
        Object tableObj = model.getVariableObject(model.getTableVariable());
        Object nObj = model.getVariableObject("n"); // Number of rows
        Object mObj = model.getVariableObject("m"); // Number of columns
        // Type check for DP table and indices
        if (!(tableObj instanceof int[][])
                || !(nObj instanceof Integer)
                || !(mObj instanceof Integer)) {
            log.error("SubproblemTableView: Model variable types are incorrect.", (Throwable) null);
            return;
        }
        int[][] lTable = (int[][]) tableObj;
        int n = (int) nObj;
        int m = (int) mObj;
        DefaultTableModel dtm = (DefaultTableModel) table.getModel();
        // Since Matrix Chain doesn't use the extra "-1" rows and columns
        if (pKind == ProblemKind.MATRIX_CHAIN) {
            n--;
            m--;
        }
        // Ensure table has sufficient size
        if (dtm.getRowCount() < n + 1 || dtm.getColumnCount() < m + 2) {
            log.error("SubproblemTableView: Table dimensions too small.", (Throwable) null);
            return;
        }
        // Iterate through DP table and update each cell
        for (int i = 0; i <= n; i++) {
            for (int j = 0; j <= m; j++) {
                int tableRow = i;
                int tableCol = j + 1; // Offset to skip header column
                if (tableRow < dtm.getRowCount() && tableCol < dtm.getColumnCount()) {
                    int value = lTable[i][j];

                    Object displayValue;
                    if (value == -1) {
                        displayValue = "";
                    } else if (value == Integer.MAX_VALUE) {
                        displayValue = "\u221E"; // infinity symbol
                    } else {
                        displayValue = String.valueOf(value);
                    }
                    dtm.setValueAt(displayValue, tableRow, tableCol);
                } else {
                    log.error(
                            "ERROR: SubproblemTableView: Attempted to update out-of-bounds cell ("
                                    + tableRow
                                    + ", "
                                    + tableCol
                                    + ") during loop.");
                }
            }
        }
        // Notify JTable that data has changed
        dtm.fireTableDataChanged();
    }

    private void updateTransitiveClosureView(TransitiveClosureProblem tc) {
        int[][] reach = tc.getReachMatrix();
        int n = tc.getN();
        DefaultTableModel dtm = (DefaultTableModel) table.getModel();
        if (dtm.getRowCount() < n || dtm.getColumnCount() < n + 1) {
            log.error("SubproblemTableView: Transitive Closure table dimensions too small.");
            return;
        }
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++) dtm.setValueAt(String.valueOf(reach[i][j]), i, j + 1);
        dtm.fireTableDataChanged();
    }

    private static Color transitiveClosureCellColor(TransitiveClosureProblem tc, int row, int col) {
        TransitiveClosureProblem.EXECUTION_STATE state = tc.getExecutionState();
        if (state == TransitiveClosureProblem.EXECUTION_STATE.PRE
                || state == TransitiveClosureProblem.EXECUTION_STATE.POST) return Color.WHITE;

        int n = tc.getN();
        int k = tc.getVariableValue("k");
        int i = tc.getVariableValue("i");
        int j = tc.getVariableValue("j");

        if (state == TransitiveClosureProblem.EXECUTION_STATE.J_LOOP
                && row == i
                && col == j
                && i < n
                && j < n) {
            return (tc.getNextLineNumber() == 4) ? SET_CELL_COLOR : ACTIVE_CELL_COLOR;
        }
        if (k < n && (row == k || col == k)) return PIVOT_COLOR;
        return Color.WHITE;
    }

    /** Custom cell renderer to draw grid lines and center-align text. */
    class CustomRenderer extends DefaultTableCellRenderer {
        Color gridColor;

        public CustomRenderer(Color color) {
            gridColor = color;
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean isSelected,
                boolean hasFocus,
                int row,
                int column) {
            Component cell =
                    super.getTableCellRendererComponent(
                            table, value, isSelected, hasFocus, row, column);
            // Set border thickness: top & left by default, bottom on last row, right on last column
            int top = 1, left = 1, right = 0, bottom = 0;
            if (row == table.getRowCount() - 1) bottom = 1;
            if (column == table.getColumnCount() - 1) right = 1;
            if (cell instanceof JLabel) {
                ((JLabel) cell)
                        .setBorder(
                                BorderFactory.createMatteBorder(
                                        top, left, bottom, right, gridColor));
                ((JLabel) cell).setHorizontalAlignment(JLabel.CENTER);
            }
            return cell;
        }
    }

    /** Header renderer to center-align column header text. */
    private static class HeaderRenderer extends DefaultTableCellRenderer {
        DefaultTableCellRenderer renderer;

        public HeaderRenderer(JTable table) {
            renderer = (DefaultTableCellRenderer) table.getTableHeader().getDefaultRenderer();
            renderer.setHorizontalAlignment(JLabel.CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean isSelected,
                boolean hasFocus,
                int row,
                int col) {
            return renderer.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, col);
        }
    }

    /** Creates a table model whose cells cannot be edited by the user. */
    private DefaultTableModel newReadOnlyTableModel() {
        return new DefaultTableModel(tableData, columnHeaders) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    /**
     * Rebuilds table headers and data when input headers change. Dynamically reapplies renderers
     * and refreshes the view.
     *
     * @param rowHeaders ArrayList of row headers
     * @param colHeaders ArrayList of column headers
     */
    public void updateStrings(ArrayList<String> rowHeaders, ArrayList<String> colHeaders) {
        buildColumnHeaders(colHeaders);
        buildTableData(rowHeaders);

        // Replace model with new data (cells stay read-only)
        table.setModel(newReadOnlyTableModel());

        // Reapply cell renderers
        TableColumnModel model = table.getColumnModel();
        for (int i = 1; i < table.getColumnCount(); i++) {
            TableColumn col = model.getColumn(i);
            col.setCellRenderer(new CustomRenderer(Color.BLACK));
        }

        // Reset header renderer
        final JTableHeader header = table.getTableHeader();
        header.setDefaultRenderer(new HeaderRenderer(table));

        revalidate();
        repaint();
    }
}
