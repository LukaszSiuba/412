import java.util.Arrays;
import java.util.HashMap;

public class Kernel extends Process implements Device {
    private final Scheduler scheduler; //Scheduler member
    private final HashMap<Integer, PCB> pcbMap = new HashMap<>();
    private final boolean[] freePages = new boolean[1024];
    //Paging - Int to track the page number and store swap file instance.
    private  int nextPageToWriteOut = 0;
    private final int swapFile;

    private final VFS vfs = new VFS();
    public Kernel(UserlandProcess[] startup) {
        scheduler = new Scheduler();
        scheduler.setKernel(this);
        swapFile = vfs.Open("file SwapFile");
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
        if (virtualPage < 0 || virtualPage >= 1024) return;
        int PageSize = 1024;
        byte[] TotalMem = Hardware.PhysicalMemory;
        PCB currentProcess = getCurrentlyRunning();
        VirtualToPhysicalMapping[] memoryMap = currentProcess.getMemoryPageMap();
        //If there is no mapping, we kill the current process and print a seg fault message. Also check for out of bounds when pointer is out of range of the memory map.
        if (memoryMap.length <= virtualPage|| memoryMap[virtualPage] == null) {
            System.out.println("Segmentation fault for process: " + getCurrentlyRunning().pid);
            Exit();
            return;
        }
        //If the physical page is -1, we find a physical page in use and assign it
        if (memoryMap[virtualPage].physicalPageNumber == -1) {
            boolean foundPhysicalPage = physicalPageInUse(memoryMap, virtualPage);
            //If no physical pages are found, we start the page swap process
            if (!foundPhysicalPage) {
                //Indication for page swap
                if (nextPageToWriteOut % 150 == 0)
                    System.out.println("We expect later processes to swap while earlier process fill avaliable space: Page swap triggered" + getCurrentlyRunning().pid);
                PCB RandomProcess = scheduler.getRandomProcess();
                VirtualToPhysicalMapping[] pages = RandomProcess.getMemoryPageMap();
                //Have to find where the physical page is in use from the random process
                for (VirtualToPhysicalMapping page : pages) {
                    if (page != null && page.physicalPageNumber != -1) {
                        int randomPageNumber = page.physicalPageNumber;
                        //Assign a new block of the swap file if they didnt have one already for the victim page.
                        if (page.onDiskPageNumber == -1) {
                            page.onDiskPageNumber = nextPageToWriteOut++;
                        }
                        //Write the victim page to disk, we need the position of where to write in the disk, the physical offset of the victim page number, and the victim page data.
                        int diskPosition = page.onDiskPageNumber * PageSize;
                        int offset = randomPageNumber * PageSize;
                        byte[] data = new byte[PageSize];
                        System.arraycopy(TotalMem, offset, data, 0, PageSize);
                        //Seek to the correct position where the swap file will be written to then write the swap file to disk with the corrsponding victim page data.
                        vfs.Seek(swapFile, diskPosition);
                        vfs.Write(swapFile, data);
                        //Set the victim physical page to -1 and ours to the victims old value
                        page.physicalPageNumber = -1;
                        memoryMap[virtualPage].physicalPageNumber = randomPageNumber;
                        break;
                    }
                }
            }
            //If data was previously written to disk, load the old data in and populate physical page.
            if (memoryMap[virtualPage].onDiskPageNumber != -1) {
                int diskPosition = memoryMap[virtualPage].onDiskPageNumber * PageSize;
                int physicalOffset = memoryMap[virtualPage].physicalPageNumber * PageSize;
                //Seek to old data, and read it.
                vfs.Seek(swapFile, diskPosition);
                byte[] pageData = vfs.Read(swapFile, PageSize);
                //Load old data into physical memory and populate the physical page
                System.arraycopy(pageData, 0, TotalMem, physicalOffset, PageSize);
            } else {
                //So if we have no data ever written to disk, take the offset where the physical page number is located, create a data byte[] array then fill the physical memory where offset is with 0s.
                int physicalOffset = memoryMap[virtualPage].physicalPageNumber * PageSize;
                byte[] data = new byte[PageSize];
                System.arraycopy(data, 0, TotalMem, physicalOffset, PageSize);
            }
        }
        //Use the currentTime to return either a 0 or 1 for randomly updating either TLB entries then cast to int.
        int index = (int) (System.currentTimeMillis() % 2);
        //Updates either one of the two TLB entries so either the first virtual
        Hardware.TLB[index][0] = virtualPage;
        Hardware.TLB[index][1] = memoryMap[virtualPage].physicalPageNumber;

    }

    //returns the start virtual address
    private int AllocateMemory(int size) {
        if (size <= 0 || size % 1024 != 0) return -1;
        PCB currentProcess = getCurrentlyRunning();
        VirtualToPhysicalMapping[] memMap = currentProcess.getMemoryPageMap();
        int amountOfPages = size / 1024;
        //Hold the start of where the virtual pointer should point for the free block and hold the count for the consecutive free pages found.
        int startingVirtualPointer = -1;
        int consecutiveFreePages = 0;
        //Loop over the memMap virtual to physical mapping array and check if the index is null meaning that have not allocated space yet to a free page slot. So no mapping entries
        for (int i = 0; i < memMap.length; i++) {
            if (memMap[i] == null) {
                //If the count is 0, we set the start of the block to the index.
                if (consecutiveFreePages == 0)
                    startingVirtualPointer = i;
                //Then we increment the count of free pages found then check If the count is equal to the amount of pages that we actual need if it is we break.
                if (++consecutiveFreePages == amountOfPages)
                    break;
            //This index is not a free page so reset the counter and start of the virtual pointer
            } else {
                consecutiveFreePages = 0;
                startingVirtualPointer = -1;
            }
        }
        //Check after we find the consecutive free pages, if the is less than what we actually need we return -1
        if (consecutiveFreePages < amountOfPages)
            return -1;
        //Creates new instances of VirtualToPhysicalMapping and populates the memory map array for each page.
        for (int i = startingVirtualPointer; i < startingVirtualPointer + amountOfPages; i++) {
            memMap[i] = new VirtualToPhysicalMapping();
        }
        //Return the starting virtual pointer (Page) for the block of free memory and multiply it by 1 kb for address.
        return startingVirtualPointer * 1024;
    }

    private boolean FreeMemory(int pointer, int size) {
        //Preliminary checks for validation
        if (size <= 0 || size % 1024 != 0 || pointer < 0 || pointer % 1024 != 0)
            return false;
        PCB currentProcess = getCurrentlyRunning();
        VirtualToPhysicalMapping[] memMap = currentProcess.getMemoryPageMap();
        int virtualAddress = pointer / 1024;
        int amountToFree = size / 1024;
        //Check if the virtual address and the amount to free is out of bounds in the memory map.
        if (virtualAddress + amountToFree > memMap.length )
            return false;
        //Loop over the count of pages that we need to free and mark the physical pages as not in use and remove the mappings from memMap
        for (int i = virtualAddress; i < virtualAddress + amountToFree; i++) {
            //Set the Virtual To Physical Mapping (VTP) object to the current processes memory block at the virtual add.
            VirtualToPhysicalMapping vtpEntry = memMap[i];
            //If the vtp entry is not null then check if the physical page number is not -1 if not we update the physical memory in use and set the entry for each block to null.
            if (vtpEntry != null ) {
                if (vtpEntry.physicalPageNumber != -1 ) {
                    freePages[vtpEntry.physicalPageNumber] = true;
                }
                memMap[i] = null;
            }
        }
        //Clear the TLB after freeing the memory.
        Hardware.ClearTheTLB();
        return true;
    }

    //Free all of the memory of the currently running process.
    private void FreeAllMemory(PCB currentlyRunning) {
        if (currentlyRunning == null) return;
        VirtualToPhysicalMapping[] memMap = currentlyRunning.getMemoryPageMap();
        //Loop over the processes memory map and free all of the pages.
        for (int i = 0; i < memMap.length; i++) {
            if (memMap[i] != null) {
                if (memMap[i].physicalPageNumber != -1) {
                    freePages[memMap[i].physicalPageNumber] = true;
                }
                memMap[i] = null;
            }
        }
        //Clear TLB after freeing all memory.
        Hardware.ClearTheTLB();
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

    //If the physical page is -1, we find a physical page in use and assign it
    private boolean physicalPageInUse(VirtualToPhysicalMapping[] memoryMap, int virtualPage) {
        for (int i = 0; i < freePages.length; i++) {
            if (freePages[i]) {
                freePages[i] = false;
                memoryMap[virtualPage].physicalPageNumber = i;
                return true;
            }
        }
        return false;
    }
}