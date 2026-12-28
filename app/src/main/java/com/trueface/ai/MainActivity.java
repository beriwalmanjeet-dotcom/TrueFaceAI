package com.trueface.ai;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.provider.MediaStore;
import android.content.ContentValues;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.io.InputStream;
import java.io.OutputStream;

public class MainActivity extends Activity {

    ImageView photo;
    TextView placeholder, resolutionLabel;
    Bitmap bitmap;
    String resolution = "HD";
    LinearLayout resolutionRow;

    int navy = Color.rgb(29, 55, 91);
    int blue = Color.rgb(64, 119, 190);
    int background = Color.rgb(244, 247, 252);

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18), dp(22), dp(18), dp(25));
        page.setBackgroundColor(background);
        scroll.addView(page);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setOrientation(LinearLayout.HORIZONTAL);

        TextView logo = new TextView(this);
        logo.setText("✦");
        logo.setTextSize(30);
        logo.setTextColor(blue);
        header.addView(logo);

        LinearLayout heading = new LinearLayout(this);
        heading.setOrientation(LinearLayout.VERTICAL);
        heading.setPadding(dp(10), 0, 0, 0);

        TextView title = new TextView(this);
        title.setText("TrueFace AI");
        title.setTextSize(27);
        title.setTextColor(navy);
        title.setTypeface(null, 1);
        heading.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("NATURAL PHOTO ENHANCER");
        subtitle.setTextSize(10);
        subtitle.setTextColor(0xFF718096);
        heading.addView(subtitle);

        header.addView(heading);
        page.addView(header);

        TextView intro = new TextView(this);
        intro.setText("अपनी फोटो को नया और बेहतर रूप दें");
        intro.setTextSize(15);
        intro.setTextColor(0xFF64748B);
        intro.setPadding(0, dp(17), 0, dp(13));
        page.addView(intro);

        LinearLayout previewCard = new LinearLayout(this);
        previewCard.setOrientation(LinearLayout.VERTICAL);
        previewCard.setPadding(dp(8), dp(8), dp(8), dp(8));
        previewCard.setBackground(cardBackground(Color.WHITE, 22));
        previewCard.setElevation(dp(3));

        FrameLayout frame = new FrameLayout(this);
        frame.setBackground(cardBackground(0xFFE7EDF6, 16));

        photo = new ImageView(this);
        photo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        frame.addView(photo, new FrameLayout.LayoutParams(-1, -1));

        placeholder = new TextView(this);
        placeholder.setText("✧\n\nअपनी फोटो यहाँ चुनें\n\nHD फोटो बनाने के लिए शुरुआत करें");
        placeholder.setTextSize(16);
        placeholder.setTextColor(0xFF75869C);
        placeholder.setGravity(Gravity.CENTER);
        frame.addView(placeholder, new FrameLayout.LayoutParams(-1, -1));

        previewCard.addView(frame, new LinearLayout.LayoutParams(-1, dp(330)));
        page.addView(previewCard);

        TextView chooseTitle = sectionTitle("फोटो जोड़ें");
        page.addView(chooseTitle);

        LinearLayout imports = new LinearLayout(this);
        imports.setOrientation(LinearLayout.HORIZONTAL);
        imports.setGravity(Gravity.CENTER);
        imports.setPadding(0, dp(5), 0, 0);

        Button gallery = makeButton("▣  गैलरी", true);
        gallery.setOnClickListener(v -> openGallery());
        imports.addView(gallery, new LinearLayout.LayoutParams(0, dp(52), 1));

        Button camera = makeButton("◎  कैमरा", false);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0, dp(52), 1);
        cp.setMargins(dp(10), 0, 0, 0);
        camera.setOnClickListener(v -> openCamera());
        imports.addView(camera, cp);
        page.addView(imports);

        page.addView(sectionTitle("आउटपुट क्वालिटी"));

        resolutionRow = new LinearLayout(this);
        resolutionRow.setOrientation(LinearLayout.HORIZONTAL);
        resolutionRow.setGravity(Gravity.CENTER);
        addResolution("HD");
        addResolution("2K");
        addResolution("4K");
        addResolution("8K");
        page.addView(resolutionRow);

        TextView note = new TextView(this);
        note.setText("चुनी गई क्वालिटी में फोटो तैयार करने का विकल्प");
        note.setTextColor(0xFF8491A3);
        note.setTextSize(11);
        note.setPadding(0, dp(7), 0, 0);
        page.addView(note);

        Button enhance = makeButton("✦   AI ENHANCE", true);
        enhance.setTextSize(17);
        enhance.setBackground(cardBackground(blue, 16));
        enhance.setTextColor(Color.WHITE);
        enhance.setOnClickListener(v -> {
            if (bitmap == null) {
                showMessage("पहले गैलरी से फोटो चुनें");
                return;
            }

            Bitmap inputBitmap = bitmap;
            enhance.setEnabled(false);
            showMessage("AI फोटो प्रोसेसिंग शुरू हो रही है...");

            new Thread(() -> {
                try {
                    Bitmap enhancedBitmap =
                        RealEsrganEngine.enhance(this, inputBitmap);

                    runOnUiThread(() -> {
                        bitmap = enhancedBitmap;
                        photo.setImageBitmap(enhancedBitmap);
                        enhance.setEnabled(true);
                        showMessage("AI Enhancement पूरा हुआ");
                    });

                } catch (Exception e) {
                    runOnUiThread(() -> {
                        enhance.setEnabled(true);
                        showMessage("AI Error: " + e.getMessage());
                    });
                }
            }).start();
        });

        LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(-1, dp(58));
        ep.setMargins(0, dp(19), 0, dp(10));
        page.addView(enhance, ep);

        TextView toolsTitle = sectionTitle("बेसिक एडिटिंग");
        page.addView(toolsTitle);

        LinearLayout tools = new LinearLayout(this);
        tools.setOrientation(LinearLayout.HORIZONTAL);

        Button rotate = makeButton("↻  Rotate", false);
        rotate.setOnClickListener(v -> rotatePhoto());
        tools.addView(rotate, new LinearLayout.LayoutParams(0, dp(48), 1));

        Button save = makeButton("↓  Save Photo", false);
        save.setOnClickListener(v -> savePhoto());
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(0, dp(48), 1);
        sp.setMargins(dp(9), 0, 0, 0);
        tools.addView(save, sp);
        page.addView(tools);

        TextView footer = new TextView(this);
        footer.setText("TRUEFACE AI  •  Natural results, your original identity");
        footer.setTextColor(0xFF96A1B1);
        footer.setTextSize(10);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(23), 0, dp(5));
        page.addView(footer);

        setContentView(scroll);
    }

    void addResolution(String value) {
        Button b = makeButton(value, value.equals(resolution));
        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(0, dp(45), 1);
        p.setMargins(dp(3), dp(7), dp(3), 0);
        b.setOnClickListener(v -> {
            resolution = value;
            resolutionRow.removeAllViews();
            addResolution("HD");
            addResolution("2K");
            addResolution("4K");
            addResolution("8K");
        });
        resolutionRow.addView(b, p);
    }

    Button makeButton(String text, boolean primary) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(14);
        b.setAllCaps(false);
        b.setTypeface(null, 1);
        b.setTextColor(primary ? Color.WHITE : navy);
        b.setBackground(cardBackground(
            primary ? blue : Color.WHITE, 14));
        b.setElevation(dp(2));
        return b;
    }

    TextView sectionTitle(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(16);
        t.setTypeface(null, 1);
        t.setTextColor(navy);
        t.setPadding(0, dp(20), 0, dp(5));
        return t;
    }

    GradientDrawable cardBackground(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    int dp(int value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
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
            showMessage("कैमरा उपलब्ध नहीं है");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null) return;

        try {
            if (requestCode == 101 && data.getData() != null) {
                InputStream in = getContentResolver()
                    .openInputStream(data.getData());
                bitmap = BitmapFactory.decodeStream(in);
                if (in != null) in.close();
            } else if (requestCode == 102 && data.getExtras() != null) {
                bitmap = (Bitmap)data.getExtras().get("data");
            }

            if (bitmap != null) {
                photo.setImageBitmap(bitmap);
                placeholder.setVisibility(View.GONE);
            }
        } catch (Exception e) {
            showMessage("फोटो खोलने में समस्या हुई");
        }
    }

    void rotatePhoto() {
        if (bitmap == null) {
            showMessage("पहले फोटो चुनें");
            return;
        }
        Matrix m = new Matrix();
        m.postRotate(90);
        bitmap = Bitmap.createBitmap(bitmap, 0, 0,
            bitmap.getWidth(), bitmap.getHeight(), m, true);
        photo.setImageBitmap(bitmap);
    }

    void savePhoto() {
        if (bitmap == null) {
            showMessage("पहले फोटो चुनें");
            return;
        }
        try {
            ContentValues values = new ContentValues();
            values.put(MediaStore.Images.Media.DISPLAY_NAME,
                "TrueFace_" + System.currentTimeMillis() + ".jpg");
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
            values.put(MediaStore.Images.Media.RELATIVE_PATH,
                "Pictures/TrueFaceAI");

            Uri uri = getContentResolver().insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
            if (uri == null) throw new Exception("Save failed");

            OutputStream out = getContentResolver().openOutputStream(uri);
            if (out == null) throw new Exception("Output unavailable");
            bitmap.compress(Bitmap.CompressFormat.JPEG, 98, out);
            out.close();
            showMessage("फोटो गैलरी में सेव हो गई");
        } catch (Exception e) {
            showMessage("फोटो सेव नहीं हो पाई");
        }
    }

    void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
