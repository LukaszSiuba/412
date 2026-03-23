import java.util.Arrays;
import java.util.HashMap;

public class VFS implements Device{
    //Need an array of device and id's. Will map VFS to id to (device,id) tuple.
    private final Device[] devices = new Device[10];
    private final int[] ids = new int[10];
    private final HashMap<String, Device> map = new HashMap<>();

    //Fill ids array with -1 to indicate empty, create two new devices called random and file
    public VFS() {
        Arrays.fill(ids, -1);
        map.put("random", new RandomDevice());
        map.put("file", new FakeFileSystem());
    }

    @Override
    public int Open(String s) {
        if (s == null || s.isEmpty()) {
            throw new RuntimeException("Filename cannot be empty or null");
        }
        String[] split = s.split(" ", 2);
        Device deviceName = map.get(split[0]);
        if (deviceName == null)
            return -1;
        //If not parameters are going to be passed, create a new String array.
        if (split.length == 1)
            split = new String[] {split[0], ""};
        //Pass remainder of split to open() call on device
        int deviceID = deviceName.Open(split[1]);
        if (deviceID == -1)
            return -1;
        //Enumarates over devices and if the entry is null within the devices array we create the VFS tuple (device,id)
        for (int i = 0; i < devices.length; i++) {
            if (devices[i] == null) {
                devices[i] = deviceName;
                ids[i] = deviceID;
                return i;
            }
        }
        return -1;
    }
    @Override
    public void Close(int id) {
        if (deviceIDInValid(id)) {
            return;
        }
        devices[id].Close(ids[id]);
        devices[id] = null;
        ids[id] = -1;

    }

    @Override
    public byte[] Read(int id, int size) {
        if (deviceIDInValid(id)) {
            return new byte[0];
        }
        return devices[id].Read(ids[id], size);
    }

    @Override
    public void Seek(int id, int to) {
        if (deviceIDInValid(id)) {
            return;
        }
        devices[id].Seek(ids[id], to);

    }

    @Override
    public int Write(int id, byte[] data) {
        if (deviceIDInValid(id)) {
            return 0;
        }
        return devices[id].Write(ids[id], data);
    }
    private boolean deviceIDInValid(int id) { return id < 0 || id >= devices.length || devices[id] == null; }
}