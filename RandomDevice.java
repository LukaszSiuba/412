import java.util.Random;
public class RandomDevice implements Device{
    Random[] randomObjects = new Random[10]; //Array of ten items of random objects

    @Override
    public int Open(String s) {
        //Loop over Random[]
        for (int i = 0; i < randomObjects.length; i++) {
            //Checks if the spot is empty/null, if yes, we assign the index to be the seed for the random class converting string s to an integer if s is not null or empty, else we create a new random object
            if (randomObjects[i] == null) {
                if (s != null && !s.isEmpty()) {
                    try {
                        randomObjects[i] = new Random(Integer.parseInt(s));
                    } catch (NumberFormatException e) {
                        randomObjects[i] = new Random();
                    }
                } else {
                    randomObjects[i] = new Random();
                }
                return i;
            }
        }
        return -1; //No empty slot found.
    }
    //Nulls the device entry in the array at the respective index
    @Override
    public void Close(int id) {
        if (deviceIDValid(id))
            randomObjects[id] = null;
    }

    //Create/fill an array with random values
    @Override
    public byte[] Read(int id, int size) {
        byte[] bytes = new byte[size];
        if (deviceIDValid(id))
            randomObjects[id].nextBytes(bytes);
        return bytes;
    }
    //Read random bytes
    @Override
    public void Seek(int id, int to) {
        byte[] bytes = new byte[to]; //byte array of size to ~ where we go till
        if (deviceIDValid(id))
            randomObjects[id].nextBytes(bytes); //Generate random bytes to move forward
    }
    //Do nothing return 0.
    @Override
    public int Write(int id, byte[] data) {
        return 0;
    }
    //Helper to check if the device is is valid, checks out of bounds, slot taken, negative id
    private boolean deviceIDValid(int id) {
        return id >= 0 && id < randomObjects.length && randomObjects[id] != null;
    }
}