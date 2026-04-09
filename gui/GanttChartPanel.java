package gui;

import java.awt.*;
import java.util.*;
import model.Process;

public class GanttChartPanel extends Panel {


    
    ArrayList<Process> list;

    public GanttChartPanel(ArrayList<Process> list2) {
        this.list = list2;
    }

    public void paint(Graphics g) {

        int x = 20;
        int y = 100;
        int time = 0;

        for (Process p : list) {

            int width = p.bt * 30;

            g.drawRect(x, y, width, 40);
            g.drawString("P" + p.pid, x + width / 2, y + 25);

            g.drawString("" + time, x, y + 60);

            time += p.bt;
            x += width;
        }

        g.drawString("" + time, x, y + 60);
    }
}