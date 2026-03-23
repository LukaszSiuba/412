import java.util.Arrays;

public class FirstProcess extends UserlandProcess{
    @Override
    public void main() {
        System.out.println("====First Process Has Started to Open Devices====");
        //Test file device
        int f1 = OS.Open("file t1.txt");
        int f2 = OS.Open("file t2.txt");
        int f3 = OS.Open("file t3.txt");

        //Writing to first file to showcase bytes, message, and before and after close with seek.
        System.out.println("I am attempting to write to file t1.txt");
        int w1 = OS.Write(f1, "hello".getBytes());
        System.out.println("I have wrote " + w1 + " bytes to file t1.txt");
        OS.Seek(f1, 0);
        byte[] beforeClose = OS.Read(f1, 5);
        System.out.println("Before closing file t1.txt, I see: " + new String(beforeClose));
        OS.Close(f1);
        OS.Seek(f1, 0);
        byte[] m1 = OS.Read(f1, 5);
        System.out.println("I am attempting to read from file t1.txt but it is closed" + " Resultant: " + new String(m1)); //Should print nothing since closed

        //Second run of tests for file 1
        OS.Write(f2, "goodbye".getBytes());
        OS.Seek(f2, 0);
        byte[] r2 = OS.Read(f2, 7);
        System.out.println("\nI have wrote a message to new file t2.txt with: " + new String(r2));
        OS.Close(f2);
        byte[] closedr2 = OS.Read(f2, 7);
        System.out.println("File t2.txt got closed, what do I see? ->" + new String(closedr2));

        System.out.println("Final file I am writing to: t3.txt");
        OS.Write(f3, "keeping alive".getBytes());
        OS.Seek(f3, 0);
        byte[] r3 = OS.Read(f3, 13);
        System.out.println("I have wrote a message to new file t3.txt with: " + new String(r3));
        OS.Seek(f3, 7);
        byte[] r4 = OS.Read(f3, 10);
        System.out.println("I just seeked 10 bytes forward, let us see what I see: " + new String(r4).trim());
        OS.Seek(f3, 0);
        byte[] r5 = OS.Read(f3, 20);
        System.out.println("Eeekkk I don't like that, let's seek back to the start!!! -> " + new String(r5).trim());
        System.out.println("\n====Done with file device, moving on to random device====\n");
        //Tests Random
        int random1 = OS.Open("random 100");
        int random2 = OS.Open("random 100");
        int random3 = OS.Open("random 200");
        int random4 = OS.Open("random 500");
        OS.Close(random3);
        byte[] read1 = OS.Read(random1, 10);
        byte[] read2 = OS.Read(random2, 10);
        byte[] read3 = OS.Read(random3, 10);
        byte[] read4 = OS.Read(random4, 10);
        //Random 100 should print the same seed
        System.out.println("Seed value of random 100: " + Arrays.toString(read1));
        System.out.println("Seed value of random 100 with another device: " + Arrays.toString(read2));
        //Should print nothing since closed
        System.out.println("We closed this random device what do we see? random 200: " + Arrays.toString(read3));
        System.out.println("Random 500: " + Arrays.toString(read4));
        OS.Close(random1);
        System.out.println("====Done With Random Devices, First Process Is Exiting====\n");
        OS.Exit();
    }
}