import java.util.*;
public class RandomDevice implements Device{
    Random[] random = new Random[10];

    //Maybe add the error checking
    @Override
    public int Open(String s) {
        for (int i = 0; i < random.length; i++) {
            if (random[i] == null) {
                if (s != null && !s.isEmpty()) {
                    random[i] = new Random(Integer.parseInt(s));
                } else {
                    random[i] = new Random();
                }
                return i;
            }
        }
        return -1;
    }

    @Override
    public void Close(int id) {
        random[id] = null;
    }

    @Override
    public byte[] Read(int id, int size) {
        byte[] bytes = new byte[size];
        random[id].nextBytes(bytes);
        return bytes;
    }
    @Override
    public void Seek(int id, int to) {
        byte[] bytes = new byte[to];
        random[id].nextBytes(bytes);

    }

    @Override
    public int Write(int id, byte[] data) {
        return 0;
    }
}

