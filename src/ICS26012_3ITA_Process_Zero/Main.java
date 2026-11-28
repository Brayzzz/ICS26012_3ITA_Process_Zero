import javax.swing.*;
import java.awt.*;

// Main Menu

public class Main extends JFrame {
   
    String groupName = "Process Zero";
    String[] members = {"Lee, Brice J.", "De Vera, Jun C.", "Matienzo, John Earl P.", "Ramos, Jeiron Carl M."};

    // buttons for each algo
    
    public Main() {
        super("CPU and Disk Scheduling Simulator");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel menu = new JPanel(new GridLayout(0, 1, 10, 10));
        menu.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        menu.add(new JLabel("CPU and Disk Scheduling Simulator", SwingConstants.CENTER));

        menu.add(new JLabel("CPU Scheduling", SwingConstants.CENTER));
        JButton priorityButton = new JButton("Priority (Non-Preemptive)");
        priorityButton.addActionListener(e -> new PriorityNonPreemptive().setVisible(true));
        menu.add(priorityButton);
        JButton rrButton = new JButton("Round Robin");
        rrButton.addActionListener(e -> new RoundRobin().setVisible(true));
        menu.add(rrButton);

        menu.add(new JLabel("Disk Scheduling", SwingConstants.CENTER));
        JButton sstfButton = new JButton("SSTF (Shortest Seek Time First)");
        sstfButton.addActionListener(e -> new SSTF().setVisible(true));
        menu.add(sstfButton);
        JButton cscanButton = new JButton("C-SCAN");
        cscanButton.addActionListener(e -> new CScan().setVisible(true));
        menu.add(cscanButton);

        menu.add(new JLabel("")); 

        JButton aboutButton = new JButton("About");
        aboutButton.addActionListener(e -> showAbout());
        menu.add(aboutButton);

        JButton exitButton = new JButton("Exit");
        exitButton.addActionListener(e -> System.exit(0));
        menu.add(exitButton);

        add(menu);
        setSize(420, 570);
        setLocationRelativeTo(null);
    }

    // about button
    
    void showAbout() {
        String message = "Group Name: " + groupName + "\n\nMembers:\n";
        for (int i = 0; i < members.length; i++) {
            message = message + members[i] + "\n";
        }
        JOptionPane.showMessageDialog(this, message, "About", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        Main menu = new Main();
        menu.setVisible(true);
    }
}
