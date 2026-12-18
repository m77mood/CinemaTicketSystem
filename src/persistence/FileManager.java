package persistence;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import service.CinemaSystem;

public class FileManager {

    private final String filePath;

    public FileManager() {
        this("cinemaData.ser");
    }

    public FileManager(String filePath) {
        this.filePath = (filePath == null || filePath.trim().isEmpty()) ? "cinemaData.ser" : filePath.trim();
    }

    public boolean saveData(CinemaSystem system) {
        if (system == null) {
            return false;
        }
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(system);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public boolean updateData(CinemaSystem system) {
        return saveData(system);
    }

    public CinemaSystem loadData() {
        File file = new File(filePath);
        if (!file.exists()) {
            CinemaSystem fresh = new CinemaSystem();
            fresh.setFileManager(this);
            fresh.seedDefaultData();
            return fresh;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = ois.readObject();
            if (obj instanceof CinemaSystem) {
                CinemaSystem loaded = (CinemaSystem) obj;
                loaded.setFileManager(this);
                return loaded;
            }
        } catch (IOException | ClassNotFoundException e) {
            CinemaSystem fallback = new CinemaSystem();
            fallback.setFileManager(this);
            fallback.seedDefaultData();
            return fallback;
        }
        CinemaSystem fallback = new CinemaSystem();
        fallback.setFileManager(this);
        fallback.seedDefaultData();
        return fallback;
    }
}