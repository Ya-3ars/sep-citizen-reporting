package de.hwg.sep.cityreports;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.net.Uri;

import androidx.exifinterface.media.ExifInterface;

import java.io.*;

public final class PhotoPreparer {
    private PhotoPreparer() {}

    public static File prepare(Context context, Uri uri) throws IOException {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            BitmapFactory.decodeStream(in, null, options);
        }
        if (options.outWidth <= 0
                || options.outHeight <= 0
                || (long) options.outWidth * options.outHeight > 100_000_000)
            throw new IOException("Ungültiges oder zu großes Bild.");
        options.inJustDecodeBounds = false;
        options.inSampleSize = 1;
        while (Math.max(options.outWidth, options.outHeight) / options.inSampleSize > 3200)
            options.inSampleSize *= 2;
        Bitmap bitmap;
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            bitmap = BitmapFactory.decodeStream(in, null, options);
        }
        if (bitmap == null) throw new IOException("Bild nicht lesbar.");
        File result = null;
        try {
            Matrix matrix = new Matrix();
            try (InputStream in = context.getContentResolver().openInputStream(uri)) {
                ExifInterface exif = new ExifInterface(in);
                matrix.postRotate(exif.getRotationDegrees());
                if (exif.isFlipped()) matrix.postScale(-1, 1);
            }
            float scale = Math.min(1f, 1600f / Math.max(bitmap.getWidth(), bitmap.getHeight()));
            matrix.postScale(scale, scale);
            Bitmap adjusted =
                    Bitmap.createBitmap(
                            bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
            if (adjusted != bitmap) {
                bitmap.recycle();
                bitmap = adjusted;
            }
            File directory = new File(context.getCacheDir(), "photos");
            if (!directory.isDirectory() && !directory.mkdirs())
                throw new IOException("Fotospeicher nicht verfügbar.");
            result = File.createTempFile("prepared-", ".jpg", directory);
            try (OutputStream out = new FileOutputStream(result)) {
                if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out))
                    throw new IOException("Bild nicht lesbar.");
            }
            if (result.length() > 5 * 1024 * 1024) throw new IOException("Das Foto ist zu groß.");
            return result;
        } catch (IOException | RuntimeException error) {
            if (result != null) result.delete();
            throw error;
        } finally {
            bitmap.recycle();
        }
    }
}
