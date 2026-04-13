public class Ping extends UserlandProcess {
    @Override
    public void main() {
        int PongPID = OS.GetPidByName("Pong");
        //Prints introductory message, they find eachother using (using GetPidByName)
        System.out.println("I am Ping, pong = " + PongPID);
        int what = 0;
        //Send message to Pong
        OS.SendMessage(new KernelMessage(PongPID, what, new byte[0]));
        while (true) {
            //We wait for the Message from Pong in Pings's queue for messages
            KernelMessage messagePing = OS.WaitForMessage();
            //We get the senderPID (PONG), targetPID (PING), and the what i.e type of message
            int senderPID = messagePing.getSenderPID();
            int targetPID = messagePing.getTargetPID();
            what = messagePing.getWhatMessage();
            //Print the resolved i.e. expected message from PING
            System.out.println("PING: from: " + senderPID + " to: " + targetPID + " what: " + what);
            //Send back reply
            what++;
            KernelMessage reply = new KernelMessage(senderPID, what, new byte[0]);
            OS.SendMessage(reply);
        }
    }
}