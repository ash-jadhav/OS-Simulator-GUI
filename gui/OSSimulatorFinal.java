package gui;

import java.awt.*;
import java.awt.event.*;
import java.util.*;

class GanttChartPanel extends Panel {
    ArrayList<Process> processes;

    GanttChartPanel(ArrayList<Process> processes) {
        this.processes = processes;
        setPreferredSize(new Dimension(300, 100));
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        if (processes == null || processes.isEmpty())
            return;

        int x = 10, y = 30;
        int boxWidth = 40;

        for (Process p : processes) {
            g.drawRect(x, y, boxWidth, 30);
            g.drawString("P" + p.pid, x + 10, y + 20);
            x += boxWidth;
        }

        x = 10;
        for (Process p : processes) {
            g.drawString(String.valueOf(p.at), x, y + 50);
            x += boxWidth;
        }
    }
}

class Process {
    int pid, at, bt, wt, tat, priority;

    Process(int pid, int at, int bt) {
        this.pid = pid;
        this.at = at;
        this.bt = bt;
    }
}

public class OSSimulatorFinal extends Frame implements ActionListener {

    TextField nField, quantumField;
    Button createBtn;
    Panel inputPanel;
    TextField[][] fields;
    TextArea output;

    MenuBar menu;
    Menu algoMenu, exitMenu;
    MenuItem fcfsItem, rrItem, priorityItem, exitItem;
    Panel ganttContainer;
    int n;

    public OSSimulatorFinal() {
        setTitle("OS Simulator");

        setLayout(new BorderLayout());

        // TOP PANEL
        Panel top = new Panel();
        top.add(new Label("Processes:"));

        nField = new TextField(5);
        top.add(nField);

        top.add(new Label("Quantum:"));
        quantumField = new TextField(5);
        top.add(quantumField);

        createBtn = new Button("Create");
        createBtn.addActionListener(this);
        top.add(createBtn);

        add(top, BorderLayout.NORTH);

        // INPUT PANEL
        inputPanel = new Panel();
        add(inputPanel, BorderLayout.CENTER);

        // OUTPUT
        output = new TextArea();
        add(output, BorderLayout.SOUTH);

        // MENU
        algoMenu = new Menu("Algorithms");
        fcfsItem = new MenuItem("FCFS");
        rrItem = new MenuItem("Round Robin");
        priorityItem = new MenuItem("Priority");

        fcfsItem.addActionListener(this);
        rrItem.addActionListener(this);
        priorityItem.addActionListener(this);

        algoMenu.add(fcfsItem);
        algoMenu.add(rrItem);
        algoMenu.add(priorityItem);

        exitMenu = new Menu("Exit");
        exitItem = new MenuItem("Exit");
        exitItem.addActionListener(this);
        exitMenu.add(exitItem);

        menu = new MenuBar();
        menu.add(algoMenu);
        menu.add(exitMenu);

        setMenuBar(menu);

        setSize(600, 500);
        setVisible(true);

        ganttContainer = new Panel();
        add(ganttContainer, BorderLayout.EAST);

        setBackground(Color.LIGHT_GRAY);
        output.setBackground(Color.BLACK);
        output.setForeground(Color.GREEN);
    }

    public void actionPerformed(ActionEvent e) {

        // CREATE INPUT
        if (e.getSource() == createBtn) {
            n = Integer.parseInt(nField.getText());

            inputPanel.removeAll();
            inputPanel.setLayout(new GridLayout(n + 1, 4));

            inputPanel.add(new Label("PID"));
            inputPanel.add(new Label("AT"));
            inputPanel.add(new Label("BT"));
            inputPanel.add(new Label("Priority"));

            fields = new TextField[n][3];

            for (int i = 0; i < n; i++) {
                inputPanel.add(new Label("P" + (i + 1)));

                for (int j = 0; j < 3; j++) {
                    fields[i][j] = new TextField(5);
                    inputPanel.add(fields[i][j]);
                }
            }

            inputPanel.validate();
        }

        // COLLECT DATA
        ArrayList<Process> list = new ArrayList<>();

        if (fields != null) {
            for (int i = 0; i < n; i++) {
                int at = Integer.parseInt(fields[i][0].getText());
                int bt = Integer.parseInt(fields[i][1].getText());

                Process p = new Process(i + 1, at, bt);

                if (!fields[i][2].getText().isEmpty())
                    p.priority = Integer.parseInt(fields[i][2].getText());

                list.add(p);
            }
        }

        // FCFS
        if (e.getSource() == fcfsItem) {
            list.sort(Comparator.comparingInt(p -> p.at));

            int time = 0;

            for (Process p : list) {
                if (time < p.at)
                    time = p.at;

                p.wt = time - p.at;
                time += p.bt;
                p.tat = p.wt + p.bt;
            }

            showOutput("FCFS", list);
        }

        // ROUND ROBIN
        if (e.getSource() == rrItem) {
            int q = Integer.parseInt(quantumField.getText());

            Queue<Integer> queue = new LinkedList<>();
            int[] rem = new int[n];

            for (int i = 0; i < n; i++) {
                rem[i] = list.get(i).bt;
                queue.add(i);
            }

            int time = 0;

            while (!queue.isEmpty()) {
                int i = queue.poll();
                Process p = list.get(i);

                if (rem[i] > q) {
                    time += q;
                    rem[i] -= q;
                    queue.add(i);
                } else {
                    time += rem[i];
                    p.tat = time - p.at;
                    p.wt = p.tat - p.bt;
                    rem[i] = 0;
                }
            }

            showOutput("Round Robin", list);
        }

        // PRIORITY
        if (e.getSource() == priorityItem) {
            list.sort(Comparator.comparingInt(p -> p.priority));

            int time = 0;

            for (Process p : list) {
                if (time < p.at)
                    time = p.at;

                p.wt = time - p.at;
                time += p.bt;
                p.tat = p.wt + p.bt;
            }

            showOutput("Priority", list);
        }

        // EXIT
        if (e.getSource() == exitItem) {
            System.exit(0);
        }
    }

    void showOutput(String title, ArrayList<Process> list) {

        String res = title + " Output\nPID AT BT WT TAT\n";

        double totalWT = 0, totalTAT = 0;

        for (Process p : list) {
            res += p.pid + "   " + p.at + "   " + p.bt + "   " +
                    p.wt + "   " + p.tat + "\n";

            totalWT += p.wt;
            totalTAT += p.tat;
        }

        double avgWT = totalWT / list.size();
        double avgTAT = totalTAT / list.size();

        res += "\nAverage Waiting Time: " + avgWT;
        res += "\nAverage Turnaround Time: " + avgTAT;

        output.setText(res);

        // Gantt Chart
        ganttContainer.removeAll();
        ganttContainer.add(new GanttChartPanel(list));
        ganttContainer.validate();
    }

    public static void main(String[] args) {
        new OSSimulatorFinal();
    }
}