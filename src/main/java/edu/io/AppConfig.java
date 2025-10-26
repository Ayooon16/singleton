package edu.io;
import org.yaml.snakeyaml.Yaml;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.util.HashMap;
import java.util.Map;

public class AppConfig {
    private static AppConfig instance;
    private final Map<String, Object> values = new HashMap<>();
    private final Yaml yaml = new Yaml();

    private AppConfig() {}

    public static synchronized AppConfig getInstance() {
        if (instance == null) {
            instance = new AppConfig();
        }
        return instance;
    }

    public void set(String key, Object value) {
        values.put(key, value);
    }

    public String get(String key) {
        Object v = values.get(key);
        return v == null ? null : v.toString();
    }

    public Object get(String key, Class<?> type) {
        Object v = values.get(key);
        if (v == null) return null;
        return type.cast(v);
    }

    public void load(String path) {
        File f = new File(path);
        if (!f.exists()) throw new RuntimeException("file not found: " + path);
        try (Reader r = new FileReader(f)) {
            Object loaded = yaml.load(r);
            if (loaded == null) {
                values.clear();
                return;
            }
            if (!(loaded instanceof Map)) throw new RuntimeException("unexpected YAML type");
            values.clear();
            for (Map.Entry<?, ?> e : ((Map<?, ?>) loaded).entrySet()) {
                values.put(String.valueOf(e.getKey()), e.getValue());
            }
        } catch (IOException e) {
            throw new RuntimeException("failed to read file: " + path, e);
        }
    }

    public void save(String path) {
        File f = new File(path);
        File parent = f.getParentFile();
        if (parent != null && !parent.exists()) {
            if (!parent.mkdirs() && !parent.exists()) {
                throw new RuntimeException("failed to create directories: " + parent);
            }
        }
        try (Writer w = new FileWriter(f)) {
            yaml.dump(values, w);
        } catch (IOException e) {
            throw new RuntimeException("failed to write file: " + path, e);
        }
    }}