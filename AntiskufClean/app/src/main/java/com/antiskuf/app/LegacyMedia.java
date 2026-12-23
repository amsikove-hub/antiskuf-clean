package com.antiskuf.app;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.AssetManager;
import java.io.*;
import java.security.MessageDigest;

final class LegacyMedia {
    private static volatile Resources source;
    private static final String[] MEDIA={"personal","frames","smooth","original_smooth","approved_motion","photo_motion","verified_motion","motion","timing","food"};
    private static File saved(Context c){return new File(c.getFilesDir(),c.getSharedPreferences("media",0).getString("dir","migrated_media"));}
    static synchronized String copy(Context c, android.net.Uri uri) throws Exception {
        File stage=java.nio.file.Files.createTempDirectory(c.getFilesDir().toPath(),"pack").toFile();
        boolean saved=false;
        try(InputStream in=c.getContentResolver().openInputStream(uri)){
            String report=MediaCopy.extract(in,stage);
            for(File dir:stage.listFiles())validate(dir);
            if(!new File(stage,"personal/approved_hero.jpg").isFile())throw new IOException();
            if(!c.getSharedPreferences("media",0).edit().putString("dir",stage.getName()).putString("report",report).commit())throw new IOException();

            saved=true;
            return report;
        }finally{if(!saved)discard(stage);}
    }
    private static void discard(File file){
        if(file.isDirectory())for(File child:file.listFiles())discard(child);
        file.delete();
    }
    private static void validate(File file)throws IOException{
        if(file.isDirectory()){for(File child:file.listFiles())validate(child);return;}
        if(file.getName().endsWith(".txt")){if(file.length()>65536)throw new IOException();return;}
        android.graphics.BitmapFactory.Options o=new android.graphics.BitmapFactory.Options();
        o.inJustDecodeBounds=true;
        android.graphics.BitmapFactory.decodeFile(file.getPath(),o);
        if(o.outWidth<=0||o.outHeight<=0||(long)o.outWidth*o.outHeight>24000000)throw new IOException();
    }
    static String connect(Context context) {
        source=null;
        if(new File(saved(context),"personal/approved_hero.jpg").isFile())
            return context.getSharedPreferences("media",0).getString("report","Медиатека сохранена в новом приложении");
        for (String id : new String[]{"com.antiskuf.app.personal.migration", "com.antiskuf.app.personal"}) {
            if(id.equals(context.getPackageName()))continue;
            try {
                Resources resources = context.getPackageManager().getResourcesForApplication(id);
                try (InputStream hero = resources.getAssets().open("personal/approved_hero.jpg")) {
                    source = resources;
                    return "Фото и упражнения подключены из " + id;
                }
            } catch (Exception ignored) {}
        }
        return "Медиатека прежней версии не найдена";
    }
    static InputStream open(Context context, String path) throws IOException {
        // New approved assets must never be shadowed by old media.
        if(path.startsWith("verified_motion/")||path.startsWith("approved_motion/")||path.startsWith("photo_motion/")){try{return context.getAssets().open(path);}catch(IOException missing){}}
        if(!path.contains("..")&&!path.startsWith("/")){
            File local=new File(saved(context),path);
            if(local.isFile())return new FileInputStream(local);
        }
        Resources old = source;
        if (old != null) {
            try { return old.getAssets().open(path); }
            catch (IOException ignored) {}
        }
        return context.getAssets().open(path);
    }
    private static void removeTemp(File f){
        File[] children=f.listFiles();if(children!=null)for(File child:children)removeTemp(child);
        f.delete();
    }
    static synchronized int copyFromInstalled(Context context) throws Exception {
        File destination=saved(context);
        if(new File(destination,"personal/approved_hero.jpg").isFile())return -1;
        if(destination.exists())throw new IOException("Существующая папка не изменена");
        if(source==null)connect(context);
        Resources old=source;
        if(old==null)throw new IOException("Старая версия не найдена");
        File temp=new File(context.getFilesDir(),"migrated_media_tmp_"+java.util.UUID.randomUUID());
        if(!temp.mkdir())throw new IOException("Не удалось создать временную папку");
        long[] bytes={0};int[] count={0};
        try{
            for(String folder:MEDIA)copy(old.getAssets(),folder,temp,bytes,count);
            if(!new File(temp,"personal/approved_hero.jpg").isFile()||count[0]<400)
                throw new IOException("Медиатека неполная");
            if(!temp.renameTo(destination))throw new IOException("Не удалось завершить копирование");
            return count[0];
        }finally{if(temp.exists())removeTemp(temp);}
    }
    private static void copy(AssetManager assets,String path,File root,long[] bytes,int[] count) throws Exception{
        if(Thread.currentThread().isInterrupted())throw new InterruptedIOException();
        String[] children=assets.list(path);
        if(children!=null&&children.length>0){
            for(String name:children){
                if(!name.matches("[a-zA-Z0-9_.-]+")||name.equals(".")||name.equals(".."))throw new IOException("Invalid asset");
                copy(assets,path+"/"+name,root,bytes,count);
            }
            return;
        }
        InputStream input;
        try{input=assets.open(path);}catch(FileNotFoundException e){for(String dir:MEDIA)if(dir.equals(path))return;throw e;}
        File target=new File(root,path);
        if(!target.getCanonicalPath().startsWith(root.getCanonicalPath()+File.separator))throw new IOException("Invalid path");
        File parent=target.getParentFile();
        if(!parent.isDirectory()&&!parent.mkdirs())throw new IOException("mkdir");
        MessageDigest expected=MessageDigest.getInstance("SHA-256"),actual=MessageDigest.getInstance("SHA-256");
        try(InputStream in=input;FileOutputStream out=new FileOutputStream(target)){
            byte[] buffer=new byte[32768];int n;
            while((n=in.read(buffer))!=-1){if(Thread.currentThread().isInterrupted())throw new InterruptedIOException();bytes[0]+=n;if(bytes[0]>512L*1024*1024)throw new IOException("Media limit");expected.update(buffer,0,n);out.write(buffer,0,n);}
            out.getFD().sync();
        }
        try(InputStream in=new FileInputStream(target)){byte[] buffer=new byte[32768];int n;while((n=in.read(buffer))!=-1)actual.update(buffer,0,n);}
        if(!MessageDigest.isEqual(expected.digest(),actual.digest()))throw new IOException("Checksum mismatch");
        if(++count[0]>10000)throw new IOException("File limit");
    }
}
