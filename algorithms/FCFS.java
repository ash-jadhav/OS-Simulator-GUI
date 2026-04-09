package algorithms;

import model.Process;
import java.util.*;

public class FCFS {
    public static void schedule(ArrayList<Process>list)
    {
        //sort by Arraival time
        list.sort(Comparator.comparingInt(p->p.at));
        int time =0;
        for(Process p: list)
        {
            if(time<p.at)
                  time=p.at;
            p.wt=time-p.at;
            time+=p.bt;
            p.tat=p.wt+p.bt;
        }

    }
    
}
