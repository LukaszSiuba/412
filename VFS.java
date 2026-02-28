import java.util.Arrays;
import java.util.HashMap;

public class VFS implements Device{
    Device[] devices = new Device[10];
    int[] ids = new int[10];
    private final HashMap<String, Device> map = new HashMap<>(); //Maps string to device

    public VFS() {
        Arrays.fill(ids, -1);
        map.put("random", new RandomDevice());
        map.put("file", new FakeFileSystem());
    }
    @Override
    public int Open(String s) {
        //If filename is empty or null, return -1.
        if (s == null || s.isEmpty()) {
            return -1;
        }
        String[] inputString = s.split(" ", 2); //"random 100, file data.dat" -> ["random", "100"], ["file", "data.dat"]
        if (inputString.length < 2) {
            return -1;
        }
        String deviceName = inputString[0];
        String passedParam = inputString[1];

        Device device = map.get(deviceName);
        if (device == null) {
            return -1;
        }
        int dd = device.Open(passedParam);
        if (dd == -1) {
            return -1;
        }
        for (int i = 0; i < devices.length; i++) {
            if (devices[i] == null) {
                devices[i] = device;
                ids[i] = dd;
                return i;
            }

        }
        device.Close(dd); // Clean up if no slot in VFS
        return -1;
    }

    /// Removes the Device and ID entries, sets devices to null based on passed id index and set's ids array to -1 to indicate empty.
    @Override
    public void Close(int id) {
        if (id < 0 || id >= devices.length || devices[id] == null) {
            return;
        }
        devices[id].Close(ids[id]);
        devices[id] = null;
        ids[id] = -1;
    }

    @Override
    public byte[] Read(int id, int size) {
        if (id < 0 || id >= devices.length || devices[id] == null) {
            return new byte[0];
        }
        return devices[id].Read(ids[id], size);
    }

    @Override
    public void Seek(int id, int to) {
        if (id < 0 || id >= devices.length || devices[id] == null) {
            return;
        }
        devices[id].Seek(ids[id], to);

    }

    @Override
    public int Write(int id, byte[] data) {
        if (id < 0 || id >= devices.length || devices[id] == null) {
            return 0;
        }
        return devices[id].Write(ids[id], data);
    }
}