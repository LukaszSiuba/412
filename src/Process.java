import java.util.concurrent.Semaphore;

public abstract class Process implements Runnable{
    //Variables
    private final Thread thread;
    private final Semaphore semaphore;
    private volatile boolean isQuantumExpired;

    //Constructor to initialize the thread, semaphore, and quantum flag. Starts the thread.
    public Process() {
        this.thread = new Thread(this);
        this.semaphore = new Semaphore(0);
        this.isQuantumExpired = false;
        thread.start();
    }
    //Sets quantum flag to true to indicate process' quantum has expired
    public void requestStop() {
        isQuantumExpired = true;
    }
    public abstract void main(); // this is the class your subclasses will implement

    //Returns true if semaphore value is 0 i.e. no avaliable permits; false otherwise
    public boolean isStopped() {
        return semaphore.availablePermits() == 0;
    }

    //Returns true when thread is not alive; false otherwise
    public boolean isDone() {
        return !thread.isAlive();
    }
    //Allows thread to start executing by releasing semaphore
    public void start() {
        semaphore.release();
    }
    //Acquires semaphore, handles InterruptedException.
    public void stop() {
        try {
            semaphore.acquire();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt(); //Reinstates the thread's interrupted status, as the excpetion clears the signal.
        }
    }
    //Acquires semaphore then call main. Handles InterruptedException with return. | // *This is called by the Thread - NEVER CALL THIS!!!*
    public void run() {
        try {
            semaphore.acquire();
            main();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt(); //Reinstates the thread's interrupted status, as the excpetion clears the signal.
        }
    }
    //If isQuantumExpired flag is true, set isQuantumExpired flag to false and call switchProcess in OS class
    public void cooperate() {
        if (isQuantumExpired) {
            isQuantumExpired = false;
            OS.switchProcess();
        }
    }
}