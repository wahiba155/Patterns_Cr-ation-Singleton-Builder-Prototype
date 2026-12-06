package net.enset.test;

public class TaskImpl2 implements Runnable {
    @Override
    public void run() {
        for (int i = 1; i <= 3; i++) {
            System.out.println(Thread.currentThread().getName() + " : iteration " + i);
        }
    }
}
