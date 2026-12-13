package com.instinct.videorecorder;

/**
 * Hands one of our own files to another app through the share sheet, without putting it in the
 * gallery first. The photo or recording stays inside this app; the app he picks gets a one-file
 * read grant for exactly as long as it takes to copy it.
 *
 * Only files this app registered can be opened: the URI carries a token, not a path, so a URI
 * cannot be bent into reading something else.
 */
public class ShareProvider extends android.content.ContentProvider {
    public static final String AUTHORITY = "com.instinct.videorecorder.share";
    private static final java.util.HashMap<java.lang.String, java.lang.String[]> FILES = new java.util.HashMap<>();
    private static int counter = 0;

    public static android.net.Uri uriFor(java.io.File file, java.lang.String mime) {
        java.lang.String token;
        synchronized (FILES) {
            counter++;
            token = java.lang.Integer.toHexString(counter) + java.lang.Long.toHexString(android.os.SystemClock.elapsedRealtime());
            FILES.put(token, new java.lang.String[]{file.getAbsolutePath(), mime});
        }
        return android.net.Uri.parse("content://" + AUTHORITY + "/" + token);
    }

    private static java.lang.String[] lookup(android.net.Uri uri) {
        if (uri == null || uri.getLastPathSegment() == null) {
            return null;
        }
        synchronized (FILES) {
            return FILES.get(uri.getLastPathSegment());
        }
    }

    @Override // android.content.ContentProvider
    public boolean onCreate() {
        return true;
    }

    @Override // android.content.ContentProvider
    public android.database.Cursor query(android.net.Uri uri, java.lang.String[] strArr, java.lang.String str, java.lang.String[] strArr2, java.lang.String str2) {
        return null;
    }

    @Override // android.content.ContentProvider
    public java.lang.String getType(android.net.Uri uri) {
        java.lang.String[] entry = lookup(uri);
        return entry == null ? "application/octet-stream" : entry[1];
    }

    @Override // android.content.ContentProvider
    public android.net.Uri insert(android.net.Uri uri, android.content.ContentValues contentValues) {
        return null;
    }

    @Override // android.content.ContentProvider
    public int delete(android.net.Uri uri, java.lang.String str, java.lang.String[] strArr) {
        return 0;
    }

    @Override // android.content.ContentProvider
    public int update(android.net.Uri uri, android.content.ContentValues contentValues, java.lang.String str, java.lang.String[] strArr) {
        return 0;
    }

    @Override // android.content.ContentProvider
    public android.os.ParcelFileDescriptor openFile(android.net.Uri uri, java.lang.String mode) throws java.io.FileNotFoundException {
        java.lang.String[] entry = lookup(uri);
        if (entry == null) {
            throw new java.io.FileNotFoundException("unknown share " + uri);
        }
        return android.os.ParcelFileDescriptor.open(new java.io.File(entry[0]), android.os.ParcelFileDescriptor.MODE_READ_ONLY);
    }
}
