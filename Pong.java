public class Pong extends UserlandProcess {
    @Override
    public void main() {
        //Prints introductory message, they find eachother using (using GetPidByName)
        System.out.println("I am PONG, ping = " + OS.GetPidByName("Ping"));
        while (true) {
            //We wait for the Message from Ping in Pong's queue for messages
            KernelMessage messagePong = OS.WaitForMessage();
            //We get the senderPID (PING), targetPID (PONG), and the what i.e type of message
            int senderPID = messagePong.getSenderPID();
            int targetPID = messagePong.getTargetPID();
            int what = messagePong.getWhatMessage();
            //Print the resolved i.e. expected message from PING
            System.out.println("PONG: from: " + senderPID + " to: " + targetPID + " what: " + what);
            //Send back reply
            KernelMessage reply = new KernelMessage(senderPID, what, new byte[0]);
            OS.SendMessage(reply);
        }
    }
}