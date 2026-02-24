public class PCB { // Process Control Block
    private static int nextPid = 1;
    public int pid;
    private OS.PriorityType priority;
    private final UserlandProcess userlandprocess;
    private Long wakeup; //Captures sleep state of process.
    private int runTimeout = 0; //Holds the amount of time a process runs to timeout.
    private boolean timedOutState = false;
    //Assigns the pid to nextPid and increments nextPid and set's priority and userlandprocess to passed parameters.
    PCB(UserlandProcess up, OS.PriorityType priority) {
        this.pid = nextPid++;
        this.priority = priority;
        this.userlandprocess = up;
    }

    //Returns the name of the process by getting the class first, then the name of the class.
    public String getName() {
        return userlandprocess.getClass().getName();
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
}