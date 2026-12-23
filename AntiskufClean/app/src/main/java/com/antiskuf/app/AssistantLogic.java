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
  return nearestIntent(q);
 }
 // Character trigrams tolerate recognition errors and Russian inflections.
 private static final String[][] EXAMPLES={
  {"что мне потренировать","подбери мне занятие","чем заняться в зале","составь мне расписание занятий"},
  {"сколько ждать между подходами","какую паузу сделать","когда начинать следующий подход","сколько времени передохнуть"},
  {"как мои успехи","что я сделал за неделю","покажи мои достижения","сколько раз я занимался"},
  {"что мне поесть","как записать еду","покажи рацион","сколько нужно пить"},
  {"покажи как правильно двигаться","как избежать ошибок","объясни движение","разбери мои ошибки"}
 };
 private static java.util.Set<String> grams(String text){
  java.util.Set<String> result=new java.util.HashSet<>();
  String padded=" "+text+" ";
  for(int i=2;i<padded.length();i++)result.add(padded.substring(i-2,i+1));
  return result;
 }
 private static int nearestIntent(String query){
  if(query.length()<7||query.length()>250)return UNKNOWN;
  java.util.Set<String> input=grams(query);
  double best=0,second=0;
  int label=UNKNOWN;
  for(int i=0;i<EXAMPLES.length;i++){
   double score=0;
   for(String phrase:EXAMPLES[i]){
    java.util.Set<String> example=grams(phrase);
    int size=example.size();
    example.retainAll(input);
    score=Math.max(score,2.0*example.size()/(size+input.size()));
   }
   if(score>best){second=best;best=score;label=PLAN+i;}
   else second=Math.max(second,score);
  }
  return best>=.62 && best-second>=.12?label:UNKNOWN;
 }
 static String alias(String q){
  if(has(q,"подтяг"))return "Подтягивания";if(has(q,"брусь"))return "Брусья";if(has(q,"отжима"))return "Отжимания";if(has(q,"присед"))return "Приседания";if(has(q,"выпад"))return "Выпады назад";if(has(q,"ягодичн")&&has(q,"мост"))return "Ягодичный мост";if(has(q,"планк"))return "Планка";if(has(q,"лыж"))return "Лыжи";if(has(q,"бег","бежать"))return "Бег";return "";
 }
}
