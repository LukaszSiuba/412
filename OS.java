import java.util.ArrayList;
import java.util.List;

public class OS {
    private static Kernel ki; // The one and only one instance of the kernel.

    public static List<Object> parameters = new ArrayList<>();
    public static Object retVal;

    public enum CallType {SwitchProcess,SendMessage, Open, Close, Read, Seek, Write, GetMapping, CreateProcess, Sleep, GetPID, AllocateMemory, FreeMemory, GetPIDByName, WaitForMessage, Exit}
    public static CallType currentCall;

    //Should start the kernel here.
    private static void startTheKernel() {
        PCB current = ki.getCurrentlyRunning();
        ki.start();
        //If we have a current process, stop it.
        if (current != null)
            current.stop();
        //If we dont have a current process, we call helper to wait till kernel returns value. Waits for Startup to complete and initialize first process.
        if (ki.getCurrentlyRunning() == null)
            waitForProcess();
    }
    //Helper for startTheKernel, waits until kernal has started a process and has set the return value.
    private static void waitForProcess() {
        //Wait until the kernel returns a return value from processes, will continue sleeping till then.
        while (retVal == null) {
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    //Clears the parameters to clear queue for kernel, sets the current call to switch process, and starts the kernel by releasing the semaphore in the kernel to begin execution.
    private static void kernelStartupInitializer() {
        parameters.clear();
        currentCall = CallType.SwitchProcess;
        ki.start();
    }

    //This is for kernel calls after startup.
    public static void switchProcess() {
        parameters.clear();
        currentCall = CallType.SwitchProcess;
        startTheKernel();
    }

    //Initializes the kernel and calls switchProcess to have the kernel start the first process on startup.
    public static void Startup(UserlandProcess[] init) {
        ki = new Kernel(init);
        kernelStartupInitializer(); //NOTE: Initial startup of kernel, because no current process exists yet.
    }

    public enum PriorityType {realtime, interactive, background}

    /* For each kernel call, we have to reset the parameters, add the parameters of the function to the parameters list,
     * set the currentCall to the specific kernal call, switch to kernal by calling startTheKernel(),
     * then type cast the return value and set it to retVal. (Note: void functions don't return anything)
     */
    public static int CreateProcess(UserlandProcess up, PriorityType priority) {
        parameters.clear();
        parameters.add(up);
        parameters.add(priority);
        currentCall = CallType.CreateProcess;
        startTheKernel();
        return (int) retVal;
    }
    public static int GetPID() {
        parameters.clear();
        currentCall = CallType.GetPID;
        startTheKernel();
        return (int) retVal;
    }

    public static void Exit() {
        parameters.clear();
        currentCall = CallType.Exit;
        startTheKernel();
    }

    public static void Sleep(int mills) {
        parameters.clear();
        parameters.add(mills);
        currentCall = CallType.Sleep;
        startTheKernel();
    }

    // Devices
    public static int Open(String s) {
        parameters.clear();
        parameters.add(s);
        currentCall = CallType.Open;
        startTheKernel();
        return (int) retVal;
    }

    public static void Close(int id) {
        parameters.clear();
        parameters.add(id);
        currentCall = CallType.Close;
        startTheKernel();
    }

    public static byte[] Read(int id, int size) {
        parameters.clear();
        parameters.add(id);
        parameters.add(size);
        currentCall = CallType.Read;
        startTheKernel();
        return (byte[]) retVal;
    }

    public static void Seek(int id, int to) {
        parameters.clear();
        parameters.add(id);
        parameters.add(to);
        currentCall = CallType.Seek;
        startTheKernel();
    }

    public static int Write(int id, byte[] data) {
        parameters.clear();
        parameters.add(id);
        parameters.add(data);
        currentCall = CallType.Write;
        startTheKernel();
        return (int) retVal;
    }

    // Messages
    public static void SendMessage(KernelMessage km) {
        parameters.clear();
        parameters.add(km);
        currentCall = CallType.SendMessage;
        startTheKernel();
    }

    public static KernelMessage WaitForMessage() {
        parameters.clear();
        currentCall = CallType.WaitForMessage;
        startTheKernel();
        return (KernelMessage) retVal;
    }

    public static int GetPidByName(String name) {
        parameters.clear();
        parameters.add(name);
        currentCall = CallType.GetPIDByName;
        startTheKernel();
        return (int) retVal;
    }

    // Memory
    public static void GetMapping(int virtualPage) {
        parameters.clear();
        parameters.add(virtualPage);
        currentCall = CallType.GetMapping;
        startTheKernel();
    }
    //Need ot ensure that size and pointer are multiples of 1024, return failure if not.
    public static int AllocateMemory(int size ) {
        if (size % 1024 != 0) return -1;
        parameters.clear();
        parameters.add(size);
        currentCall = CallType.AllocateMemory;
        startTheKernel();
        return (int) retVal;
    }

    //Need ot ensure that size and pointer are multiples of 1024, return failure if not.
    public static boolean FreeMemory(int pointer, int size) {
        if (size % 1024 != 0 || pointer % 1024 != 0 ) return false;
        parameters.clear();
        parameters.add(pointer);
        parameters.add(size);
        currentCall = CallType.FreeMemory;
        startTheKernel();
        return (boolean) retVal;
    }
}