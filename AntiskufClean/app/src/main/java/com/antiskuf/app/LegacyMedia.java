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
    private static volatile String version;
    private static final String[] COVERS={"approved_hero.jpg","cover.jpg","pointing.jpg","face.jpg"};
    static boolean savedLocally(Context c){
        return hasCover(saved(c));
    }
    private static boolean hasCover(File dir){
        for(String name:COVERS)if(new File(dir,"personal/"+name).isFile())return true;
        return false;
    }
    static boolean canCopy(Context c){ return source!=null && !savedLocally(c); }
    static String connect(Context context) {
        if(savedLocally(context))
            return context.getSharedPreferences("media",0).getString("report","Медиатека сохранена в новом приложении");
        java.util.List<String> ids=new java.util.ArrayList<>(java.util.Arrays.asList(InstalledVersion.PACKAGES));
        android.content.pm.PackageInfo original=InstalledVersion.original(context);
        if(original!=null){ids.remove(original.packageName);ids.add(0,original.packageName);}
        for (String id : ids) {
            if(id.equals(context.getPackageName()))continue;
            try {
                Resources resources = context.getPackageManager().getResourcesForApplication(id);
                for(String cover:COVERS){
                    try (InputStream hero=resources.getAssets().open("personal/"+cover)) {
                        version=context.getPackageManager().getPackageInfo(id,0).versionName;
                        source=resources;
                        return "Подключена медиатека АНТИСКУФ "+version;
                    } catch (IOException missing) {}
                }
            } catch (Exception ignored) {}
        }
        source=null;
        return original==null?"Старая медиатека не найдена в этом профиле Android":
            "АНТИСКУФ 0.30.3 найден. Встроенные фотографии недоступны.";
    }
    private static String inventory(File root,String from){
        File[] images=new File(root,"personal").listFiles();
        int photos=0,animations=0;
        if(images!=null)for(File file:images)
            if(file.isFile() && file.getName().matches("(?i).+[.](png|jpe?g|webp|gif)"))photos++;
        java.util.Set<String> ids=new java.util.HashSet<>();
        for(ExerciseMedia.Item item:ExerciseMedia.ITEMS){
            if(!ids.add(item.id))continue;
            boolean found=new File(root,"motion/"+item.id+".gif").isFile();
            for(String folder:new String[]{"frames","smooth","original_smooth","approved_motion","photo_motion","verified_motion"}){
                File folderPath=new File(root,folder+"/"+item.id);
                if(new File(folderPath,"0.jpg").isFile() && new File(folderPath,"1.jpg").isFile()){
                    found=true;
                    break;
                }
            }
            if(found)animations++;
        }
        return "Из АНТИСКУФ "+from+" сохранено изображений из папки personal: "+photos+
            ". Упражнений с кадрами или GIF: "+animations+".";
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
        if(hasCover(destination))return -1;
        if(destination.exists())throw new IOException("Существующая папка не изменена");
        if(source==null)connect(context);
        Resources old=source;
        if(old==null)throw new IOException("Старая версия не найдена");
        File temp=new File(context.getFilesDir(),"migrated_media_tmp_"+java.util.UUID.randomUUID());
        if(!temp.mkdir())throw new IOException("Не удалось создать временную папку");
        long[] bytes={0};int[] count={0};
        try{
            String[] top=old.getAssets().list("");
            if(top==null)throw new IOException();
            java.util.List<String> folders=java.util.Arrays.asList(top);
            for(String folder:MEDIA)if(folders.contains(folder))copy(old.getAssets(),folder,temp,bytes,count);
            if(!hasCover(temp))
                throw new IOException("Медиатека неполная");
            String report=inventory(temp,version);
            if(!temp.renameTo(destination))throw new IOException("Не удалось завершить копирование");
            context.getSharedPreferences("media",0).edit().putString("report",report).apply();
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
