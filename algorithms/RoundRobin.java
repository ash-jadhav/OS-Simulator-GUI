package algorithms;

import model.Process;
import java.util.*;

public class RoundRobin {
      public static void schedule(ArrayList<Process>list, int quantum)
      {
        int n= list.size();
        Queue<Integer> q=new LinkedList<>();
        int[]remaining=new int[n];

        for(int i=0; i<n; i++)
        {
            remaining[i]=list.get(i).bt;
            q.add(i);
        }
        int time=0;
        while(!q.isEmpty())
        {
            int i=q.poll();
            Process p= list.get(i);

            if(remaining[i]>quantum)
            {
                time+=quantum;
                remaining[i]-=quantum;
                q.add(i);

            }
            else{
                time+=remaining[i];
                p.tat=time-p.at;
                p.wt=p.tat -p.bt;
                remaining[i]=0;
            }
            
        }
      }
}
