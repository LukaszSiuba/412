import java.util.Arrays;

public class Piggy extends UserlandProcess {
    @Override
    public void main() {
        int processesTotalMemoryBytes = 100 * 1024; //100 pages, 1024 kb per page.
        int pageCount = 100;
        //Allocate the memory for the piggy process and create a message
        int malloc = OS.AllocateMemory(processesTotalMemoryBytes);
        byte[] message = ("Piggy"+OS.GetPID()).getBytes(); //Write a unique message for each process
        byte[] storedMessage = new byte[message.length]; //Store the message

        //Write to memory
        for (int i = 0; i < pageCount; i++) {
            WriteToMem(malloc + i * 1024, message);
        }
        OS.Sleep(50);
        //Read from memory
        for (int i = 0; i < pageCount; i++) {
            ReadFromMem(malloc + i * 1024, storedMessage);
        }
        //Check if after
        if (byteMatch(message,storedMessage)) {
            System.out.println("-----");
            System.out.println("I am Piggy "+OS.GetPID()+" and I have successfully read and written to memory!");
            System.out.println("I wrote: " + new String(message));
            System.out.println("I read: " + new String(storedMessage));
            System.out.println("-----");
        }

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
    //Validate bytes from message of wrote and read.
    private boolean byteMatch(byte[] message,byte[] storedMessage) {
        return Arrays.equals(message, storedMessage);
    }
}