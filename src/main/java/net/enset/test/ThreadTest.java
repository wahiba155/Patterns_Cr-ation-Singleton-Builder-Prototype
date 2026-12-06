package net.enset.test;

public class ThreadTest {
    public static void main(String[] args) throws InterruptedException {
        Thread first = new TaskImpl1();
        Thread second = new Thread(new TaskImpl2(), "Implementation-Runnable");
        Thread third = new Thread(() -> {
            for (int i = 1; i <= 3; i++) {
                System.out.println(Thread.currentThread().getName() + " : iteration " + i);
            }
        }, "Expression-lambda");
        System.out.println("=== Trois syntaxes, demarrage avec start() ===");
        first.start();
        second.start();
        third.start();
        first.join();
        second.join();
        third.join();
        if (first.isAlive() || second.isAlive() || third.isAlive()) {
            throw new AssertionError("Les threads doivent etre termines");
        }
        System.out.println("OK : les trois threads sont termines apres join().");
    }
}
