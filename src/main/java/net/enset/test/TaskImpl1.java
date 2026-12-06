package net.enset.test;

public class TaskImpl1 extends Thread {
    public TaskImpl1() {
        super("Heritage-Thread");
    }

    @Override
    public void run() {
        for (int i = 1; i <= 3; i++) {
            System.out.println(getName() + " : iteration " + i);
        }
    }
}
