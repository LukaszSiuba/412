public class BruteForceSegFault extends UserlandProcess {
    @Override
    public void main() {
        System.out.println("\n==== Paging: Test Brute Force Seg Fault====");
        System.out.println("I'm going to brute force a seg fault by accessing memory past my allocated size. Process: " + OS.GetPID());
        var size = 1024*2;
        System.out.println("I have allocated " + size + " bytes of memory.");
        int pointer = OS.AllocateMemory(size);
        System.out.println("My pointer address is at " + pointer );
        System.out.println("Done allocating, I'm going to read ahead");
        Hardware.Read(size * 5);
    }
}