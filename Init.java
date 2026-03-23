public class Init extends UserlandProcess{
    @Override
    //After the init process creates the other processes, we have to remove it from the scheduler by by clearing params, marking call as exit, and starting the kernel. *Check assignment 1, said to have INIT process*
    public void main() {

        OS.CreateProcess(new Ping(), OS.PriorityType.interactive);
        OS.CreateProcess(new Pong(), OS.PriorityType.interactive);

        //For the Devices Assignment, I have set these to realtime so they show up first
       // OS.CreateProcess(new FirstProcess(), OS.PriorityType.realtime);
       // OS.CreateProcess(new SecondProcess(), OS.PriorityType.realtime);
       // OS.CreateProcess(new FileWriter(), OS.PriorityType.realtime);
        //Set these to interactive so lower in the heirarchy to run after devices.
       // OS.CreateProcess(new LongRealTimeProcess(), OS.PriorityType.interactive);
       // OS.CreateProcess(new SleepRealTimeProcess(), OS.PriorityType.interactive);
       // OS.CreateProcess(new HelloWorld(), OS.PriorityType.background);
       // OS.CreateProcess(new GoodbyeWorld(), OS.PriorityType.background);
        OS.Exit(); //Needs the exit call to remove from scheduler.
    }
}