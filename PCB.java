import java.util.Arrays;
import java.util.LinkedList;

public class PCB { // Process Control Block
    private static int nextPid = 1;
    public int pid;
    private OS.PriorityType priority;
    private final UserlandProcess userlandprocess;
    private Long wakeup; //Captures sleep state of process.
    private int runTimeout = 0; //Holds the amount of time a process runs to timeout.
    private boolean timedOutState = false;
    private final int[] ids = new int[10];
    private final String name;
    private final LinkedList<KernelMessage> messages = new LinkedList<>();
    private  boolean isWaiting;
    private final VirtualToPhysicalMapping[] memPageMap = new VirtualToPhysicalMapping[100]; //100 of Virtual to physical mapping classes

    //Assigns the pid to nextPid and increments nextPid and set's priority and userlandprocess to passed parameters.
    PCB(UserlandProcess up, OS.PriorityType priority) {
        this.pid = nextPid++;
        this.priority = priority;
        this.userlandprocess = up;
        this.isWaiting = false;
        name = up.getClass().getSimpleName();
        //Fill both the ids and memPageMap int arrays with -1s meaning no ids and no mappings
        Arrays.fill(ids, -1);
    }

    //Returns the name of the process by getting the class first, then the name of the class.
    public String getName() {
        return name;
    }

    //Returns the priority type of the process.
    OS.PriorityType getPriority() {
        return priority;
    }

    public void requestStop() { /* calls userlandprocess’ requestStop() */
        timedOutState = true;
        userlandprocess.requestStop();
    }

    public void stop() { /* calls userlandprocess stop() */
        userlandprocess.stop();
    }

    public boolean isDone() { /* calls userlandprocess’ isDone() */
        return userlandprocess.isDone();
    }

    void start() { /* calls userlandprocess’ start() */
        userlandprocess.start();
    }
    public void setPriority(OS.PriorityType newPriority) {
        priority = newPriority;
    }

    public Long getWakeup() {
        return wakeup;
    }
    public void setWakeup(Long wakeup) {
        this.wakeup = wakeup;
    }

    public boolean isTimedOut() {
        return timedOutState;
    }

    public void setTimedOut(boolean timedOut) {
        this.timedOutState = timedOut;
    }

    public int getRunTimeout() {
        return runTimeout;
    }

    public void setRunTimeout(int runTimeout) {
        this.runTimeout = runTimeout;
    }

    public LinkedList<KernelMessage> getMessages() {
        return messages;
    }

    public boolean isWaiting() {
        return isWaiting;
    }
    public void setWaiting(boolean waiting) {
        isWaiting = waiting;
    }
    //If messages is empty return null, else return the first/next message in queue.
    public KernelMessage getHeadMessage() {
        return messages.isEmpty() ? null : messages.poll();
    }

    //Accessor
    public int[] getIds() {
        return ids;
    }
    //Returns the memory page map of VirtualToPhysicalMappings
    public VirtualToPhysicalMapping[] getMemoryPageMap() {
        return memPageMap;
    }
}