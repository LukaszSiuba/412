public class Pong extends UserlandProcess {
    @Override
    public void main() {
        int pingPID = -1;
        while (pingPID == -1) {
            pingPID = OS.GetPidByName("Ping"); // "Ping" not "PING"
            cooperate();
        }
        System.out.println("I am PONG, ping = " + pingPID);
        while (true) { // wait first, Ping sends first
            KernelMessage messagePing = OS.WaitForMessage();
            int senderPID = messagePing.getSenderPID();
            System.out.println("PONG: from: " + senderPID + " to: " + OS.GetPID() + " what: " + messagePing.getWhatMessage()); // print what not data
            OS.SendMessage(new KernelMessage(senderPID, messagePing.getWhatMessage(), new byte[0]));
        }
    }
}