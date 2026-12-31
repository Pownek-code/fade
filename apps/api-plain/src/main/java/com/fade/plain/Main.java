
package com.fade.plain;

import com.fade.plain.server.Listener;
import java.io.*;

public class Main {
    public static void main(String[] args) throws IOException {
        Listener server = new Listener(8081);
        server.start();
    }
}
