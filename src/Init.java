public class Init extends UserlandProcess{
    @Override
    //After the init process creates the other processes, we have to remove it from the scheduler by by clearing params, marking call as exit, and starting the kernel. *Check assignment 1, said to have INIT process*
    public void main() {
        OS.CreateProcess(new LongRealTimeProcess(), OS.PriorityType.realtime);
        OS.CreateProcess(new SleepRealTimeProcess(), OS.PriorityType.realtime);
        OS.CreateProcess(new HelloWorld(), OS.PriorityType.interactive);
        OS.CreateProcess(new GoodbyeWorld(), OS.PriorityType.background);
        OS.Exit(); //Needs the exit call to remove from scheduler.
    }
}