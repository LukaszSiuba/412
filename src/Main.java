public class Main {
    public static void main(String[] args) {
        //Remember, startup includes the test programs automatically.
        OS.Startup(new UserlandProcess[]{
                new IdleProcess(),
                new Init() //Main shouldn’t do anything else, either now or in the future. Any new processes we want to make should be made in the Init process.
        });
    }
}