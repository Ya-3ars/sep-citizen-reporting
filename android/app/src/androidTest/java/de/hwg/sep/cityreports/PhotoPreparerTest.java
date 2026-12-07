package de.hwg.sep.cityreports;

import static org.junit.Assert.*;

import android.graphics.*;
import android.net.Uri;

import androidx.exifinterface.media.ExifInterface;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.*;

@RunWith(AndroidJUnit4.class)
public class PhotoPreparerTest {
    @Test
    public void exifRotationAndReflectionPreservePixelOrientation() throws Exception {
        var context = ApplicationProvider.getApplicationContext();
        for (int orientation :
                new int[] {
                    ExifInterface.ORIENTATION_ROTATE_90, ExifInterface.ORIENTATION_FLIP_HORIZONTAL
                }) {
            File source = File.createTempFile("qa-exif-", ".jpg", context.getCacheDir()),
                    prepared = null;
            try {
                Bitmap original = Bitmap.createBitmap(80, 40, Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(original);
                Paint paint = new Paint();
                paint.setColor(Color.RED);
                canvas.drawRect(0, 0, 40, 40, paint);
                paint.setColor(Color.BLUE);
                canvas.drawRect(40, 0, 80, 40, paint);
                try (var out = new FileOutputStream(source)) {
                    original.compress(Bitmap.CompressFormat.JPEG, 100, out);
                }
                original.recycle();
                var exif = new ExifInterface(source);
                exif.setAttribute(ExifInterface.TAG_ORIENTATION, Integer.toString(orientation));
                exif.saveAttributes();
                prepared = PhotoPreparer.prepare(context, Uri.fromFile(source));
                Bitmap result = BitmapFactory.decodeFile(prepared.getPath());
                if (orientation == ExifInterface.ORIENTATION_ROTATE_90) {
                    assertEquals(40, result.getWidth());
                    assertEquals(80, result.getHeight());
                    assertTrue(Color.red(result.getPixel(20, 10)) > 200);
                    assertTrue(Color.blue(result.getPixel(20, 70)) > 200);
                } else {
                    assertEquals(80, result.getWidth());
                    assertTrue(Color.blue(result.getPixel(10, 20)) > 200);
                    assertTrue(Color.red(result.getPixel(70, 20)) > 200);
                }
                result.recycle();
            } finally {
                source.delete();
                if (prepared != null) prepared.delete();
            }
        }
    }
}
