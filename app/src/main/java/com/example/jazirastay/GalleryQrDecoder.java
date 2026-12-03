package com.example.jazirastay;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.net.Uri;
import android.provider.MediaStore;
import android.util.Log;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.RGBLuminanceSource;
import com.google.zxing.Result;
import com.google.zxing.common.GlobalHistogramBinarizer;
import com.google.zxing.common.HybridBinarizer;

// Utilitaire pour décoder robustement un QR code depuis une image de la galerie
public class GalleryQrDecoder {

    private static final String TAG = "GalleryQrDecoder";

    public static String decodeQrFromUri(Context context, Uri uri) {
        try {
            Bitmap bitmap = MediaStore.Images.Media.getBitmap(context.getContentResolver(), uri);
            return decodeQrFromBitmap(bitmap);
        } catch (Exception e) {
            Log.e(TAG, "Erreur lecture image galerie", e);
            return null;
        }
    }

    public static String decodeQrFromBitmap(Bitmap bitmap) {
        if (bitmap == null) return null;
        int[] rotations = {0, 90, 180, 270};
        for (int angle : rotations) {
            Bitmap rotated = (angle == 0) ? bitmap : rotateBitmap(bitmap, angle);
            String result = decodeDirect(rotated);
            if (result != null) {
                return result;
            }
        }
        return null;
    }

    private static Bitmap rotateBitmap(Bitmap source, float angle) {
        Matrix matrix = new Matrix();
        matrix.postRotate(angle);
        return Bitmap.createBitmap(source, 0, 0, source.getWidth(), source.getHeight(), matrix, true);
    }

    private static String decodeDirect(Bitmap bitmap) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int[] pixels = new int[width * height];
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height);

        RGBLuminanceSource source = new RGBLuminanceSource(width, height, pixels);

        // Tentative 1 : HybridBinarizer
        try {
            BinaryBitmap binaryBitmap = new BinaryBitmap(new HybridBinarizer(source));
            MultiFormatReader reader = new MultiFormatReader();
            Result res = reader.decode(binaryBitmap);
            if (res != null) return res.getText();
        } catch (Exception ignored) {}

        // Tentative 2 : GlobalHistogramBinarizer
        try {
            BinaryBitmap binaryBitmap = new BinaryBitmap(new GlobalHistogramBinarizer(source));
            MultiFormatReader reader = new MultiFormatReader();
            Result res = reader.decode(binaryBitmap);
            if (res != null) return res.getText();
        } catch (Exception ignored) {}

        return null;
    }
}
