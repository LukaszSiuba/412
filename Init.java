public class Init extends UserlandProcess{
    @Override
    //After the init process creates the other processes, we have to remove it from the scheduler by by clearing params, marking call as exit, and starting the kernel. *Check assignment 1, said to have INIT process*
    public void main() {
        //Set the Test processes for paging to realtime so they run first for assignment
        for (int i = 0; i < 20; i++) {
            OS.CreateProcess(new Piggy(), OS.PriorityType.realtime);
        }
        //Added // to the javadoc comment just so the grader can isolate and test the piggy processes first then the below...

        ///*
        //For paging
        OS.CreateProcess(new MemoryReadAndWrite(), OS.PriorityType.background);
        OS.CreateProcess(new MemoryReadAndWrite2(), OS.PriorityType.background);
        //I forced all the other proccess to background so they hopefully run after paging tests
        //Ping/Pong process testing
        OS.CreateProcess(new Ping(), OS.PriorityType.background);
        OS.CreateProcess(new Pong(), OS.PriorityType.background);
        //Generic Process testing
        OS.CreateProcess(new HelloWorld(), OS.PriorityType.background);
        OS.CreateProcess(new GoodbyeWorld(), OS.PriorityType.background);
        OS.CreateProcess(new LongRealTimeProcess(), OS.PriorityType.background);
       OS.CreateProcess(new SleepRealTimeProcess(), OS.PriorityType.background);
        //Devices Testing
        OS.CreateProcess(new FirstProcess(), OS.PriorityType.background);
        OS.CreateProcess(new SecondProcess(), OS.PriorityType.background);
        OS.CreateProcess(new FileWriter(), OS.PriorityType.background);
         //*/
        OS.Exit(); //Needs the exit call to remove from scheduler.
    }
}