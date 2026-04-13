import java.util.Arrays;
import java.util.HashMap;

public class Kernel extends Process implements Device {
    private final Scheduler scheduler; //Scheduler member
    private final HashMap<Integer, PCB> pcbMap = new HashMap<>();
    private final boolean[] freePages = new boolean[1024];

    private final VFS vfs = new VFS();
    public Kernel(UserlandProcess[] startup) {
        scheduler = new Scheduler();
        scheduler.setKernel(this);
        //Create PCBs for processes and call's getter from scheduler to populate list in scheduler class.
        for (UserlandProcess up : startup) {
            PCB newProcess = new PCB(up, OS.PriorityType.interactive);
            scheduler.processes(newProcess);
            pcbMap.put(newProcess.pid, newProcess);
        }
        Arrays.fill(freePages, true); //Sets boolean array for free pages to true indicating free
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
            //If we have a current process
            if (scheduler.getCurrentlyRunning() != null) {
                //Check if the process is waiting
                if (scheduler.getCurrentlyRunning().isWaiting()) {
                    //If it is, we set the return value to the head of the message queue and set waiting to false so it can run again.
                    OS.retVal = scheduler.getCurrentlyRunning().getHeadMessage();
                    scheduler.getCurrentlyRunning().setWaiting(false);
                }
            }
            //Start some process then acquire kernel semaphore.
            scheduler.getCurrentlyRunning().start();
            stop();
        }
    }

    //Calls switch process from scheduler class to switch to the next process in the list.
    private void SwitchProcess() {
        scheduler.SwitchProcess();
    }

    //Calls scheduler's method to unschedule the current process so it never runs again and switches to the next process in the list.
    private void Exit() {
        FreeAllMemory(getCurrentlyRunning());
        pcbMap.remove(getCurrentlyRunning().pid);
        scheduler.removeWaitingProcesses(getCurrentlyRunning().pid);
        scheduler.ExitCurrentProcess();
    }

    //Creates a PCB for the userland process and adds it the appropriate queue based on priority.
    public int CreateProcess(UserlandProcess up, OS.PriorityType priority) {
        PCB newProcess = new PCB(up, priority);
        scheduler.processes(newProcess);
        pcbMap.put(newProcess.pid, newProcess);
        return newProcess.pid;
    }

    private void Sleep(int mills) {
        scheduler.Sleep(mills);
    }

    //Returns PID of currently running process.
    private int GetPid() {
        return getCurrentlyRunning().pid;
    }

    public int Open(String s) {
        int[] ids = getCurrentlyRunning().getIds();
        for (int i = 0; i < ids.length; i++) {
            //Call vfs open if result is -1, fail otherwise by returning -1
            if (ids[i] == -1) {
                ids[i] = vfs.Open(s);
                if (ids[i] != -1) {
                    return i;
                }
            }
        }
        return -1;
    }

    public void Close(int id) {
        if (invalidID(id)) return;
        var ids = getCurrentlyRunning().getIds()[id];
        getCurrentlyRunning().getIds()[id] = -1;
        vfs.Close(ids);
    }

    public byte[] Read(int id, int size) {
        if (invalidID(id)) return new byte[0];
        return vfs.Read(getCurrentlyRunning().getIds()[id], size);
    }

    public void Seek(int id, int to) {
        if (invalidID(id)) return;
        vfs.Seek(getCurrentlyRunning().getIds()[id], to);
    }

    public int Write(int id, byte[] data) {
        if (invalidID(id)) return 0;
        return vfs.Write(getCurrentlyRunning().getIds()[id], data);
    }

    //Copy Constructor, populate sender pid, find target PCB, add message to message queue, restore to run queue
    private void SendMessage(KernelMessage km) {
        KernelMessage kernelMessage = new KernelMessage(km);
        kernelMessage.setSenderPID(getCurrentlyRunning().pid);
        PCB target = pcbMap.get(kernelMessage.getTargetPID());
        if (target != null) {
            target.getMessages().add(kernelMessage);
            scheduler.restoreToQueue(target.pid);
        }
    }

    //Check if current process has a message, if it does take it off queue and return. If not, call waitingProcess which handles descheduling
    private KernelMessage WaitForMessage() {
        PCB currentProcess = getCurrentlyRunning();
        if (!currentProcess.getMessages().isEmpty())
            return currentProcess.getMessages().removeFirst();
        scheduler.waitingProcess(currentProcess);
        return null;
    }
    private int GetPidByName(String name) {
        return scheduler.GetPidByName(name);
    }


    //GetMapping should update (randomly) one of the two TLB entries.
    private void GetMapping(int virtualPage) {
        PCB currentProcess = getCurrentlyRunning();
        int[] memoryMap = currentProcess.getMemoryPageMap();
        //Use the currentTime to return either a 0 or 1 for randomly updating either TLB entries then cast to int.
        int index = (int) (System.currentTimeMillis() % 2);
        //Updates either one of the two TLB entries so either the first virtual
        Hardware.TLB[index][0] = virtualPage;
        Hardware.TLB[index][1] = memoryMap[virtualPage];
        //If there is no mapping, we kill the current process and print a seg fault message.
        if (memoryMap[virtualPage] == -1) {
            System.out.println("Segmentation fault for process: " + getCurrentlyRunning().pid + ", Process has been killed");
            Exit();
        }
    }

    //returns the start virtual address
    private int AllocateMemory(int size) {
        int pages = size / 1024;
        int[] memMap = getCurrentlyRunning().getMemoryPageMap();
        int startingPage = -1;
        int count = 0;

        // Search memoryPageMap for contiguous virtual space
        for (int i = 0; i < memMap.length; i++) {
            if (memMap[i] == -1) {
                if (count == 0) startingPage = i;
                count++;
                if (count == pages) break;
            } else {
                count = 0;
                startingPage = -1;
            }
        }

        // No virtual space found
        if (count < pages) return -1;

        // Find free physical pages, mark as in use, assign to process's map
        int virtualPage = startingPage;
        for (int i = 0; i < freePages.length && pages > 0; i++) {
            if (freePages[i]) {
                freePages[i] = false;
                memMap[virtualPage] = i;
                virtualPage++;
                pages--;
            }
        }

        return startingPage * 1024;
    }

    private boolean FreeMemory(int pointer, int size) {
       int pages = size / 1024;
       int startingPage = pointer / 1024;
       for (int i = 0; i < pages; i++) {
           int physicalPage = getCurrentlyRunning().getMemoryPageMap()[startingPage + i];
           if (physicalPage != -1) {
               freePages[physicalPage] = true;
               getCurrentlyRunning().getMemoryPageMap()[startingPage + i] = -1;
           }
       }
       return true;
    }

    private void FreeAllMemory(PCB currentlyRunning) {
        int[] memoryMap = currentlyRunning.getMemoryPageMap();
        for (int i = 0; i < memoryMap.length; i++) {
            if (memoryMap[i] != -1) {
                freePages[memoryMap[i]] = true;
                memoryMap[i] = -1;
            }
        }
    }
    //Accessor: returns currentlyRunning PCB from scheduler.
    public PCB getCurrentlyRunning() {
        return scheduler.getCurrentlyRunning();
    }
    //check if the id passed is valid. if not, return true.
    private boolean invalidID(int id) {
        return id < 0 || id >= getCurrentlyRunning().getIds().length || getCurrentlyRunning().getIds()[id] == -1;
    }
    public void removeEntries(int pidKey) {
        pcbMap.remove(pidKey);
    }
    public void freeAllMemory(PCB pcb) {
        FreeAllMemory(pcb);
    }
}