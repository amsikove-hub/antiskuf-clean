package com.antiskuf.app;

import org.json.JSONObject;
import java.io.*;
import java.net.URI;
import javax.net.ssl.HttpsURLConnection;
import java.nio.charset.StandardCharsets;

final class OnlineAssistant {
    private OnlineAssistant(){}
    static boolean validEndpoint(String value){
        try {
            URI u=new URI(value.trim());
            return "https".equalsIgnoreCase(u.getScheme()) && u.getHost()!=null &&
                   u.getUserInfo()==null && u.getFragment()==null && u.getQuery()==null;
        } catch(Exception e){return false;}
    }
    static String ask(String endpoint,String accessToken,String question) throws Exception {
        if(!validEndpoint(endpoint)||question==null||question.trim().isEmpty()||question.length()>2000)
            throw new IOException("Некорректный запрос");
        if(accessToken==null||accessToken.isEmpty()||accessToken.indexOf('\n')>=0||accessToken.indexOf('\r')>=0)
            throw new IOException("Не настроен доступ");
        HttpsURLConnection c=(HttpsURLConnection)new URI(endpoint.trim()).toURL().openConnection();
        try {
            c.setInstanceFollowRedirects(false);
            c.setConnectTimeout(12000);
            c.setReadTimeout(45000);
            c.setRequestMethod("POST");
            c.setDoOutput(true);
            c.setRequestProperty("Content-Type","application/json; charset=utf-8");
            c.setRequestProperty("Accept","application/json");
            c.setRequestProperty("Authorization","Bearer "+accessToken);
            byte[] data=new JSONObject().put("question",question).toString().getBytes(StandardCharsets.UTF_8);
            c.setFixedLengthStreamingMode(data.length);
            try(OutputStream out=c.getOutputStream()){out.write(data);}
            if(c.getResponseCode()!=200)throw new IOException("Сервис не ответил");
            ByteArrayOutputStream buf=new ByteArrayOutputStream();
            try(InputStream in=c.getInputStream()){
                byte[] chunk=new byte[4096];int n;
                while((n=in.read(chunk))!=-1){if(buf.size()+n>65536)throw new IOException("Ответ слишком большой");buf.write(chunk,0,n);}
            }
            String answer=new JSONObject(buf.toString("UTF-8")).optString("answer","").trim();
            if(answer.isEmpty()||answer.length()>10000)throw new IOException("Некорректный ответ");
            return answer;
        }finally{c.disconnect();}
    }
}
