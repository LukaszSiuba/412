public class Hardware {
    private static final int pageSize = 1024; //1 KB pages
    public static final byte[] PhysicalMemory = new byte[1048576]; //1 MB of memory
    public static final int[][] TLB = new int[2][2];

    public static byte Read(int address) {
       return PhysicalMemory[CalculatePhysicalAddress(address)];
    }

    public static void Write(int address, byte value) {
        PhysicalMemory[CalculatePhysicalAddress(address)] = value;
    }

    private static int CalculatePhysicalAddress(int address) {
        int PageNumber = address/pageSize;
        int PageOffset = address % pageSize;
        int index = LoopOverTLB(PageNumber);
        //If mapping exists, calculate and return physical address
        if (index != -1)
            return TLB[index][1] * pageSize + PageOffset;
        //If the mapping does not exist, we call OS.GetMapping then try again to find a match in the TLB and calculate the physical address.
        OS.GetMapping(PageNumber);
        index = LoopOverTLB(PageNumber);
        //If mapping exists, calculate and return physical address else
        if (index != -1)
            return TLB[index][1] * pageSize + PageOffset;
        return -1;
    }

    //Loops over the TLB to find a virtual to physical mapping and returns the index where mapping is found.
    private static int LoopOverTLB(int pageNumber) {
        for (int i = 0; i < TLB.length; i++) {
            if (TLB[i][0] == pageNumber) {
                return i;
            }
        }
        return -1;
    }
    //Clear the TLB on a Task Switch
    public static void ClearTheTLB() {
        for (int i = 0; i < TLB.length; i++) {
            TLB[i][0] = -1;
            TLB[i][1] = -1;
        }
    }
}