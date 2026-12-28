package com.trueface.ai;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.net.Uri;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.io.InputStream;
import java.io.OutputStream;
import android.content.ContentValues;

public class MainActivity extends Activity {

    ImageView photo;
    Bitmap bitmap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(22, 25, 22, 20);
        page.setBackgroundColor(0xFFF4F7FC);

        TextView heading = new TextView(this);
        heading.setText("TrueFace AI");
        heading.setTextSize(28);
        heading.setTextColor(0xFF18345B);
        heading.setGravity(Gravity.CENTER);
        heading.setTypeface(null, 1);
        page.addView(heading);

        TextView sub = new TextView(this);
        sub.setText("Natural Photo Enhancer • 4K Studio");
        sub.setTextSize(14);
        sub.setTextColor(0xFF718096);
        sub.setGravity(Gravity.CENTER);
        page.addView(sub);

        photo = new ImageView(this);
        photo.setBackgroundColor(0xFFE3EAF4);
        photo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams imageParams =
            new LinearLayout.LayoutParams(-1, 0, 1);
        imageParams.setMargins(0, 22, 0, 20);
        page.addView(photo, imageParams);

        addButton(page, "गैलरी से फोटो चुनें", v -> openGallery());
        addButton(page, "कैमरा खोलें", v -> openCamera());
        addButton(page, "फोटो 90° घुमाएँ", v -> rotatePhoto());
        addButton(page, "फोटो गैलरी में सेव करें", v -> savePhoto());
        addButton(page, "AI Enhance", v ->
            Toast.makeText(this,
                "AI Enhancement अगले चरण में जोड़ा जाएगा।",
                Toast.LENGTH_LONG).show());

        setContentView(page);
    }

    void addButton(LinearLayout page, String name, View.OnClickListener action) {
        Button b = new Button(this);
        b.setText(name);
        b.setTextColor(0xFF18345B);
        b.setOnClickListener(action);
        page.addView(b, new LinearLayout.LayoutParams(-1, -2));
    }

    void openGallery() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.setType("image/*");
        i.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(i, 101);
    }

    void openCamera() {
        Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (i.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(i, 102);
        } else {
            Toast.makeText(this, "कैमरा उपलब्ध नहीं है", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null) return;

        try {
            if (requestCode == 101 && data.getData() != null) {
                Uri uri = data.getData();
                InputStream in = getContentResolver().openInputStream(uri);
                bitmap = BitmapFactory.decodeStream(in);
                if (in != null) in.close();
            } else if (requestCode == 102 && data.getExtras() != null) {
                bitmap = (Bitmap) data.getExtras().get("data");
            }

            if (bitmap != null) photo.setImageBitmap(bitmap);
        } catch (Exception e) {
            Toast.makeText(this, "फोटो खोलने में समस्या हुई", Toast.LENGTH_SHORT).show();
        }
    }

    void rotatePhoto() {
        if (bitmap == null) {
            showNoPhoto();
            return;
        }
        Matrix matrix = new Matrix();
        matrix.postRotate(90);
        bitmap = Bitmap.createBitmap(bitmap, 0, 0,
            bitmap.getWidth(), bitmap.getHeight(), matrix, true);
        photo.setImageBitmap(bitmap);
    }

    void savePhoto() {
        if (bitmap == null) {
            showNoPhoto();
            return;
        }

        try {
            ContentValues values = new ContentValues();
            values.put(MediaStore.Images.Media.DISPLAY_NAME,
                "TrueFace_" + System.currentTimeMillis() + ".jpg");
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
            values.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/TrueFaceAI");

            Uri uri = getContentResolver().insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);

            if (uri == null) throw new Exception("Save failed");

            OutputStream out = getContentResolver().openOutputStream(uri);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out);
            if (out != null) out.close();

            Toast.makeText(this, "फोटो गैलरी में सेव हो गई", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "फोटो सेव नहीं हो पाई", Toast.LENGTH_SHORT).show();
        }
    }

    void showNoPhoto() {
        Toast.makeText(this, "पहले कोई फोटो चुनें", Toast.LENGTH_SHORT).show();
    }
}
