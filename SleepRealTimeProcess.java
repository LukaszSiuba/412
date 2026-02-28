public class SleepRealTimeProcess extends UserlandProcess {
    @Override
    public void main() {
        while (true) {
            System.out.println("Sleeping Process has started. PID -> " + OS.GetPID());
            try {
                System.out.println("[SLEEPING PROCESS] Going to sleep. PID -> " +  OS.GetPID());
                OS.Sleep(100);
                System.out.println("Sleeping Process has woke up. PID -> " + OS.GetPID());
            } catch (Exception e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}