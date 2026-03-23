import java.util.Random;
public class RandomDevice implements Device {
    private final Random[] random = new Random[10];

    @Override
    public int Open(String s) {
        //Loops over the random array, if the index is not empty we check if the supplied string is either null or empty, if it isn't we move forward and assume that the index is a see else, we create a new random object.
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
    //Nulls the device entry at passed index id.
    @Override
    public void Close(int id) {
        if (deviceIDInValid(id)) return;
        random[id] = null;
    }

    //Creates/Fills the bytes array with random values and returns.
    @Override
    public byte[] Read(int id, int size) {
        if (deviceIDInValid(id)) return new byte[0];
        byte[] bytes = new byte[size];
        random[id].nextBytes(bytes);
        return bytes;
    }

    //Goes to the byte index passed from to and generates random bytes till the index to.
    @Override
    public void Seek(int id, int to) {
        if (deviceIDInValid(id)) return;
        byte[] bytes = new byte[to];
        random[id].nextBytes(bytes);
    }

    //Return 0
    @Override
    public int Write(int id, byte[] data) {
        return 0;
    }
    //Helper to check wether id passes is valid.
    private boolean deviceIDInValid(int id) { return id < 0 || id >= random.length || random[id] == null; }
}