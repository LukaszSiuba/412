import java.io.RandomAccessFile;

public class FakeFileSystem implements Device{
    private final RandomAccessFile[] random = new RandomAccessFile[10];

    @Override
    public int Open(String s) {
        if (s == null || s.isEmpty()) {
            throw new RuntimeException("Filename cannot be empty or null");
        }
        for (int i = 0; i < random.length; i++) {
            if (random[i] == null) {
                try {
                    random[i] = new RandomAccessFile(s, "rw");
                    return i;
                } catch (Exception e) {
                    throw new RuntimeException("Could not open file: " + s);
                }
            }
        }
        return -1;
    }

    @Override
    public void Close(int id) {
        if (deviceIDInValid(id)){
            return;
        }
        try {
            random[id].close();
            random[id] = null;
        } catch (Exception e) {
            throw new RuntimeException("Could not close file: " + id);
        }
    }

    @Override
    public byte[] Read(int id, int size) {
        if (deviceIDInValid(id)) {
            return new byte[0];
        }
        byte[] bytes = new byte[size];
        try {
            random[id].read(bytes);
        } catch (Exception e) {
            throw new RuntimeException("Could not read from file: " + id);
        }
        return bytes;
    }

    @Override
    public void Seek(int id, int to) {
        if (deviceIDInValid(id)){
            return;
        }
        try {
            random[id].seek(to);
        } catch (Exception e) {
            throw new RuntimeException("Could not seek in file: " + id);
        }
    }

    @Override
    public int Write(int id, byte[] data) {
        if (deviceIDInValid(id)) {
            return 0;
        }
        try {
            random[id].write(data);
        } catch (Exception e) {
            throw new RuntimeException("Could not write to file: " + id);
        }
        return data.length;
    }
    private boolean deviceIDInValid(int id) { return id < 0 || id >= random.length || random[id] == null; }
}