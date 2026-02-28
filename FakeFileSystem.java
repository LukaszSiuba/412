import java.io.IOException;
import java.io.RandomAccessFile;
public class FakeFileSystem implements Device {
    RandomAccessFile[] random = new RandomAccessFile[10];
    @Override
    public int Open(String s) {
        //If filename is empty or null, return -1.
        if (s == null || s.isEmpty()) {
            throw new RuntimeException("Invalid file name");
        }
        for (int i = 0; i < random.length; i++) {
            if (random[i] == null) {
                try {
                    random[i] = new RandomAccessFile(s,"rw");
                    return i;
                } catch (IOException e) {
                    return -1;
                }
            }
        }
        return -1; //No empty slots
    }

    @Override
    public void Close(int id) {
        if (id < 0 || id >= random.length || random[id] == null) {
            return;
        }
        try {
            random[id].close();
            random[id] = null;
        } catch (IOException e) {
            throw new RuntimeException("Error closing file");
        }

    }

    @Override
    public byte[] Read(int id, int size) {
        if (id < 0 || id >= random.length || random[id] == null || size <= 0) {
            return new byte[0];
        }
        byte[] bytes = new byte[size];
        try {
            int read = random[id].read(bytes);
            if (read < size) {
                // If EOF or less data, return what was read
                if (read <= 0) return new byte[0];
                byte[] actualBytes = new byte[read];
                System.arraycopy(bytes, 0, actualBytes, 0, read);
                return actualBytes;
            }
        } catch (IOException e) {

        }
        return bytes;
    }

    @Override
    public void Seek(int id, int to) {
        if (id < 0 || id >= random.length || random[id] == null || to < 0) {
            throw new RuntimeException("Seek operation failed for invalid parameters.");
        }
        try {
            random[id].seek(to);
        } catch (IOException e) {
            throw new RuntimeException("Seek operation failed.");
        }
    }

    @Override
    public int Write(int id, byte[] data) {
        if (id < 0 || id >= random.length || random[id] == null || data == null) {
           throw new RuntimeException("Write operation failed for invalid parameters.");
        }
        try {
            random[id].write(data);
            return data.length;
        } catch (IOException e) {
            throw new RuntimeException("Write operation failed.");
        }
    }
}