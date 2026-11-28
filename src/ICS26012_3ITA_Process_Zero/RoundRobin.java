import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;

// Round Robin (preemptive) CPU Scheduling
// Owner: Ramos, Jeiron Carl M.

public class RoundRobin extends JFrame implements ActionListener {

    // variables
	
    int n;
    int[] pid, arrival, burst;
    int quantum;


    int[] completion, firstRun;
    int totalTime;
    ArrayList<String> ganttName = new ArrayList<>();    // Gantt chart blocks: name, start, end
    ArrayList<Integer> ganttStart = new ArrayList<>();
    ArrayList<Integer> ganttEnd = new ArrayList<>();

    // gui components
    
    DefaultTableModel model = new DefaultTableModel(new String[]{"PID", "Arrival Time", "Burst Time"}, 0);
    JTable table = new JTable(model);
    JTextField countField = new JTextField("5", 4);
    JTextField quantumField = new JTextField(4);
    JButton setRowsButton = new JButton("Set Rows");
    JButton runButton = new JButton("Run");
    JButton sampleButton = new JButton("Load Sample Data");
    JButton clearButton = new JButton("Clear");
    JTextArea output = new JTextArea();
    GanttPanel gantt = new GanttPanel();


    public RoundRobin() {
        super("CPU Scheduling: Round Robin");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("No. of processes:"));
        top.add(countField);
        top.add(setRowsButton);
        top.add(new JLabel("Time quantum:"));
        top.add(quantumField);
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

    // load sample
    
    void loadSample() {
        int[][] sample = {{1, 0, 5}, {2, 1, 3}, {3, 2, 1}, {4, 3, 2}, {5, 4, 3}}; 
        setRows(sample.length);
        for (int r = 0; r < sample.length; r++) {
            for (int c = 0; c < 3; c++) {
                model.setValueAt(sample[r][c], r, c);
            }
        }
        quantumField.setText("2");
        clearResults();
    }

    // clear button
    
    void clearAll() {
        stopEditing();
        model.setRowCount(0);
        setRows(5);
        quantumField.setText("");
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

        try {
            for (int r = 0; r < n; r++) {
                String row = "Row " + (r + 1);
                pid[r] = readNumber(cell(r, 0), row + " PID", 0, 9999);
                for (int k = 0; k < r; k++) {
                    if (pid[k] == pid[r]) {
                        throw new Exception(row + " PID is already used.");
                    }
                }
                // a blank arrival time counts as 0
                if (cell(r, 1).trim().equals("")) {
                    arrival[r] = 0;
                } else {
                    arrival[r] = readNumber(cell(r, 1), row + " Arrival Time", 0, 1000);
                }
                burst[r] = readNumber(cell(r, 2), row + " Burst Time", 1, 1000);
            }
            quantum = readNumber(quantumField.getText(), "Time quantum", 1, 1000);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        runRoundRobin();
        showResults();
    }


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

    int addArrivals(int[] order, Queue<Integer> queue, int next, int time) {
        while (next < n && arrival[order[next]] <= time) {
            queue.add(order[next]);
            next++;
        }
        return next;
    }

    void runRoundRobin() {
        completion = new int[n];
        firstRun = new int[n];
        for (int i = 0; i < n; i++) {
            firstRun[i] = -1;
        }
        ganttName.clear();
        ganttStart.clear();
        ganttEnd.clear();

        int[] order = new int[n];
        for (int i = 0; i < n; i++) {
            order[i] = i;
        }
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - 1 - i; j++) {
                int a = order[j];
                int b = order[j + 1];
                if (arrival[a] > arrival[b] || (arrival[a] == arrival[b] && pid[a] > pid[b])) {
                    order[j] = b;
                    order[j + 1] = a;
                }
            }
        }

        int[] remaining = new int[n];
        for (int i = 0; i < n; i++) {
            remaining[i] = burst[i];
        }

        Queue<Integer> queue = new LinkedList<>();
        int next = 0;      
        int time = 0;
        int finished = 0;

        while (finished < n) {
            next = addArrivals(order, queue, next, time);

            if (queue.isEmpty()) {
                int nextArrival = arrival[order[next]];
                addBlock("IDLE", time, nextArrival);
                time = nextArrival;
                continue;
            }

            int i = queue.poll();
            if (firstRun[i] == -1) {
                firstRun[i] = time;
            }


            int run = Math.min(quantum, remaining[i]);
            addBlock("P" + pid[i], time, time + run);
            time = time + run;
            remaining[i] = remaining[i] - run;


            next = addArrivals(order, queue, next, time);
            if (remaining[i] > 0) {
                queue.add(i);
            } else {
                completion[i] = time;
                finished++;
            }
        }
        totalTime = time;
    }


    // results
    
    void showResults() {
        String text = String.format("%-8s%-10s%-8s%-12s%-12s%-9s%-9s%n",
                "PID", "Arrival", "Burst", "Completion", "Turnaround", "Waiting", "Response");

        double sumCT = 0, sumTAT = 0, sumWT = 0, sumRT = 0;
        int busy = 0;
        for (int i = 0; i < n; i++) {
            int turnaround = completion[i] - arrival[i];
            int waiting = turnaround - burst[i];
            int response = firstRun[i] - arrival[i];
            text += String.format("%-8s%-10d%-8d%-12d%-12d%-9d%-9d%n",
                    "P" + pid[i], arrival[i], burst[i], completion[i], turnaround, waiting, response);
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

    // gantt
    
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
        RoundRobin window = new RoundRobin();
        window.setDefaultCloseOperation(EXIT_ON_CLOSE);
        window.setVisible(true);
    }
}
