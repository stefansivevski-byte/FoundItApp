package com.example.founditapp.util;

import android.content.Context;
import android.net.Uri;
import androidx.core.content.FileProvider;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class PhotoUtils {

    private static File photosDir(Context context) {
        File dir = new File(context.getFilesDir(), "photos");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    public static File createPhotoFile(Context context) {
        return new File(photosDir(context), "photo_" + System.currentTimeMillis() + ".jpg");
    }

    public static Uri uriForFile(Context context, File file) {
        return FileProvider.getUriForFile(context,
                context.getPackageName() + ".fileprovider", file);
    }

    public static File copyToPhotoFile(Context context, Uri source) throws IOException {
        try (InputStream in = context.getContentResolver().openInputStream(source)) {
            if (in == null) {
                throw new IOException("Cannot open image");
            }
            File target = createPhotoFile(context);
            try (OutputStream out = new FileOutputStream(target)) {
                byte[] buffer = new byte[8192];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    out.write(buffer, 0, read);
                }
            }
            return target;
        }
    }

    public static void deletePhoto(String path) {
        if (path != null && !path.isEmpty()) {
            File file = new File(path);
            if (file.exists()) {
                file.delete();
            }
        }
    }
}
