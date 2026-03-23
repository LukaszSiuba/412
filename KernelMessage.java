import java.util.Arrays;

/**
 * Sender creates the message, we want to make a new copy for the recipient to get.
 */

public class KernelMessage {
    private int senderPID;
    private final int targetPID, typeOfMessage;
    private final byte[] data;

    //Constructor
    public KernelMessage(int targetPID, int typeOfMessage, byte[] data) {
        this.targetPID = targetPID;
        this.typeOfMessage = typeOfMessage;
        this.data = (data == null) ? null : Arrays.copyOf(data, data.length);
    }

    //Copy Constructor
    public KernelMessage(KernelMessage km) {
        this.targetPID = km.targetPID;
        this.typeOfMessage = km.typeOfMessage;
        this.data = (km.data == null) ? null : Arrays.copyOf(km.data, km.data.length);
        this.senderPID = km.senderPID;
    }

    //Getters
    public int getSenderPID() {
        return senderPID;
    }

    public int getTargetPID() {
        return targetPID;
    }

    public int getWhatMessage() {
        return typeOfMessage;
    }

    public byte[] getData() {
        return (data == null) ? null : Arrays.copyOf(data, data.length);
    }

    //Setter ~ Sender will create the message.
    public void setSenderPID(int senderPID) {
        this.senderPID = senderPID;
    }

    @Override
    public String toString() {
        return "Sender PID ->" + senderPID + '\n' +
                "Target PID ->" + targetPID + '\n' +
                "Type of Message ->" + typeOfMessage + '\n' +
                "Data ->" + Arrays.toString(data);
    }
}