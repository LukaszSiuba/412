public class MemoryReadAndWrite2 extends UserlandProcess{
    @Override
    public void main() {
        System.out.println("\n==== Paging: Test Writing And Reading Memory for Other Process====");
        System.out.println("Writing 8 pages to memory for process" + OS.GetPID());
        //Allocate a total of 8 pages of memory for process
        int malloc3 = OS.AllocateMemory(1024 * 4);
        int malloc4 = OS.AllocateMemory(1024 * 4);
        //Expect 0 for start of first VA pointer then 4096 for second VA pointer
        System.out.println("Virtual Address is -> " + malloc3 + " and " + malloc4);
        System.out.println("----Writing two messages----");
        byte[] message3 = "Test Message3".getBytes(); //13 bytews
        byte[] message4 = "Test Message4".getBytes(); //13 bytes
        System.out.println("My two messages are: " + new String(message3) + " and " + new String(message4));
        //Write each individual byte to memory for first message
        WriteToMem(malloc3, message3);
        WriteToMem(malloc4, message4);
        System.out.println("I am done writing both messages to memory, now I will read them back.");
        //Store the messages
        byte[] storedMessage3 = new byte[message3.length];
        byte[] storedMessage4 = new byte[message4.length];
        //Read each individual byte from memory for messages
        ReadFromMem(malloc3, storedMessage3);
        ReadFromMem(malloc4, storedMessage4);
        System.out.println("I have read both messages back from memory");
        System.out.println("Message 3 is " + new String(storedMessage3) + " and Message 4 is " + new String(storedMessage4));
        System.out.println("Process: " + OS.GetPID() + " Is saying: 'I'm hungry, I want to extend my memory even more memory'");
        System.out.println("Allocating 50 more pages of memory.");
        int size = 1024 * 50;
        System.out.println("Size of memory to allocate is " + size);
        int extraPointer = OS.AllocateMemory(size);
        System.out.println("Extra memory allocated at pointer " + extraPointer); //Expect 8192
        System.out.println("Testing OS.FreeMemory() by writing to extra allocated memory then freeing it.");
        Hardware.Write(extraPointer, (byte) 5);
        System.out.println("Wrote 5 bytes to memory, let me read it back: " + Hardware.Read(extraPointer));
        var freeMemory = OS.FreeMemory(extraPointer, size);
        System.out.println("I have freed the memory and this is what I see now: " + freeMemory + " , I see true so it must of have been freed!");
        System.out.println("Oh no! I have been programmed to read from the freed memory IM GOING TO DIE!");
        Hardware.Read(extraPointer); //Expect seg fault since memory is freed
    }

    //Write to memory with the malloc pointer and the byte[] message
    private void WriteToMem(int pointer, byte[] messages) {
        for (int i = 0; i < messages.length; i++) {
            Hardware.Write(pointer + i, messages[i]);
        }
    }
    //Read from memory with the malloc pointer and the byte[] message
    private void ReadFromMem(int pointer, byte[] messages) {
        for (int i = 0; i < messages.length; i++) {
            messages[i] = Hardware.Read(pointer + i);
        }
    }
}