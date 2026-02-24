public class Kernel extends Process  {
    private final Scheduler scheduler; //Scheduler member

    public Kernel(UserlandProcess[] startup) {
        scheduler = new Scheduler();
        //Create PCBs for processes and call's getter from scheduler to populate list in scheduler class.
        for (UserlandProcess up : startup) {
            scheduler.processes(new PCB(up, OS.PriorityType.interactive));
        }
    }
    @Override
    public void main() {
        while (true) { // Warning on infinite loop is OK...
            switch (OS.currentCall) { // get a job from OS, do it
                case SwitchProcess -> SwitchProcess();
                // Priority Schduler
                case Exit -> Exit();
                case CreateProcess ->  // Note how we get parameters from OS and set the return value
                        OS.retVal = CreateProcess((UserlandProcess) OS.parameters.get(0), (OS.PriorityType) OS.parameters.get(1));
                case Sleep -> Sleep((int) OS.parameters.get(0));
                case GetPID -> OS.retVal = GetPid();
                // Devices
                case Open -> OS.retVal = Open((String) OS.parameters.get(0));
                case Close -> Close((int) OS.parameters.get(0));
                case Read -> OS.retVal = Read((int) OS.parameters.get(0), (int) OS.parameters.get(1));
                case Seek -> Seek((int) OS.parameters.get(0), (int) OS.parameters.get(1));
                case Write -> OS.retVal = Write((int) OS.parameters.get(0), (byte[]) OS.parameters.get(1));
                // Messages
                case GetPIDByName -> OS.retVal = GetPidByName((String) OS.parameters.get(0));
                case SendMessage -> SendMessage((KernelMessage) OS.parameters.get(0));
                case WaitForMessage -> OS.retVal = WaitForMessage();
                // Memory
                case GetMapping -> GetMapping((int) OS.parameters.get(0));
                case AllocateMemory -> OS.retVal = AllocateMemory((int) OS.parameters.get(0));
                case FreeMemory -> OS.retVal = FreeMemory((int) OS.parameters.get(0), (int) OS.parameters.get(1));

            }
            //Start some process then acquire kernel semaphore.
            scheduler.currentlyRunning.start();
            stop();
        }
    }

    //Calls switch process from scheduler class to switch to the next process in the list.
    private void SwitchProcess() {
        scheduler.SwitchProcess();
    }

    //Calls scheduler's method to unschedule the current process so it never runs again and switches to the next process in the list.
    private void Exit() {
        scheduler.ExitCurrentProcess();
    }

    //Creates a PCB for the userland process and adds it the appropriate queue based on priority.
    public int CreateProcess(UserlandProcess up, OS.PriorityType priority) {
        PCB newProcess = new PCB(up, priority);
        scheduler.processes(newProcess);
        return newProcess.pid;
    }

    private void Sleep(int mills) {
        scheduler.Sleep(mills);
    }

    //Returns PID of currently running process.
    private int GetPid() {
        return getCurrentlyRunning().pid;
    }

    private int Open(String s) {
        return 0; // change this
    }

    private void Close(int id) {
    }

    private byte[] Read(int id, int size) {
        return null; // change this
    }

    private void Seek(int id, int to) {
    }

    private int Write(int id, byte[] data) {
        return 0; // change this
    }

    private void SendMessage(KernelMessage km) {
    }

    private KernelMessage WaitForMessage() {
        return null;
    }

    private int GetPidByName(String name) {
        return 0; // change this
    }

    private void GetMapping(int virtualPage) {
    }

    private int AllocateMemory(int size) {
        return 0; // change this
    }

    private boolean FreeMemory(int pointer, int size) {
        return true;
    }

    private void FreeAllMemory(PCB currentlyRunning) {
    }
    //Accessor: returns currentlyRunning PCB from scheduler.
    public PCB getCurrentlyRunning() {
        return scheduler.currentlyRunning;
    }
}