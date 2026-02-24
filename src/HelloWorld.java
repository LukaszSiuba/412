public class HelloWorld extends UserlandProcess{
    @Override
    public void main() {
        while (true) {
            try {
                System.out.println("Hello World");
                cooperate();
                Thread.sleep(50);
            } catch (Exception e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}