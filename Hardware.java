public class Hardware {
    //1Kb pages and 1MB of memory
    private final static int pageSize = 1024;
    private static final byte[] memory = new byte[1048576];
    static final int[][] TLB = new int[2][2];
    public static byte Read(int address) {
        int pageNumber = address / pageSize;
        int pageOffset = address % pageSize;
            for (int[] ints : TLB) {
                if (ints[0] == pageNumber) {
                    var physicalAddress = ints[1] * pageSize + pageOffset;
                    return memory[physicalAddress];
                }
            }
            OS.GetMapping(pageNumber);
            for (int[] ints : TLB) {
                if (ints[0] == pageNumber) {
                    var physicalAddress = ints[1] * pageSize + pageOffset;
                    return memory[physicalAddress];
                }
            }
            return 0;
        }
    public static void Write(int address, byte value) {
        int pageNumber = address / pageSize;
        int pageOffset = address % pageSize;
            for (int[] ints : TLB) {
                if (ints[0] == pageNumber) {
                    var physicalAddress = ints[1] * pageSize + pageOffset;
                    memory[physicalAddress] = value;
                    return;
                }
            }
            OS.GetMapping(pageNumber);
            for (int[] ints : TLB) {
                if (ints[0] == pageNumber) {
                    var physicalAddress = ints[1] * pageSize + pageOffset;
                    memory[physicalAddress] = value;
                    return;
                }
            }
        }
    }