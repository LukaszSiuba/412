public class GoodbyeWorld extends UserlandProcess{
    @Override
    public void main() {
        while (true) {
            try {
                System.out.println("Goodbye World");
                cooperate();
                Thread.sleep(50);
            } catch (Exception e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}