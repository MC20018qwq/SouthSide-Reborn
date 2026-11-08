package dev.veil.engine;
import com.google.gson.Gson;
import java.nio.file.*;
public final class Main {
    public static void main(String[] args) throws Exception {
        if (args.length != 1) throw new IllegalArgumentException("Usage: veil <config.json>");
        Config config = new Gson().fromJson(Files.readString(Path.of(args[0])), Config.class);
        new Transformer().run(config);
    }
}
