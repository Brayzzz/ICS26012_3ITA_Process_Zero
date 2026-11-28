import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

// Priority (Non-Preemptive) CPU Scheduling
// Owner: Lee, Brice J.

public class PriorityNonPreemptive extends JFrame implements ActionListener {

    // input values
	
    int n;
    int[] pid, arrival, burst, priority;


    int[] completion, firstRun;
    int totalTime;
    ArrayList<String> ganttName = new ArrayList<>();
    ArrayList<Integer> ganttStart = new ArrayList<>();
    ArrayList<Integer> ganttEnd = new ArrayList<>();

    // GUI components
    
    DefaultTableModel model = new DefaultTableModel(new String[]{"PID", "Arrival Time", "Burst Time", "Priority"}, 0);
    JTable table = new JTable(model);
    JTextField countField = new JTextField("5", 4);
    JButton setRowsButton = new JButton("Set Rows");
    JButton runButton = new JButton("Run");
    JButton sampleButton = new JButton("Load Sample Data");
    JButton clearButton = new JButton("Clear");
    JTextArea output = new JTextArea();
    GanttPanel gantt = new GanttPanel();


    public PriorityNonPreemptive() {
        super("CPU Scheduling: Priority (Non-Preemptive)");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("No. of processes:"));
        top.add(countField);
        top.add(setRowsButton);
        top.add(runButton);
        top.add(sampleButton);
        top.add(clearButton);

        setRowsButton.addActionListener(this);
        runButton.addActionListener(this);
        sampleButton.addActionListener(this);
        clearButton.addActionListener(this);

        setRows(5);
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setPreferredSize(new Dimension(400, 150));
        JPanel north = new JPanel(new BorderLayout());
        north.add(top, BorderLayout.NORTH);
        north.add(tableScroll, BorderLayout.CENTER);

        JScrollPane ganttScroll = new JScrollPane(gantt);
        ganttScroll.setPreferredSize(new Dimension(400, 110));
        output.setEditable(false);
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(ganttScroll, BorderLayout.NORTH);
        bottom.add(new JScrollPane(output), BorderLayout.CENTER);

        add(north, BorderLayout.NORTH);
        add(bottom, BorderLayout.CENTER);
        setSize(1100, 700);
        setLocationRelativeTo(null);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == setRowsButton) {
            setRowsClicked();
        } else if (e.getSource() == runButton) {
            run();
        } else if (e.getSource() == sampleButton) {
            loadSample();
        } else if (e.getSource() == clearButton) {
            clearAll();
        }
    }

    void setRows(int rows) {
        model.setRowCount(rows);
        for (int r = 0; r < rows; r++) {
            if (model.getValueAt(r, 0) == null) {
                model.setValueAt(r + 1, r, 0);
            }
        }
        countField.setText("" + rows);
    }

    void stopEditing() {
        if (table.isEditing()) {
            table.getCellEditor().stopCellEditing();
        }
    }

    String cell(int row, int col) {
        Object value = model.getValueAt(row, col);
        if (value == null) {
            return "";
        }
        return value.toString();
    }

    // set rows
    
    void setRowsClicked() {
        stopEditing();
        try {
            setRows(readNumber(countField.getText(), "Number of processes", 1, 100));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid input", JOptionPane.ERROR_MESSAGE);
        }
    }

    // sample data
    
    void loadSample() {
        int[][] sample = {{1, 0, 8, 3}, {2, 1, 4, 1}, {3, 3, 6, 2}, {4, 5, 3, 1}, {5, 7, 5, 4}};  
        setRows(sample.length);
        for (int r = 0; r < sample.length; r++) {
            for (int c = 0; c < 4; c++) {
                model.setValueAt(sample[r][c], r, c);
            }
        }
        clearResults();
    }

    // clear
    
    void clearAll() {
        stopEditing();
        model.setRowCount(0);
        setRows(5);
        clearResults();
    }

    void clearResults() {
        output.setText("");
        ganttName.clear();
        ganttStart.clear();
        ganttEnd.clear();
        gantt.repaint();
    }

    
    int readNumber(String text, String name, int min, int max) throws Exception {
        text = text.trim();
        if (text.equals("")) {
            throw new Exception(name + " is required.");
        }
        int value;
        try {
            value = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new Exception(name + " must be a whole number.");
        }
        if (value < min || value > max) {
            throw new Exception(name + " must be from " + min + " to " + max + ".");
        }
        return value;
    }

    void run() {
        stopEditing();
        n = model.getRowCount();
        pid = new int[n];
        arrival = new int[n];
        burst = new int[n];
        priority = new int[n];

        try {
            for (int r = 0; r < n; r++) {
                String row = "Row " + (r + 1);
                pid[r] = readNumber(cell(r, 0), row + " PID", 0, 9999);
                for (int k = 0; k < r; k++) {
                    if (pid[k] == pid[r]) {
                        throw new Exception(row + " PID is already used.");
                    }
                }

                if (cell(r, 1).trim().equals("")) {
                    arrival[r] = 0;
                } else {
                    arrival[r] = readNumber(cell(r, 1), row + " Arrival Time", 0, 1000);
                }
                burst[r] = readNumber(cell(r, 2), row + " Burst Time", 1, 1000);
                priority[r] = readNumber(cell(r, 3), row + " Priority", 0, 100);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        runPriority();
        showResults();
    }

    // creation of gantt
    
    void addBlock(String name, int start, int end) {
        int last = ganttName.size() - 1;
        if (last >= 0 && ganttName.get(last).equals(name) && ganttEnd.get(last).intValue() == start) {
            ganttEnd.set(last, end);
        } else {
            ganttName.add(name);
            ganttStart.add(start);
            ganttEnd.add(end);
        }
    }

  
    void runPriority() {
        completion = new int[n];
        firstRun = new int[n];
        ganttName.clear();
        ganttStart.clear();
        ganttEnd.clear();

        boolean[] done = new boolean[n];
        int time = 0;
        int finished = 0;

        while (finished < n) {
            int best = -1;
            for (int i = 0; i < n; i++) {
                if (done[i] || arrival[i] > time) {
                    continue;
                }
                if (best == -1) {
                    best = i;
                } else if (priority[i] < priority[best]) {
                    best = i;
                } else if (priority[i] == priority[best]) {
                    // tiebreaker
                    if (arrival[i] < arrival[best]) {
                        best = i;
                    } else if (arrival[i] == arrival[best] && pid[i] < pid[best]) {
                        best = i;
                    }
                }
            }

            if (best == -1) {
                int next = Integer.MAX_VALUE;
                for (int i = 0; i < n; i++) {
                    if (!done[i] && arrival[i] < next) {
                        next = arrival[i];
                    }
                }
                addBlock("IDLE", time, next);
                time = next;
            } else {
                firstRun[best] = time;
                addBlock("P" + pid[best], time, time + burst[best]);
                time = time + burst[best];
                completion[best] = time;
                done[best] = true;
                finished++;
            }
        }
        totalTime = time;
    }


    // results table
    
    void showResults() {
        String text = String.format("%-8s%-10s%-8s%-10s%-12s%-12s%-9s%-9s%n",
                "PID", "Arrival", "Burst", "Priority", "Completion", "Turnaround", "Waiting", "Response");

        double sumCT = 0, sumTAT = 0, sumWT = 0, sumRT = 0;
        int busy = 0;
        for (int i = 0; i < n; i++) {
            int turnaround = completion[i] - arrival[i];
            int waiting = turnaround - burst[i];
            int response = firstRun[i] - arrival[i];
            text += String.format("%-8s%-10d%-8d%-10d%-12d%-12d%-9d%-9d%n",
                    "P" + pid[i], arrival[i], burst[i], priority[i], completion[i], turnaround, waiting, response);
            sumCT += completion[i];
            sumTAT += turnaround;
            sumWT += waiting;
            sumRT += response;
            busy += burst[i];
        }

        text += String.format("%nAvg. Completion Time: %.2f ms%n", sumCT / n);
        text += String.format("Avg. Turn Around Time: %.2f ms%n", sumTAT / n);
        text += String.format("Avg. Waiting Time: %.2f ms%n", sumWT / n);
        text += String.format("Avg. Response Time: %.2f ms%n", sumRT / n);
        text += String.format("CPU Utilization: %.2f%%%n", busy * 100.0 / totalTime);
        text += String.format("Throughput: %.4f processes/ms%n", n / (double) totalTime);

        output.setText(text);
        output.setCaretPosition(0);

        gantt.setPreferredSize(new Dimension(60 + totalTime * 20, 80));
        gantt.revalidate();
        gantt.repaint();
    }

    // gantt chart
    
    class GanttPanel extends JPanel {
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            for (int i = 0; i < ganttName.size(); i++) {
                int start = ganttStart.get(i);
                int end = ganttEnd.get(i);
                int x = 20 + start * 20;
                int width = (end - start) * 20;

                if (ganttName.get(i).equals("IDLE")) {
                    g.setColor(Color.LIGHT_GRAY);
                    g.fillRect(x, 15, width, 35);
                }
                g.setColor(Color.BLACK);
                g.drawRect(x, 15, width, 35);
                g.drawString(ganttName.get(i), x + 5, 37);
                g.drawString("" + start, x, 65);
            }
            if (ganttName.size() > 0) {
                g.drawString("" + totalTime, 20 + totalTime * 20, 65);
            }
        }
    }


    public static void main(String[] args) {
        PriorityNonPreemptive window = new PriorityNonPreemptive();
        window.setDefaultCloseOperation(EXIT_ON_CLOSE); 
        window.setVisible(true);
    }
}
