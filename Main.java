package ui;

import service.Hospital;

public class Main {
    public static void main(String[] args) {
        new LoginMenu(new Hospital("data")).run();
    }
}
