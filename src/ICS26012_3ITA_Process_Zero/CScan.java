import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// C-SCAN disk scheduling
// Owner: De Vera, Jun C.

public class CScan extends JFrame implements ActionListener {

    // variables
	
    final int NORMAL = 0;   
    final int END = 1;      
    final int JUMP = 2;    


    JTextField sizeField = new JTextField("200", 5);
    JTextField headField = new JTextField("50", 5);
    JTextField requestsField = new JTextField(30);
    JComboBox<String> directionBox = new JComboBox<>(new String[]{"Right", "Left"});
    JButton computeButton = new JButton("Compute");
    JButton sampleButton = new JButton("Load Sample Data");
    JButton clearButton = new JButton("Clear");
    JTextArea output = new JTextArea();
    GraphPanel graph = new GraphPanel();


    int diskSize;        
    int head;           
    int[] path;            
    int[] pathType;       
    int pathCount = 0;     
    int totalMovement = 0;

 
    public CScan() {
        super("Disk Scheduling: C-SCAN");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel top = new JPanel();
        top.add(new JLabel("Disk size:"));
        top.add(sizeField);
        top.add(new JLabel("Head:"));
        top.add(headField);
        top.add(new JLabel("Direction:"));
        top.add(directionBox);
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
        directionBox.setSelectedIndex(0);
        requestsField.setText("85, 30, 150, 10, 175, 55, 120");
    }

    // clear
    
    void clearAll() {
        sizeField.setText("200");
        headField.setText("50");
        directionBox.setSelectedIndex(0);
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

    // compute
    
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

            sortRequests(requests);
            boolean goingRight = (directionBox.getSelectedIndex() == 0);
            runCScan(requests, goingRight);
            showResults(requests.length);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid input", JOptionPane.ERROR_MESSAGE);
        }
    }


    void sortRequests(int[] r) {
        for (int i = 0; i < r.length - 1; i++) {
            for (int j = 0; j < r.length - 1 - i; j++) {
                if (r[j] > r[j + 1]) {
                    int temp = r[j];
                    r[j] = r[j + 1];
                    r[j + 1] = temp;
                }
            }
        }
    }

    void addToPath(int position, int type) {
        path[pathCount] = position;
        pathType[pathCount] = type;
        pathCount++;
    }

    void runCScan(int[] sorted, boolean goingRight) {
        int n = sorted.length;

        path = new int[n + 3];
        pathType = new int[n + 3];
        pathCount = 0;

        addToPath(head, NORMAL);  

        if (goingRight) {
            for (int i = 0; i < n; i++) {
                if (sorted[i] >= head) {
                    addToPath(sorted[i], NORMAL);
                }
            }
            if (path[pathCount - 1] != diskSize - 1) {
                addToPath(diskSize - 1, END);
            }
            if (sorted[0] < head) {
                addToPath(0, JUMP);
                for (int i = 0; i < n; i++) {
                    if (sorted[i] < head) {
                        addToPath(sorted[i], NORMAL);
                    }
                }
            }
        } else {
            for (int i = n - 1; i >= 0; i--) {
                if (sorted[i] <= head) {
                    addToPath(sorted[i], NORMAL);
                }
            }
            if (path[pathCount - 1] != 0) {
                addToPath(0, END);
            }
            if (sorted[n - 1] > head) {
                addToPath(diskSize - 1, JUMP);
                for (int i = n - 1; i >= 0; i--) {
                    if (sorted[i] > head) {
                        addToPath(sorted[i], NORMAL);
                    }
                }
            }
        }
    }


    void showResults(int numberOfRequests) {
        String text = "Movement = |To - From| for each step\n\n";
        String order = head + " (start)";
        totalMovement = 0;

        for (int i = 1; i < pathCount; i++) {
            int movement = Math.abs(path[i] - path[i - 1]);
            totalMovement = totalMovement + movement;

            text = text + "Step " + i + ": |" + path[i] + " - " + path[i - 1] + "| = " + movement
                    + "  (total = " + totalMovement + ")";

            if (pathType[i] == END) {
                text = text + "  <- move to disk end";
            } else if (pathType[i] == JUMP) {
                text = text + "  <- circular jump";
            } else {
                order = order + " -> " + path[i];  
            }
            text = text + "\n";
        }

        double average = (double) totalMovement / numberOfRequests;

        text = text + "\nOrder of service:\n " + order + "\n";
        text = text + "\nTotal head movement = " + totalMovement + " cylinders (includes the jump)\n";
        text = text + "\nAverage seek distance:\n = " + totalMovement + " / " + numberOfRequests
                + " = " + String.format("%.2f", average) + " cylinders";

        output.setText(text);

        graph.setPreferredSize(new Dimension(650, 100 + pathCount * 40));
        graph.revalidate();
        graph.repaint();
    }


    // draws the graph
    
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
                    if (pathType[i] == JUMP) {
                        g.setColor(Color.ORANGE);  
                    } else {
                        g.setColor(Color.BLUE);
                    }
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
        CScan window = new CScan();
        window.setDefaultCloseOperation(EXIT_ON_CLOSE);   
        window.setVisible(true);
    }
}
