public class FileWriter extends UserlandProcess{
    @Override
    public void main() {
        System.out.println("\n====Test Writing to file====");
        String hello = "Hello, I have wrote here!";
        System.out.println("Going to write this message in text.txt -> " + hello);
        var file1 = OS.Open("file text.txt");
        OS.Seek(file1, 0);
        System.out.println("File contents of text.txt before writing (Expect Nothing) -> " + new String(OS.Read(file1, 25)).trim()); //When testing, this removes the null bytes being sent so instead of 25 boxes, it should just be empty.
        var wrote = OS.Write(file1, hello.getBytes());
        System.out.println("Wrote this many bytes to file (Expect 25) -> " + wrote); //Should be 25.
        OS.Seek(file1, 0);
        System.out.println("File contents of text.txt after writing (Expect Message) -> " + new String(OS.Read(file1, 25)));
        OS.Close(file1);
        System.out.println("==== We Are Done Writing, Exiting From This Process =====\n");
        OS.Exit();
    }
}