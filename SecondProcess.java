public class SecondProcess extends UserlandProcess {
    @Override
    public void main() {
        System.out.println("====Second Process Has Started To Open Devices From The First Process!====");
        int f1 = OS.Open("file t1.txt");
        int f2 = OS.Open("file t2.txt");
        OS.Seek(f1, 0);
        OS.Seek(f2, 0);
        byte[] r1 = OS.Read(f1, 10);
        byte[] r2 = OS.Read(f2, 10);
        System.out.println("Process 2 -> This is what I see for t1.txt " + new String(r1).trim());
        System.out.println("Process 2 -> This is what I see for t2.txt " + new String(r2).trim());

        OS.Write(f1, "This is Process 2 Writing to t1.txt".getBytes());
        OS.Seek(f1, 0);
        byte[] process2 = OS.Read(f1, 100);
        System.out.println("Process 2 -> This is what I see for t1.txt after writing: " + " " + new String(process2).trim());
        System.out.println("====Second Process Has Finished!====");
        OS.Exit();
    }
}