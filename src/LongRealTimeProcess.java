public class LongRealTimeProcess extends UserlandProcess {
    @Override
    public void main() {
        while (true) {
            System.out.println("Long Real Time Process Running");
            try {
                Thread.sleep(500); //Sleep for 500ms to simulate a long running process. Goes past timer hit of 250ms expiring the quantum.
                cooperate();
            } catch (Exception e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}