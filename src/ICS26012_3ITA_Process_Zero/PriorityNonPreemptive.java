package PriorityAlgo;
import java.util.*;

public class testPriority {
   static Scanner in = new Scanner(System.in);
   static int[] arrival, burst, priority, completion, firstRun;
   static int totalTime;
   static List<String> ganttWho = new ArrayList<>();
   static List<Integer> ganttEnd = new ArrayList<>();
   static String readLine(String msg) {
       System.out.print(msg);
       if (!in.hasNextLine()) System.exit(0);
       return in.nextLine().trim();
   }
   static int read(String msg, int min, int max) {
       String range = " Enter a whole number from " + min + " to " + max + ".";
       while (true) {
           String s = readLine(msg);
           if (s.isEmpty()) System.out.println("Error: Input cannot be empty." + range);
           else if (s.matches("-?\\d+\\.\\d*")) System.out.println("Error: Decimals are not allowed." + range);
           else if (s.matches("-\\d+")) System.out.println("Error: Negative numbers are not allowed." + range);
           else if (!s.matches("\\d+")) System.out.println("Error: Letters, symbols and spaces are not allowed." + range);
           else if (s.length() > 9 || Integer.parseInt(s) < min || Integer.parseInt(s) > max)
               System.out.println("Error: Number is out of range." + range);
           else return Integer.parseInt(s);
       }
   }
   static boolean again() {
       while (true) {
           String s = readLine("\nInput again (Y/N)? ");
           if (s.equalsIgnoreCase("Y")) return true;
           if (s.equalsIgnoreCase("N")) return false;
           System.out.println("Error: Please type Y or N only.");
       }
   }
   static void getInput() {
       int n = read("Input no. of processes: ", 1, 100);
       arrival = new int[n];
       burst = new int[n];
       priority = new int[n];
       System.out.println("Input individual arrival time:");
       for (int i = 0; i < n; i++) arrival[i] = read("AT" + (i + 1) + ": ", 0, 1000);
       System.out.println("Input individual burst time:");
       for (int i = 0; i < n; i++) burst[i] = read("BT" + (i + 1) + ": ", 1, 1000);
       System.out.println("Input individual priority (lower number = higher priority):");
       for (int i = 0; i < n; i++) priority[i] = read("PR" + (i + 1) + ": ", 1, 100);
   }
   static void addToGantt(String who, int endTime) {
       ganttWho.add(who);
       ganttEnd.add(endTime);
   }
   static void simulate() {
       int n = arrival.length;
       boolean[] done = new boolean[n];
       completion = new int[n];
       firstRun = new int[n];
       ganttWho.clear();
       ganttEnd.clear();
       int time = 0, finished = 0;
       while (finished < n) {
           // pick the arrived process with the best priority. Ties: earlier arrival, then lower PID.
           int p = -1;
           for (int i = 0; i < n; i++) {
               if (done[i] || arrival[i] > time) continue;
               if (p == -1 || priority[i] < priority[p]
                       || (priority[i] == priority[p] && arrival[i] < arrival[p])) p = i;
           }
           if (p == -1) {                               // nobody is ready: CPU is idle
               int next = Integer.MAX_VALUE;
               for (int i = 0; i < n; i++) if (!done[i] && arrival[i] < next) next = arrival[i];
               time = next;
               addToGantt("IDLE", time);
               continue;
           }
           firstRun[p] = time;                          
           time += burst[p];
           completion[p] = time;
           done[p] = true;
           finished++;
           addToGantt("P" + (p + 1), time);
       }
       totalTime = time;
   }
   static void printResults() {
       StringBuilder bar = new StringBuilder(), scale = new StringBuilder(String.format("%-7d", 0));
       for (int i = 0; i < ganttWho.size(); i++) {
           bar.append(String.format("| %-5s", ganttWho.get(i)));
           scale.append(String.format("%-7d", ganttEnd.get(i)));
       }
       System.out.println("\nGantt Chart:\n" + bar + "|\n" + scale);
       System.out.printf("%n%-12s%-14s%-12s%-10s%-17s%-18s%-14s%-14s%n", "Process ID", "Arrival Time", "Burst Time",
               "Priority", "Completion Time", "Turn Around Time", "Waiting Time", "Response Time");
       int n = arrival.length, busy = 0;
       double sumCT = 0, sumTAT = 0, sumWT = 0, sumRT = 0;
       for (int i = 0; i < n; i++) {
           int tat = completion[i] - arrival[i];
           int wt = tat - burst[i];
           int rt = firstRun[i] - arrival[i];
           System.out.printf("%-12s%-14d%-12d%-10d%-17d%-18d%-14d%-14d%n", "P" + (i + 1), arrival[i], burst[i], priority[i], completion[i], tat, wt, rt);
           sumCT += completion[i];
           sumTAT += tat;
           sumWT += wt;
           sumRT += rt;
           busy += burst[i];
       }
       System.out.printf("%nAvg. Completion Time: %.2f ms%n", sumCT / n);
       System.out.printf("Avg. Turn Around Time: %.2f ms%n", sumTAT / n);
       System.out.printf("Avg. Waiting Time: %.2f ms%n", sumWT / n);
       System.out.printf("Avg. Response Time: %.2f ms%n", sumRT / n);
       System.out.printf("CPU Utilization: %.2f%%%n", busy * 100.0 / totalTime);
       System.out.printf("Throughput: %.4f processes/ms%n", n / (double) totalTime);
   }
   public static void main(String[] args) {
       do {
           getInput();
           simulate();
           printResults();
       } while (again());
   }
}
