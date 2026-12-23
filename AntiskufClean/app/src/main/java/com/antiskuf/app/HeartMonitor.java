package com.antiskuf.app;

import android.Manifest;
import android.app.Activity;
import android.bluetooth.*;
import android.bluetooth.le.*;
import android.content.pm.PackageManager;
import android.os.*;
import java.util.*;

/** Foreground BLE Heart Rate Service client; never synthesizes pulse data. */
final class HeartMonitor {
    static final int REQUEST=81;
    private static final UUID SERVICE=UUID.fromString("0000180d-0000-1000-8000-00805f9b34fb");
    private static final UUID MEASURE=UUID.fromString("00002a37-0000-1000-8000-00805f9b34fb");
    private static final UUID CCCD=UUID.fromString("00002902-0000-1000-8000-00805f9b34fb");
    private final Activity activity;
    private final Runnable changed;
    private final Handler main=new Handler(Looper.getMainLooper());
    private final BluetoothAdapter adapter;
    private final Map<String,BluetoothDevice> found=new LinkedHashMap<>();
    private BluetoothLeScanner scanner;
    private BluetoothGatt gatt;
    private boolean scanning=false, closed=false, ready=false;
    private int bpm=-1;
    private String state="Датчик не подключён";
    private final Runnable expire=() -> {bpm=-1;if(ready)state="Нет свежих показаний пульса";notifyUi();};
    private final Runnable scanTimeout=() -> {stopScan(); setState(found.isEmpty()?"Датчики не найдены. Проверь Bluetooth и режим передачи пульса.":"Выбери найденный датчик.");};
    private final Runnable connectTimeout=() -> {disconnect(); setState("Не удалось подключиться вовремя. Повтори поиск.");};
    HeartMonitor(Activity a,Runnable changed) {
        activity=a; this.changed=changed;
        BluetoothManager manager=(BluetoothManager)a.getSystemService(Activity.BLUETOOTH_SERVICE);
        adapter=manager==null?null:manager.getAdapter();
    }
    private void notifyUi(){if(!closed) changed.run();}
    private void setState(String s){state=s;notifyUi();}
    String status(){return state;}
    boolean hasPulse(){return bpm>0;}
    int pulseValue(){return bpm;}
    boolean hasConnection(){return ready;}
    String pulseText(){return bpm<0?"— уд/мин":bpm+" уд/мин";}
    List<BluetoothDevice> devices(){return new ArrayList<>(found.values());}
    String label(BluetoothDevice d){try {String n=d.getName(); return (n==null?"Датчик Bluetooth":n)+" · "+d.getAddress();}catch(SecurityException e){return "Датчик Bluetooth";}}
    private String[] permissions(){return Build.VERSION.SDK_INT>=31?new String[]{Manifest.permission.BLUETOOTH_SCAN,Manifest.permission.BLUETOOTH_CONNECT}:new String[]{Manifest.permission.ACCESS_FINE_LOCATION};}
    private boolean permitted(){for(String p:permissions()) if(activity.checkSelfPermission(p)!=PackageManager.PERMISSION_GRANTED) return false; return true;}
    private boolean wantPaired;
    void paired(){
        if(closed)return;
        wantPaired=true;
        if(!permitted()){activity.requestPermissions(permissions(),REQUEST);return;}
        stopScan();found.clear();
        try{
            if(adapter==null||!adapter.isEnabled()){setState("Включи Bluetooth и повтори поиск.");return;}
            for(BluetoothDevice d:adapter.getBondedDevices()){
                if(d.getType()==BluetoothDevice.DEVICE_TYPE_LE||d.getType()==BluetoothDevice.DEVICE_TYPE_DUAL)
                    found.put(d.getAddress(),d);
            }
            setState(found.isEmpty()?"Нет сопряжённых BLE-устройств. Включи трансляцию пульса и нажми «Найти пульсометр».":"Выбери свои часы или нагрудный датчик. Проверим передачу пульса при подключении.");
        }catch(RuntimeException e){setState("Нет доступа к сопряжённым устройствам. Проверь разрешения Bluetooth.");}
    }
    void afterPermission(){if(permitted()){if(wantPaired)paired();else scan();}else setState("Разрешение Bluetooth (или геолокации на Android 11 и ниже) не предоставлено.");}
    void scan(){
        wantPaired=false;
        if(closed)return;
        if(!permitted()){activity.requestPermissions(permissions(),REQUEST);return;}
        if(adapter==null){setState("Bluetooth недоступен на этом устройстве.");return;}
        try {
            if(!adapter.isEnabled()){setState("Включи Bluetooth в настройках телефона и повтори поиск.");return;}
            stopScan(); found.clear(); scanner=adapter.getBluetoothLeScanner();
            if(scanner==null){setState("Поиск датчиков Bluetooth недоступен.");return;}
            ScanFilter filter=new ScanFilter.Builder().setServiceUuid(new ParcelUuid(SERVICE)).build();
            ScanSettings settings=new ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build();
            scanning=true; scanner.startScan(Collections.singletonList(filter),settings,scanCallback);
            setState("Ищем совместимые датчики…"); main.postDelayed(scanTimeout,15000);
        } catch(RuntimeException e){stopScan();setState("Не удалось начать поиск по Bluetooth. Проверь разрешения и настройки.");}
    }
    private final ScanCallback scanCallback=new ScanCallback(){
        @Override public void onScanResult(int type,ScanResult result){main.post(() -> {if(!scanning||closed||result==null)return; BluetoothDevice d=result.getDevice(); if(d!=null && !found.containsKey(d.getAddress())){found.put(d.getAddress(),d);notifyUi();}});}
        @Override public void onScanFailed(int code){main.post(() -> {if(!scanning||closed)return;stopScan();setState("Ошибка поиска Bluetooth: "+code);});}
    };
    void stopScan(){main.removeCallbacks(scanTimeout); if(scanning && scanner!=null)try{scanner.stopScan(scanCallback);}catch(RuntimeException ignored){} scanning=false; scanner=null;}
    void connect(BluetoothDevice device){
        if(closed||!permitted()){setState("Нужны разрешения Bluetooth.");return;}
        disconnect();
        try {gatt=device.connectGatt(activity,false,callback,BluetoothDevice.TRANSPORT_LE); if(gatt==null){setState("Не удалось открыть соединение.");return;}setState("Подключение: "+label(device));main.postDelayed(connectTimeout,20000);}
        catch(RuntimeException e){setState("Ошибка подключения Bluetooth.");}
    }
    private boolean active(BluetoothGatt source){return !closed && gatt==source;}
    private void fail(BluetoothGatt source,String message){if(!active(source))return;disconnect();setState(message);}
    private final BluetoothGattCallback callback=new BluetoothGattCallback(){
        @Override public void onConnectionStateChange(BluetoothGatt g,int status,int newState){main.post(() -> {
            if(!active(g))return;
            if(status!=BluetoothGatt.GATT_SUCCESS||newState==BluetoothProfile.STATE_DISCONNECTED){fail(g,"Датчик отключён (код "+status+").");return;}
            if(newState==BluetoothProfile.STATE_CONNECTED){setState("Датчик подключён. Проверяем передачу пульса…");try{if(!g.discoverServices()) fail(g,"Не удалось обнаружить службы датчика.");}catch(RuntimeException e){fail(g,"Нет доступа к службам датчика.");}}
        });}
        @Override public void onServicesDiscovered(BluetoothGatt g,int status){main.post(() -> {
            if(!active(g))return;
            if(status!=BluetoothGatt.GATT_SUCCESS){fail(g,"Ошибка чтения служб датчика.");return;}
            try {
                BluetoothGattService service=g.getService(SERVICE); BluetoothGattCharacteristic c=service==null?null:service.getCharacteristic(MEASURE);
                BluetoothGattDescriptor d=c==null?null:c.getDescriptor(CCCD);
                if(c==null||d==null||(c.getProperties()&(BluetoothGattCharacteristic.PROPERTY_NOTIFY|BluetoothGattCharacteristic.PROPERTY_INDICATE))==0||!g.setCharacteristicNotification(c,true)){fail(g,"Датчик не поддерживает стандартную передачу пульса.");return;}
                byte[] enable=(c.getProperties()&BluetoothGattCharacteristic.PROPERTY_NOTIFY)!=0?BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE:BluetoothGattDescriptor.ENABLE_INDICATION_VALUE;
                boolean ok;
                if(Build.VERSION.SDK_INT>=33) ok=g.writeDescriptor(d,enable)==BluetoothStatusCodes.SUCCESS;
                else {d.setValue(enable);ok=g.writeDescriptor(d);}
                if(!ok)fail(g,"Не удалось включить передачу пульса.");
            }catch(RuntimeException e){fail(g,"Ошибка настройки передачи пульса.");}
        });}
        @Override public void onDescriptorWrite(BluetoothGatt g,BluetoothGattDescriptor d,int status){main.post(() -> {if(!active(g)||!CCCD.equals(d.getUuid()))return; if(status!=BluetoothGatt.GATT_SUCCESS){fail(g,"Датчик отклонил передачу пульса.");return;}main.removeCallbacks(connectTimeout);ready=true;setState("Подключён. Ожидание показаний пульса.");});}
        @Override public void onCharacteristicChanged(BluetoothGatt g,BluetoothGattCharacteristic c){if(Build.VERSION.SDK_INT<33){byte[] v=c.getValue();receive(g,c,v==null?null:v.clone());}}
        @Override public void onCharacteristicChanged(BluetoothGatt g,BluetoothGattCharacteristic c,byte[] value){receive(g,c,value==null?null:value.clone());}
    };
    private void receive(BluetoothGatt g,BluetoothGattCharacteristic c,byte[] value){
        if(!MEASURE.equals(c.getUuid()))return;
        int pulse=RunMetrics.decodePulse(value);
        boolean contactMissing=pulse==-2;
        main.post(() -> {if(!active(g))return; ready=true; bpm=contactMissing||pulse<20||pulse>250?-1:pulse;state=contactMissing?"Нет контакта датчика с кожей":bpm<0?"Некорректное показание пульса":"Датчик подключён"; main.removeCallbacks(expire);main.postDelayed(expire,12000);notifyUi();});
    }
    void disconnect(){stopScan();main.removeCallbacks(connectTimeout);main.removeCallbacks(expire);BluetoothGatt previous=gatt;gatt=null;ready=false;bpm=-1;if(previous!=null){try{previous.disconnect();}catch(RuntimeException ignored){}try{previous.close();}catch(RuntimeException ignored){}}setState("Датчик не подключён");}
    void close(){closed=true;disconnect();main.removeCallbacksAndMessages(null);}
}
