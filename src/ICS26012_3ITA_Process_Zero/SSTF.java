package ICS26012_3ITA_Process_Zero;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// Shortest Seek Time First (SSTF) Disk Scheduling
// Owner: Matienzo, John Earl P.

public class SSTF extends JFrame implements ActionListener {

    // gui components
	
    JTextField sizeField = new JTextField("200", 5);
    JTextField headField = new JTextField("50", 5);
    JTextField requestsField = new JTextField(30);
    JButton computeButton = new JButton("Compute");
    JButton sampleButton = new JButton("Load Sample Data");
    JButton clearButton = new JButton("Clear");
    JTextArea output = new JTextArea();
    GraphPanel graph = new GraphPanel();

    // variables
    
    int diskSize;
    int head;
    int[] path;
    int pathCount = 0;
    int totalMovement = 0;


    public SSTF() {
        super("Disk Scheduling: SSTF");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel top = new JPanel();
        top.add(new JLabel("Disk size:"));
        top.add(sizeField);
        top.add(new JLabel("Head:"));
        top.add(headField);
        top.add(new JLabel("Requests:"));
        top.add(requestsField);
        top.add(computeButton);
        top.add(sampleButton);
        top.add(clearButton);

        computeButton.addActionListener(this);
        sampleButton.addActionListener(this);
        clearButton.addActionListener(this);

        output.setEditable(false);
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JPanel center = new JPanel(new GridLayout(1, 2));
        center.add(new JScrollPane(output));
        center.add(new JScrollPane(graph));

        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        setSize(1100, 650);
        setLocationRelativeTo(null);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == computeButton) {
            compute();
        } else if (e.getSource() == sampleButton) {
            loadSample();
        } else if (e.getSource() == clearButton) {
            clearAll();
        }
    }

    // load sample data
    
    void loadSample() {
        sizeField.setText("200");
        headField.setText("50");
        requestsField.setText("50, 80, 170, 43, 140, 24, 16, 100");
    }

    // clear
    
    void clearAll() {
        sizeField.setText("200");
        headField.setText("50");
        requestsField.setText("");
        output.setText("");
        pathCount = 0;
        graph.repaint();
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

    void compute() {
        try {
            diskSize = readNumber(sizeField.getText(), "Disk size", 2, 10000);
            head = readNumber(headField.getText(), "Head", 0, diskSize - 1);

            String text = requestsField.getText().trim();
            if (text.equals("")) {
                throw new Exception("Enter at least one request.");
            }
            String[] parts = text.split("[,\\s]+");
            int[] requests = new int[parts.length];
            for (int i = 0; i < parts.length; i++) {
                requests[i] = readNumber(parts[i], "Request " + (i + 1), 0, diskSize - 1);
            }

            runSSTF(requests);
            showResults(requests.length);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid input", JOptionPane.ERROR_MESSAGE);
        }
    }

    void addToPath(int position) {
        path[pathCount] = position;
        pathCount++;
    }


    void runSSTF(int[] req) {
        int n = req.length;
        boolean[] served = new boolean[n];

        path = new int[n + 1];
        pathCount = 0;
        addToPath(head);

        int pos = head;
        for (int step = 0; step < n; step++) {
            int pick = -1;
            for (int i = 0; i < n; i++) {
                if (served[i]) {
                    continue;
                }
                if (pick == -1) {
                    pick = i;
                } else {
                    int distance = Math.abs(req[i] - pos);
                    int bestDistance = Math.abs(req[pick] - pos);
                    if (distance < bestDistance) {
                        pick = i;
                    } else if (distance == bestDistance && req[i] < req[pick]) {
                        pick = i;   // tie: lower cylinder
                    }
                }
            }
            served[pick] = true;
            pos = req[pick];
            addToPath(pos);
        }
    }

    void showResults(int numberOfRequests) {
        String text = "Movement = |To - From| for each step\n\n";
        String order = head + " (start)";
        String sum = "";
        totalMovement = 0;

        for (int i = 1; i < pathCount; i++) {
            int movement = Math.abs(path[i] - path[i - 1]);
            totalMovement = totalMovement + movement;

            text = text + "Step " + i + ": |" + path[i] + " - " + path[i - 1] + "| = " + movement
                    + "  (total = " + totalMovement + ")\n";
            order = order + " -> " + path[i];
            if (i == 1) {
                sum = sum + movement;
            } else {
                sum = sum + " + " + movement;
            }
        }

        double average = (double) totalMovement / numberOfRequests;

        text = text + "\nOrder of service:\n " + order + "\n";
        text = text + "\nTotal head movement:\n = " + sum + "\n = " + totalMovement + " ms\n";
        text = text + "\nAverage seek distance:\n = " + totalMovement + " / " + numberOfRequests
                + " = " + String.format("%.2f", average) + " ms";

        output.setText(text);

        graph.setPreferredSize(new Dimension(650, 100 + pathCount * 40));
        graph.revalidate();
        graph.repaint();
    }

    // draw graph
    
    class GraphPanel extends JPanel {
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (pathCount == 0) {
                return;
            }
            int w = getWidth() - 80;

            g.setColor(Color.BLACK);
            g.drawLine(40, 28, 40 + w, 28);
            g.drawString("0", 36, 18);
            g.drawString("" + (diskSize - 1), 30 + w, 18);

            for (int i = 0; i < pathCount; i++) {
                int x = 40 + path[i] * w / (diskSize - 1);
                int y = 60 + i * 40;

                if (i > 0) {
                    int oldX = 40 + path[i - 1] * w / (diskSize - 1);
                    g.setColor(Color.BLUE);
                    g.drawLine(oldX, y - 40, x, y);
                }

                g.setColor(Color.RED);
                g.fillOval(x - 4, y - 4, 8, 8);
                g.setColor(Color.BLACK);
                g.drawString("" + path[i], x + 8, y - 5);
            }
        }
    }


    public static void main(String[] args) {
        SSTF window = new SSTF();
        window.setDefaultCloseOperation(EXIT_ON_CLOSE); 
        window.setVisible(true);
    }
}
