package algorithms;

import model.Process;
import java.util.*;

public class Priority {

    public static void schedule(ArrayList<Process> list) {

        // Sort by priority (lower value = higher priority)
        list.sort(Comparator.comparingInt(p -> p.priority));

        int time = 0;

        for (Process p : list) {

            if (time < p.at)
                time = p.at;

            p.wt = time - p.at;
            time += p.bt;
            p.tat = p.wt + p.bt;
        }
    }
}