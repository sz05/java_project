package com.billing.service;

import com.billing.util.TimeUtils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class BillImageService {

    private static final String BILLS_FOLDER = "data/bills/";

    public String store(File photo) throws IOException {
        String newPath = BILLS_FOLDER + "bill_" + TimeUtils.forFileName() + "_" + photo.getName();
        new File(BILLS_FOLDER).mkdirs();
        Files.copy(photo.toPath(), new File(newPath).toPath());
        return newPath;
    }

    public void delete(String path) {
        if (path != null) {
            new File(path).delete();
        }
    }
}
