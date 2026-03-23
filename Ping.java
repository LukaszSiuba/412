public class Ping extends UserlandProcess {
    @Override
    public void main() {
        int pongPID = -1;
        while (pongPID == -1) {
            pongPID = OS.GetPidByName("Pong"); // "Pong" not "PONG"
            cooperate();
        }
        System.out.println("I am PING, pong = " + pongPID);
        int what = 0;
        OS.SendMessage(new KernelMessage(pongPID, what, new byte[0]));
        while (true) {
            KernelMessage messagePing = OS.WaitForMessage();
            int senderPID = messagePing.getSenderPID();
            System.out.println("PING: from: " + senderPID + " to: " + OS.GetPID() + " what: " + messagePing.getWhatMessage()); // print what not data
            what++; // increment what
            OS.SendMessage(new KernelMessage(pongPID, what, new byte[0]));
        }
    }
}