public class Init extends UserlandProcess{
    @Override
    //After the init process creates the other processes, we have to remove it from the scheduler by by clearing params, marking call as exit, and starting the kernel. *Check assignment 1, said to have INIT process*
    public void main() {
        //PING - PONG PROCESSES RUN FIRST FOR ASSIGNMENT
        OS.CreateProcess(new Ping(), OS.PriorityType.realtime);
        OS.CreateProcess(new Pong(), OS.PriorityType.realtime);

        OS.CreateProcess(new HelloWorld(), OS.PriorityType.background);
        OS.CreateProcess(new GoodbyeWorld(), OS.PriorityType.background);
        OS.CreateProcess(new LongRealTimeProcess(), OS.PriorityType.interactive);
        OS.CreateProcess(new SleepRealTimeProcess(), OS.PriorityType.interactive);
        //Set the devices here since they output spaces etc in console
        OS.CreateProcess(new FirstProcess(), OS.PriorityType.background);
        OS.CreateProcess(new SecondProcess(), OS.PriorityType.background);
        OS.CreateProcess(new FileWriter(), OS.PriorityType.background);
        OS.CreateProcess(new memTest(), OS.PriorityType.background);
        OS.Exit(); //Needs the exit call to remove from scheduler.
    }
}