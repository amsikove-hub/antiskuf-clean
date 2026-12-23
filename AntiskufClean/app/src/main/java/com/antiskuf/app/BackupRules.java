package com.antiskuf.app;
final class BackupRules {
 static int kind(String k){
  if(k==null||k.length()>100)return 0;
  if(k.matches("history|custom_circuit|vo2_value|vo2_source|vo2_history|coach_calendar_start|profile_(weight|height|age|bodyfat|lean|muscle)|nut_(kcal|protein|fat|carb)_\\d{4}-\\d{2}-\\d{2}|meals_\\d{4}-\\d{2}-\\d{2}|weight_\\d{4}-\\d{2}-\\d{2}"))return 1;
  if(k.matches("lab_hrmax|workout_count|default_rest|cadence|vo2_age|vo2_sex|nutrition_goal|menu_variant|coach_(age|pull|dip|push|equipment|time|goal)|profile_(sex|activity|goal|kcal|protein|fat|carb|maintenance|rest)|(kcal|protein|fat|carb|water)_\\d{4}-\\d{2}-\\d{2}|recovery_\\d{4}-\\d{2}-\\d{2}_(sleep|fatigue|sore|pulse)"))return 2;
  if(k.matches("assistant_auto_voice|sound|vibration|event_vibration|rest_bell|guide_voice|street_map_v12|plan_\\d{4}-\\d{2}-\\d{2}_[0-4]|habit[0-5]_\\d{4}-\\d{2}-\\d{2}|recovery_\\d{4}-\\d{2}-\\d{2}_symptom|shopping_\\d{4}-\\d{2}-\\d{2}_-?\\d+_\\d+_\\d+"))return 3;
  if(k.equals("last_duration"))return 4;return 0;
 }
 static boolean accept(String key,Object value){int kind=kind(key);if(kind==1)return value instanceof String&&((String)value).length()<=28*1024*1024;if(kind==3)return value instanceof Boolean;if(kind==2||kind==4){if(!(value instanceof Number))return false;double v=((Number)value).doubleValue();if(!Double.isFinite(v)||v!=Math.floor(v)||v<0)return false;if(kind==4)return v<=Long.MAX_VALUE;if(v>Integer.MAX_VALUE)return false;
  if(key.equals("lab_hrmax"))return v>=100&&v<=240;if(key.equals("default_rest"))return v>=10&&v<=900;if(key.equals("vo2_sex")||key.equals("profile_sex"))return v<=1;if(key.equals("profile_activity")||key.equals("profile_goal"))return v<=3;if(key.equals("coach_equipment")||key.equals("coach_time")||key.equals("coach_goal"))return v<=2;if(key.endsWith("_fatigue")||key.endsWith("_sore"))return v<=2;if(key.endsWith("_sleep"))return v<=24;if(key.startsWith("water_"))return v<=30000;return true;}return false;}
}
