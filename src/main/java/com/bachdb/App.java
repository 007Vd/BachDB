
package com.bachdb;

import java.io.IOException;
import java.nio.file.Path;

public class App {

    public static void main(String[] args) {

        Path databasePath = Path.of("data", "bachdb.db");

        try (Database database = new Database(databasePath)) {

            database.set("composer", "Johann Sebastian Bach");
            database.set("period", "Baroque");

            System.out.println("Composer: " + database.get("composer"));
            System.out.println("Period: " + database.get("period"));

            database.delete("period");

            System.out.println("Period after deletion: "
                    + database.get("period"));

        } catch (IOException e) {
            System.err.println("Database error: " + e.getMessage());
        }
    }
}
