package model;

public class Process {


      public int pid;
      public int at;
      public int bt;
      public int wt;
      public int tat;
      public int priority;
      
      public Process(int pid, int at, int bt)
       {
              this.pid=pid;
              this.at=at;
              this.bt=bt;
       }
    
};
