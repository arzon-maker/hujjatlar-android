package uz.hujjatlar.app;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Receives files sent to the app with "Open with" (ACTION_VIEW) or "Share" (ACTION_SEND),
 * copies them into the app cache and hands the path to the web page.
 */
@CapacitorPlugin(name = "FileIntent")
public class FileIntentPlugin extends Plugin {

    @Override
    public void load() {
        Intent intent = getActivity().getIntent();
        if (intent != null) process(intent);
    }

    @Override
    protected void handleOnNewIntent(Intent intent) {
        super.handleOnNewIntent(intent);
        process(intent);
    }

    private void process(Intent intent) {
        String action = intent.getAction();
        Uri uri = null;
        if (Intent.ACTION_VIEW.equals(action)) {
            uri = intent.getData();
        } else if (Intent.ACTION_SEND.equals(action)) {
            uri = intent.getParcelableExtra(Intent.EXTRA_STREAM);
        }
        if (uri == null) return;
        // Consume the intent so it is not handled again after a restart
        intent.setAction(null);
        intent.setData(null);
        final Uri src = uri;
        new Thread(() -> {
            JSObject file = copyToCache(src);
            if (file == null) return;
            // retainUntilConsumed: on a cold start the page may not be listening yet
            notifyListeners("fileOpened", file, true);
        }).start();
    }

    private JSObject copyToCache(Uri uri) {
        String name = displayName(uri);
        File dir = new File(getContext().getCacheDir(), "opened");
        if (!dir.exists()) dir.mkdirs();
        File[] old = dir.listFiles();
        if (old != null) for (File f : old) f.delete();
        File out = new File(dir, name);
        try (InputStream in = getContext().getContentResolver().openInputStream(uri);
             OutputStream os = new FileOutputStream(out)) {
            if (in == null) return null;
            byte[] buf = new byte[65536];
            int n;
            while ((n = in.read(buf)) > 0) os.write(buf, 0, n);
        } catch (Exception e) {
            JSObject err = new JSObject();
            err.put("error", String.valueOf(e.getMessage()));
            err.put("name", name);
            return err;
        }
        JSObject file = new JSObject();
        file.put("name", name);
        file.put("path", out.getAbsolutePath());
        file.put("size", out.length());
        return file;
    }

    private String displayName(Uri uri) {
        String name = null;
        if ("content".equals(uri.getScheme())) {
            try (Cursor c = getContext().getContentResolver().query(uri, new String[] { OpenableColumns.DISPLAY_NAME }, null, null, null)) {
                if (c != null && c.moveToFirst()) name = c.getString(0);
            } catch (Exception ignored) {}
        }
        if (name == null) name = uri.getLastPathSegment();
        if (name == null || name.isEmpty()) name = "hujjat";
        name = name.replaceAll("[\\\\/:*?\"<>|]", "_");
        // Add an extension from the MIME type when the name has none
        if (!name.contains(".")) {
            String type = getContext().getContentResolver().getType(uri);
            if (type != null) {
                if (type.contains("pdf")) name += ".pdf";
                else if (type.contains("wordprocessingml")) name += ".docx";
                else if (type.contains("spreadsheetml")) name += ".xlsx";
                else if (type.contains("ms-excel")) name += ".xls";
                else if (type.contains("csv")) name += ".csv";
            }
        }
        return name;
    }
}
