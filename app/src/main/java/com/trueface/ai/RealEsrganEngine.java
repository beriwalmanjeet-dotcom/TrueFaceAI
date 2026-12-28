package com.trueface.ai;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;

import com.microsoft.onnxruntime.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.FloatBuffer;
import java.util.Collections;

public class RealEsrganEngine {

    private static OrtEnvironment env;
    private static OrtSession session;

    public static Bitmap enhance(Context context, Bitmap source)
            throws Exception {

        if (session == null) {
            env = OrtEnvironment.getEnvironment();

            File modelFile = new File(
                context.getFilesDir(),
                "realesrgan_x4plus.onnx"
            );

            if (!modelFile.exists()) {
                try (InputStream in = context.getAssets().open(
                        "models/realesrgan_x4plus.onnx");
                     FileOutputStream out =
                        new FileOutputStream(modelFile)) {

                    byte[] buffer = new byte[8192];
                    int count;

                    while ((count = in.read(buffer)) != -1) {
                        out.write(buffer, 0, count);
                    }
                }
            }

            OrtSession.SessionOptions options =
                new OrtSession.SessionOptions();

            options.setIntraOpNumThreads(2);
            session = env.createSession(
                modelFile.getAbsolutePath(), options
            );
            options.close();
        }

        int width = source.getWidth();
        int height = source.getHeight();

        if (width > 512 || height > 512) {
            float scale = Math.min(
                512f / width,
                512f / height
            );

            source = Bitmap.createScaledBitmap(
                source,
                Math.max(1, (int)(width * scale)),
                Math.max(1, (int)(height * scale)),
                true
            );
        }

        width = source.getWidth();
        height = source.getHeight();

        int outputWidth = width * 4;
        int outputHeight = height * 4;

        Bitmap result = Bitmap.createBitmap(
            outputWidth,
            outputHeight,
            Bitmap.Config.ARGB_8888
        );

        int tile = 128;
        int[] inputPixels = new int[tile * tile];

        for (int top = 0; top < height; top += tile) {
            for (int left = 0; left < width; left += tile) {

                int validW = Math.min(tile, width - left);
                int validH = Math.min(tile, height - top);

                source.getPixels(
                    inputPixels, 0, tile,
                    left, top, validW, validH
                );

                float[] input = new float[3 * tile * tile];

                for (int y = 0; y < tile; y++) {
                    int sy = Math.min(y, validH - 1);

                    for (int x = 0; x < tile; x++) {
                        int sx = Math.min(x, validW - 1);
                        int color = inputPixels[sy * tile + sx];

                        int index = y * tile + x;

                        input[index] =
                            Color.red(color) / 255f;

                        input[tile * tile + index] =
                            Color.green(color) / 255f;

                        input[2 * tile * tile + index] =
                            Color.blue(color) / 255f;
                    }
                }

                long[] shape = {1, 3, tile, tile};

                try (OnnxTensor tensor = OnnxTensor.createTensor(
                        env, FloatBuffer.wrap(input), shape);
                     OrtSession.Result output = session.run(
                        Collections.singletonMap("input", tensor))) {

                    float[][][][] data =
                        (float[][][][]) output.get(0).getValue();

                    for (int y = 0; y < validH * 4; y++) {
                        for (int x = 0; x < validW * 4; x++) {

                            int r = clamp(data[0][0][y][x] * 255);
                            int g = clamp(data[0][1][y][x] * 255);
                            int b = clamp(data[0][2][y][x] * 255);

                            result.setPixel(
                                left * 4 + x,
                                top * 4 + y,
                                Color.rgb(r, g, b)
                            );
                        }
                    }
                }
            }
        }

        return result;
    }

    private static int clamp(float value) {
        return Math.max(0, Math.min(255, Math.round(value)));
    }
}
