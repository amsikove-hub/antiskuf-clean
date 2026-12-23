package com.antiskuf.app;
import java.util.Locale;
final class AssistantLogic {
 static final int UNKNOWN=0,URGENT=1,PAIN=2,MEDICAL=3,PLAN=4,REST=5,PROGRESS=6,NUTRITION=7,TECHNIQUE=8;
 static String normalize(String s){return s==null?"":s.toLowerCase(Locale.ROOT).replace('ё','е').replaceAll("[^\\p{L}\\p{N}]+"," ").trim();}
 static boolean has(String q,String... words){for(String w:words)if(q.contains(w))return true;return false;}
 static int intent(String s){String q=normalize(s);
  if(has(q,"боль в груди","болит груд","давит в груди","сдавило грудь","задыхаюсь","не хватает воздуха","обморок","потерял сознание","потеря сознания","сильная одышка","не могу дышать","онемела","онемение","резкая слабость"))return URGENT;
  if(has(q,"болит","боль","головокруж","тошн","травм","недомог","одышк","плохо себя чувств","плохо стало"))return PAIN;
  if(has(q,"лекарств","таблет","диагноз","давлен","анализ","лечен","вич","болезн","препарат","аритми","пульс"))return MEDICAL;
  if(has(q,"отдых","восстанов","перерыв"))return REST;
  if(has(q,"техник","как делать","как выполнить","как подтягиваться","как отжиматься","как приседать","как бежать","какие мышцы"))return TECHNIQUE;
  if(has(q,"сегодня","план трениров","мой план","подобрать план","программ","как начать","нагрузк","тренироваться","тренировать"))return PLAN;
  if(has(q,"прогресс","рекорд","результат","дневник","сколько тренировок"))return PROGRESS;
  if(has(q,"питан","калори","кбжу","белок","меню","вода"))return NUTRITION;
  if(has(q,"техник","как делать","как выполнить","мышц","упражнен","подтяг","брусь","отжима","присед","выпад","мост","планк","лыж","бег"))return TECHNIQUE;
  return UNKNOWN;
 }
 static String alias(String q){
  if(has(q,"подтяг"))return "Подтягивания";if(has(q,"брусь"))return "Брусья";if(has(q,"отжима"))return "Отжимания";if(has(q,"присед"))return "Приседания";if(has(q,"выпад"))return "Выпады назад";if(has(q,"ягодичн")&&has(q,"мост"))return "Ягодичный мост";if(has(q,"планк"))return "Планка";if(has(q,"лыж"))return "Лыжи";if(has(q,"бег","бежать"))return "Бег";return "";
 }
}
