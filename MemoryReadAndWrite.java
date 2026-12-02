public class MemoryReadAndWrite extends UserlandProcess{
    @Override
    public void main() {
        System.out.println("==== Paging: Test Writing And Reading Memory====");
        System.out.println("Writing 8 pages to memory for process " + OS.GetPID());
        //Allocate a total of 8 pages of memory for process using 2 pointers
        int malloc = OS.AllocateMemory(1024 * 4);
        int malloc2 = OS.AllocateMemory(1024 * 4);
        //Expect 0 for start of first VA pointer then 4096 for second VA pointer
        System.out.println("Virtual Address pointer is at " + malloc + " and " + malloc2);
        //Write two new messages for each pointer
        System.out.println("----Writing two messages----");
        byte[] message = "Test Message".getBytes(); //12 bytes
        byte[] message2 = "Test Message2".getBytes(); //13 bytes
        System.out.println("My two messages are: " + new String(message) + " and " + new String(message2));
        //Write each individual byte to memory for first and second message
        WriteToMem(malloc, message);
        WriteToMem(malloc2, message2);
        System.out.println("I am done writing both messages to memory, now I will read them back.");
        //Store the messages
        byte[] storedMessage = new byte[message.length];
        byte[] storedMessage2 = new byte[message2.length];
        //Read each individual byte from memory for messages
        ReadFromMem(malloc, storedMessage);
        ReadFromMem(malloc2, storedMessage2);
        System.out.println("I have read both messages back from memory");
        System.out.println("Message 1 is " + new String(storedMessage) + " and Message 2 is " + new String(storedMessage2));
        System.out.println( "Process: " + OS.GetPID() + " Is saying: 'I'm hungry, I want to extend my memory even more memory'");
        System.out.println("Allocating 10 more pages of memory.");
        int size = 1024 * 10;
        System.out.println("Size of memory to allocate is " + size);
        int extraPointer = OS.AllocateMemory(size);
        System.out.println("Extra memory allocated at pointer " + extraPointer); //Expect 8192
        System.out.println("Testing OS.FreeMemory() by writing to extra allocated memory then freeing it.");
        Hardware.Write(extraPointer, (byte) 5);
        System.out.println("Wrote 5 bytes to memory, let me read it back: " + Hardware.Read(extraPointer));
        var freeMemory = OS.FreeMemory(extraPointer, size);
        System.out.println("I have freed the memory and this is what I see now: " + freeMemory + " , I see true so it must of have been freed!");
        System.out.println("====Done Writing and Reading Memory. Exiting====");
        OS.Exit();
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