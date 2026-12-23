package com.antiskuf.app;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.net.Uri;
import java.io.*;
import java.security.MessageDigest;

/** Only the known Antiskuf packages are queried. Nothing is sent off this device. */
final class InstalledVersion {
    static final String ORIGINAL = "com.antiskuf.app.personal.migration";
    static final String[] PACKAGES = {
        ORIGINAL, "com.antiskuf.app.personal", "com.antiskuf.app.personal.v0311",
        "com.antiskuf.app.personal.v031auto", "com.antiskuf.app.personal.v031media", "com.antiskuf.app.personal.v031"
    };

    static PackageInfo original(Context c) {
        for (String id : new String[]{ORIGINAL,"com.antiskuf.app.personal"}) {
            if (id.equals(c.getPackageName())) continue;
            try {
                PackageInfo info=c.getPackageManager().getPackageInfo(id,0);
                if ("0.30.3".equals(info.versionName)) return info;
            } catch (android.content.pm.PackageManager.NameNotFoundException | SecurityException ignored) {}
        }
        return null;
    }

    private static File archive(Context c) {
        PackageInfo info=original(c);
        if (info==null || info.applicationInfo==null) return null;
        ApplicationInfo app=info.applicationInfo;
        if (app.publicSourceDir==null || (app.splitSourceDirs!=null && app.splitSourceDirs.length>0)) return null;
        File file=new File(app.publicSourceDir);
        return file.isFile() && file.canRead() ? file : null;
    }

    static boolean canSave(Context c) { return archive(c)!=null; }

    // Only called after the user picks a destination with ACTION_CREATE_DOCUMENT.
    static void save(Context c, Uri destination) throws Exception {
        File apk=archive(c);
        if (apk==null) throw new IOException();
        byte[] buffer=new byte[65536];
        MessageDigest expected=MessageDigest.getInstance("SHA-256");
        long count=0;
        try (InputStream in=new FileInputStream(apk);
             OutputStream out=c.getContentResolver().openOutputStream(destination,"w")) {
            if (out==null) throw new IOException();
            for(int n;(n=in.read(buffer))!=-1;){
                out.write(buffer,0,n);
                count+=n;
                expected.update(buffer,0,n);
            }
        }
        if (count==0 || count!=apk.length()) throw new IOException();
        MessageDigest actual=MessageDigest.getInstance("SHA-256");
        try (InputStream in=c.getContentResolver().openInputStream(destination)) {
            if (in==null) throw new IOException();
            for(int n;(n=in.read(buffer))!=-1;) actual.update(buffer,0,n);
        }
        if (!MessageDigest.isEqual(expected.digest(),actual.digest())) throw new IOException();
    }
}
