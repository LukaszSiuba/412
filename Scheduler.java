import java.util.*;
import java.time.Clock;

public class Scheduler {
    //Instances
    //private final LinkedList<PCB> processList = new LinkedList<>();
    private PCB currentlyRunning;
    private final Random ran = new Random();

    //Queues for each priority
    private final Queue<PCB> realTimeQueue = new LinkedList<>();
    private final Queue<PCB> interactiveQueue = new LinkedList<>();
    private final Queue<PCB> backgroundQueue = new LinkedList<>();
    private final HashMap<Integer, PCB> waitingProcesses = new HashMap<>();

    //Initializes clock class to get current insance to data and time using default time zone.
    private final Clock clock = Clock.systemDefaultZone();
    //Sleep should not put the process back on our one queue, it should put the process in a separate list for sleeping processes.
    private final LinkedList<PCB> sleepingProcesses = new LinkedList<>();

    private  Kernel kernel;
    public void setKernel(Kernel kernel) {
        this.kernel = kernel;
    }
    //Uses schedulerAtFixedRate to set a timer that interrupts every 250ms.
    public Scheduler() {
        Timer timerForInterrupt = new Timer();
        timerForInterrupt.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (currentlyRunning != null)
                    currentlyRunning.requestStop();
            }
        }, 0, 250);
    }

    //Use an iterator to loop through sleeping process list, we check while the iterator has a next process, we set as a new PCB then check timing with current clock.
    public void SwitchProcess() {
        Hardware.ClearTheTLB(); //clear TLB on task switch
        Iterator<PCB> sleepingProcessesIterator = sleepingProcesses.iterator();
        while (sleepingProcessesIterator.hasNext()) {
            PCB sleepingProcess = sleepingProcessesIterator.next();
            //Assign the sleeping process to it's prority queue, then remove it from iterator as it is no longer sleeping and can be scheduled to run.
            if (sleepingProcess.getWakeup() <= clock.millis()) {
                assignProcessPriority(sleepingProcess);
                sleepingProcessesIterator.remove();
            }
        }
        //When a process ends, close all of its open devices and remove entries from kernel.
        if (currentlyRunning != null && currentlyRunning.isDone()) {
            kernel.freeAllMemory(currentlyRunning);
            kernel.removeEntries(currentlyRunning.pid);
            for (int i = 0; i < currentlyRunning.getIds().length; i++) {
                if (currentlyRunning.getIds()[i] != -1) {
                    kernel.Close(i);
                }
            }
            //Set current process to null and choose random from queue
            currentlyRunning = null;
            RandomProcessFromQueue();
            return;
        }
        if (currentlyRunning != null) {
            //Check if current process is timed out, if so, increment the timeout counter by 1. If it is not timed out, set counter to 0.
            if (currentlyRunning.isTimedOut()) {
                currentlyRunning.setRunTimeout(currentlyRunning.getRunTimeout() + 1);
            } else {
                currentlyRunning.setRunTimeout(0);
            }
            // Downgrade from realtime -> interactive -> background after >5 consecutive timeouts.
            if (currentlyRunning.getRunTimeout() >= 5) {
                OS.PriorityType previousPriority = currentlyRunning.getPriority();
                if (currentlyRunning.getPriority() == OS.PriorityType.realtime) {
                    currentlyRunning.setPriority(OS.PriorityType.interactive);
                } else if (currentlyRunning.getPriority() == OS.PriorityType.interactive) {
                    currentlyRunning.setPriority(OS.PriorityType.background);
                }
                //Handles demoted showcase
                if (previousPriority != currentlyRunning.getPriority()) {
                    System.out.println("Demoted from:" + previousPriority + "->" + currentlyRunning.getPriority() + "Process name: " + currentlyRunning.getName() + " PID: " + currentlyRunning.pid);
                }
                //Reset
                currentlyRunning.setRunTimeout(0);
            }
            //Set timeout to false, then add the process to whatever queue it demotes from or is.
            currentlyRunning.setTimedOut(false);
            assignProcessPriority(currentlyRunning);
        }
        //Assign queue
        RandomProcessFromQueue();
    }

    //Retrives the PCBs created by the kernel and adds them to processList.
    public void processes(PCB pcb) {
        assignProcessPriority(pcb);
        if (currentlyRunning == null) {
            SwitchProcess();
        }
    }
    //When a process shuts down (Exit), if any device ids are in use, it calls close() on each one.
    public void ExitCurrentProcess() {
        if (currentlyRunning != null) {
            for (int i = 0; i < currentlyRunning.getIds().length; i++) {
                if (currentlyRunning.getIds()[i] != -1) {
                    kernel.Close(i);
                }
            }
        }
        //Sets the shutdown process to null then calls switch to task switch.
        currentlyRunning = null;
        SwitchProcess();
    }

    //Sets the wakeup time setter for the currently running process + the requested time to current clock, then we add the sleeping process to list.
    public void Sleep(int milliseconds) {
        currentlyRunning.setWakeup(clock.millis() + milliseconds); //Add the requested tim to sleep to current clock value in ms.
        currentlyRunning.setRunTimeout(0);
        currentlyRunning.setTimedOut(false);
        sleepingProcesses.add(currentlyRunning);
        currentlyRunning = null;
        SwitchProcess(); //Task switch
    }

    //Gets the PCB priority level and adds it to whatever queue it belonds to based on level.
    public void assignProcessPriority(PCB pcb) {
        switch (pcb.getPriority()) {
            case realtime -> realTimeQueue.add(pcb);
            case interactive -> interactiveQueue.add(pcb);
            case background -> backgroundQueue.add(pcb);
        }
    }
    public void RandomProcessFromQueue() {
        int random = ran.nextInt(10); //0-9 range.
        //If there are real-time process, run 6/10 for real-time, 3/10 for interactive (if there is one), otherwise 1/10.
        if (!realTimeQueue.isEmpty()) {
            if (random < 6) {
                currentlyRunning = realTimeQueue.poll();
            } else if (random < 9) {
                if (!interactiveQueue.isEmpty())
                    currentlyRunning = interactiveQueue.poll();
                else if (!backgroundQueue.isEmpty())
                    currentlyRunning = backgroundQueue.poll();
                else
                    currentlyRunning = realTimeQueue.poll();
            } else {
                //If background not empty, set current proc to background, else if interactive not empty set to interactive, else real-time as there has to be a process.
                if (!backgroundQueue.isEmpty())
                    currentlyRunning = backgroundQueue.poll();
                else if (!interactiveQueue.isEmpty())
                    currentlyRunning = interactiveQueue.poll();
                else
                    currentlyRunning = realTimeQueue.poll();
            }
            //Otherwise, if there are interactive process(es), we will ¾ run interactive and ¼ run background. If there are only background, then use the first of those.
        } else if (!interactiveQueue.isEmpty()) {
            int interactiveRandom = ran.nextInt(4); //0-3
            if (interactiveRandom < 3) {
                currentlyRunning = interactiveQueue.poll();
            } else if (!backgroundQueue.isEmpty()) {
                currentlyRunning = backgroundQueue.poll();
                //If background empty, set to interactive as there has to be a process.
            } else {
                currentlyRunning = interactiveQueue.poll();
            }
            //default case always set to background
        } else {
            currentlyRunning = backgroundQueue.poll();
        }
    }
    //Loops over each queue and checks if the pcb with the name passed in is in the queue.
    public int processInQueue(Iterable<PCB> processQueue, String name) {
        for (PCB pcb : processQueue) {
            if (pcb.getName().equals(name)) {
                return pcb.pid;
            }
        }
        return -1; //Not found
    }
    //Returns the PID of a process with that name. Checks the three priorities queues, sleeping processes queue, and waiting processes hashmap by checking pcbs
    public int GetPidByName(String name) {
        for (Iterable<PCB> processQueue : Arrays.asList(realTimeQueue, interactiveQueue, backgroundQueue, sleepingProcesses,  waitingProcesses.values())) {
            int pid = processInQueue(processQueue, name);
            if (pid != -1) {
                return pid;
            }
        }
        //If the process is not in a queue, check if it is currently running.
        if (currentlyRunning != null && currentlyRunning.getName().equals(name)) {
            return currentlyRunning.pid;
        }
        return -1; //Not found
    }
    //if this PCB is waiting for a message restore it to its proper runnable queue
    public void restoreToQueue(int pid) {
        PCB pcb = waitingProcesses.remove(pid);
        if (pcb != null) {
            assignProcessPriority(pcb);
        }
    }
    //If current process does not have a message, we wait.
    public void waitingProcess(PCB pcb) {
        pcb.setWaiting(true);
        currentlyRunning = null;
        SwitchProcess();//Task switch
        waitingProcesses.put(pcb.pid, pcb);
    }
    //Remove process from waiting processes as we are calling EXIT kernel call.
    public void removeWaitingProcesses(int pid) {
        PCB pcb = waitingProcesses.remove(pid);
        if (pcb != null) {
            pcb.setWaiting(false);
        }
    }

    public PCB getCurrentlyRunning() {
        return currentlyRunning;
    }

    //Merges all the queues and processes into one arrayList for paging and returns the final array list.
    private ArrayList<PCB> mergeProcesses() {
        ArrayList<PCB> mergedProcesses = new ArrayList<>();
        //Uses List.of to populate the above arraylist with all the queues and the current process.
        List.of(realTimeQueue, interactiveQueue, backgroundQueue, sleepingProcesses, waitingProcesses.values()).forEach(mergedProcesses::addAll);
        if (currentlyRunning != null) mergedProcesses.add(currentlyRunning);
        return mergedProcesses;
    }
    //Finds if page in the process has physical memory. If found, marks process as true having a page in physical memory otherwise false
    private boolean processPhysicalMemoryPage(PCB pcb) {
        VirtualToPhysicalMapping[] memMap = pcb.getMemoryPageMap();
        for (int i = 0; i < memMap.length; i++) {
            if (memMap[i] != null && memMap[i].physicalPageNumber != -1) {
                return true;
            }
        }
        return false;
    }

    //Returns a random process that has a page in physical memory. Loops through all possible occurences where a process may be found.
    public PCB getRandomProcess() {
        ArrayList<PCB> mergedProcesses = mergeProcesses();
        //Keep searching randomly until we find a process with a physical memory page.
        for (;;) {
            //Creates a random index between 0 and the size of the allProcess array list
            int idx = ran.nextInt(mergedProcesses.size());
            //Get's the random process at whatever index was generated, if that process has a page in physical mem return it otherwise keep checking.
            PCB randomPCB = mergedProcesses.get(idx);
            if (processPhysicalMemoryPage(randomPCB)) {
                return randomPCB;
            }
        }
    }
}