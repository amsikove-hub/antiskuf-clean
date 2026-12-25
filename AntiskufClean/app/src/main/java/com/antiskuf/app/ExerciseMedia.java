package com.antiskuf.app;
import android.content.Context;
import android.graphics.*;
import android.view.View;
import android.os.SystemClock;
import java.io.InputStream;
final class ExerciseMedia {
 static final class Item {final String id,name,category,main,extra,good,bad;Item(String i,String n,String c,String m,String e,String g,String b){id=i;name=n;category=c;main=m;extra=e;good=g;bad=b;}}
 static Item item(String i,String n,String c,String m,String e,String g,String b){return new Item(i,n,c,m,e,g,b);}
 static final String P="Широчайшие мышцы спины, сгибатели локтевого сустава", Q="Средняя и нижняя трапеция, предплечья, корпус", D="Грудные, трицепс, передние дельты", E="Мышцы лопаток и корпус", L="Квадрицепсы, ягодичные", M="Задняя поверхность бедра, икры, корпус", A="Прямая мышца живота, сгибатели бедра", B="Косые мышцы, стабилизаторы плеч";
 static final Item[] ITEMS={
 item("pull","Подтягивания","Турник",P,Q,"Хват примерно на ширине плеч. Тяни локти вниз без рывков, опускайся плавно.","Раскачка, рывок шеей, боль в плечах."),
 item("wide","Подтягивания широким хватом","Турник",P,Q,"Возьмись чуть шире плеч и двигайся в комфортной амплитуде.","Чрезмерно широкий хват, рывки."),
 item("narrow","Подтягивания узким хватом","Турник",P,Q,"Расположи кисти ближе друг к другу и контролируй положение плеч.","Сводить кисти до дискомфорта."),
 item("chin","Подтягивания обратным хватом","Турник","Бицепс, широчайшие",Q,"Ладони к себе, локти вниз.","Заламывать кисти, раскачиваться."),
 item("neutral","Подтягивания нейтральным хватом","Турник",P,Q,"Используй параллельные рукоятки.","Выворачивать плечи, рывки."),
 item("australian","Австралийские подтягивания","Турник","Широчайшие, ромбовидные, средняя трапеция, бицепс","Задние дельты, предплечья, корпус","Пятки на полу, корпус ровный, тяни грудь к низкой перекладине.","Провисание таза, вытягивание шеи."),
 item("scapular","Лопаточные подтягивания","Турник","Нижняя трапеция, широчайшие","Ромбовидные, предплечья","В активном висе плавно опускай лопатки, локти прямые.","Сгибать локти, дёргать плечами."),
 item("assistedpull","Подтягивания с резиной","Турник",P,Q,"Надёжно закрепи подходящую резину, двигайся медленно.","Соскок резины, неконтролируемый возврат."),
 item("negative","Негативные подтягивания","Турник",P,Q,"С опоры займи верхнюю позицию, опускайся 3–5 секунд.","Прыгать без контроля, падать вниз."),
 item("archer","Лучниковые подтягивания","Турник",P,Q,"Продвинутый вариант. Смещай корпус к одной руке с контролем.","Рывок, болезненное растяжение плеча."),
 item("weightedpull","Подтягивания с весом","Турник",P,Q,"Добавляй небольшой дополнительный вес только после уверенного освоения базовых подтягиваний.","Слишком большой вес, раскачка."),
 item("dip","Брусья","Брусья",D,E,"Устойчивый упор, опускайся до комфортной глубины.","Провал плеч, рывок, чрезмерная глубина."),
 item("dipchest","Брусья с акцентом на грудь","Брусья","Грудные, трицепс","Передние дельты, корпус","Небольшой наклон вперёд, контролируй плечи.","Чрезмерный наклон и глубокий провал."),
 item("diptri","Брусья с акцентом на трицепс","Брусья","Трицепс, грудные","Передние дельты, корпус","Держи корпус ближе к вертикали.","Разводить локти резко, прогибаться."),
 item("dipband","Брусья с резиной","Брусья",D,E,"Используй надёжную резину для помощи.","Неустойчивое крепление, рывки."),
 item("dipweight","Брусья с дополнительным весом","Брусья",D,E,"Увеличивай вес постепенно после освоения базы.","Избыточный вес, боль, провал плеч."),
 item("dipslow","Медленные брусья","Брусья",D,E,"Опускайся медленно, поднимайся контролируемо.","Потеря контроля в нижней точке."),
 item("dippause","Брусья с паузой","Брусья",D,E,"Короткая пауза в комфортной нижней точке.","Пассивно висеть на плечах."),
 item("kneeraise","Подъём коленей на брусьях","Брусья",A,B,"Устойчивый упор, плавно подними колени, слегка подкручивая таз.","Раскачка, провисание плеч."),
 item("legraise","Подъём прямых ног на брусьях","Брусья",A,B,"Поднимай ноги без рывков, в доступной амплитуде.","Сильный прогиб поясницы."),
 item("lsit","Уголок на брусьях","Брусья",A,B,"Удерживай ноги на доступной высоте, не задерживая дыхание.","Задержка дыхания, боль в плечах."),
 item("push","Отжимания","Отжимания",D,E,"Корпус ровный, ладони устойчивы, локти под комфортным углом.","Провал поясницы, чрезмерно разведённые локти."),
 item("wallpush","Отжимания от стены","Отжимания",D,E,"Ладони на стене, корпус ровный.","Провал корпуса."),
 item("inclinepush","Отжимания от опоры","Отжимания",D,E,"Используй устойчивую высокую опору.","Неустойчивая поверхность."),
 item("closepush","Узкие отжимания","Отжимания","Трицепс, грудные",E,"Кисти ближе, локти не выворачивай.","Боль в кистях, провал таза."),
 item("kneepush","Отжимания с колен","Отжимания",D,E,"Сохраняй прямую линию тела от головы до колен.","Излишнее сгибание в тазобедренных суставах."),
 item("squat","Приседания","Ноги",L,M,"Стопы устойчивы, колени направлены в сторону носков.","Колени внутрь, отрыв пяток."),
 item("chair","Приседания к стулу","Ноги",L,M,"Коснись устойчивого стула и поднимись.","Падение на стул, отрыв пяток."),
 item("lunge","Выпады назад","Ноги",L,M,"Сделай шаг назад, сохраняя равновесие. Вернись в исходное положение, затем смени ногу. Считай повторения на обе ноги.","Завал колена внутрь."),
 item("plank","Планка","Корпус","Прямая и поперечная мышцы живота","Ягодичные мышцы, плечи, косые мышцы живота","Держи корпус ровным, дыши.","Провал поясницы, задержка дыхания."),
 item("bridge","Ягодичный мост","Корпус","Ягодичные, задняя поверхность бедра","Корпус","Подними таз до нейтрального положения.","Переразгибание поясницы."),
 item("highknees","Высокое поднимание бедра","Беговые","Сгибатели бедра, квадрицепсы","Икры, ягодичные, корпус","Делай лёгкие короткие шаги, поднимай колено, не отклоняя корпус назад. 15–20 с, затем отдых.","Сильный прогиб поясницы, жёсткое приземление."),
 item("buttkicks","Захлёст голени","Беговые","Задняя поверхность бедра, икры","Ягодичные, корпус","Мягко веди пятки к ягодицам, сохраняя корпус вертикально. 15–20 с.","Выбрасывать колено далеко вперёд, прогибаться."),
 item("quickfeet","Частые мелкие шаги","Беговые","Икры, мышцы стопы, квадрицепсы","Корпус, ягодичные","Короткие лёгкие шаги под корпусом. 15–20 с.","Прыгать высоко, напрягать плечи."),
 item("run","Бег","Кардио","Ягодичные, квадрицепсы, икроножные, задняя поверхность бедра","Корпус, мышцы стопы, плечевой пояс","Мягкая опора близко под корпусом. Каденс — шаги в минуту; универсального идеального числа нет. Начни с лёгкого темпа.","Чрезмерно длинный шаг, зажатые плечи. Не меняй постановку стопы насильно."),
 item("ankling","Перекаты стопы","Беговые","Икры, мышцы стопы","Передняя большеберцовая мышца, мышцы корпуса","Мягкие короткие перекаты с контролем голеностопа.","Жёсткая опора, болезненные прыжки."),
 item("skip","Беговой скип A","Беговые","Сгибатели бедра, икры","Ягодичные, квадрицепсы, корпус","Невысокий подскок с контролируемым подъёмом колена. 15–20 с.","Потеря баланса, высокие ударные прыжки."),
 item("calfraise","Подъёмы на носки","Беговые","Икроножная и камбаловидная мышцы","Мышцы стопы","Держись за опору, плавно поднимай и опускай пятки. 8–12 повторений.","Рывок, провал голеностопа."),
 item("walk","Ходьба","Кардио",L,"Икры, передняя большеберцовая мышца, мышцы корпуса","Естественный шаг, расслабленные плечи.","Слишком длинный шаг через дискомфорт."),
 item("bike","Велосипед","Кардио",L,"Задняя поверхность бедра, икры, корпус","Настрой высоту седла, педалируй плавно.","Слишком высокое сопротивление, боль в коленях."),
 item("ski","Лыжи","Кардио","Ягодичные, квадрицепсы, широчайшие, трицепс","Икры, плечи, корпус","Для классического хода переноси вес на опорную лыжу, толкайся согласованно.","Потеря равновесия, чрезмерный темп."),
 item("skate","Коньковый ход","Лыжные","Ягодичные, квадрицепсы, приводящие и отводящие мышцы бедра","Корпус, широчайшие, трицепс","На ровной трассе отталкивайся внутренним ребром лыжи в сторону, переноси вес на скользящую лыжу. Подбирай ритм работы палками в соответствии с освоенной техникой.","Оставлять вес между лыжами, чрезмерно разводить лыжи, толкаться без равновесия."),
 item("ski_balance","Скольжение без палок","Лыжные","Ягодичные, квадрицепсы, мышцы голени","Корпус, стабилизаторы таза","На безопасном ровном участке мягко переноси вес с лыжи на лыжу, сохраняй равновесие.","Резко переносить вес, выбирать крутой склон."),
 item("ski_poles","Одновременное отталкивание палками","Лыжные","Широчайшие, трицепс, мышцы корпуса","Плечи, ягодичные, мышцы ног","Согласуй движение корпуса и рук, плавно возвращайся к вертикали.","Тянуть только руками, чрезмерно прогибать поясницу."),
 item("ski_warmup","Лыжная разминка","Лыжные","Ноги, плечи, корпус","Мышцы голени и спины","5–10 минут лёгкого хода, мягкие движения плеч и голеностопов.","Начинать с высокой интенсивности на холоде."),
 item("declinepush","Отжимания с ногами на опоре","Отжимания","Грудные, передние дельты, трицепс","Корпус","Используй невысокую устойчивую опору, держи корпус ровным и контролируй глубину движения.","Провисание поясницы, слишком высокая опора."),
 item("widepush","Отжимания широким хватом","Отжимания","Грудные, трицепс","Передние дельты, корпус","Ладони немного шире плеч, локти не разводи до прямого угла.","Чрезмерно широкий хват и болезненная глубина."),
 item("pausepush","Отжимания с паузой","Отжимания","Грудные, трицепс, передние дельты","Корпус","Плавно опустись, задержись на секунду в комфортной нижней точке, поднимись.","Падать вниз, задерживать дыхание."),
 item("slowpush","Медленные отжимания","Отжимания","Грудные, трицепс","Корпус","Опускайся 3 секунды, поднимайся без рывка. Уменьши количество повторений.","Терять положение таза от усталости."),
 item("pikepush","Отжимания уголком","Отжимания","Дельты, трицепс","Грудные, корпус","Подними таз, направляй голову между ладонями и двигайся в небольшой контролируемой амплитуде.","Ударять головой о пол, терпеть боль в плечах."),
 item("shouldertap","Планка с касанием плеч","Корпус","Мышцы живота, стабилизаторы плеч","Ягодичные","Расставь стопы шире для устойчивости, поочерёдно касайся противоположного плеча, удерживая таз неподвижным.","Раскачивать таз и задерживать дыхание."),
 item("ski_brake","Торможение плугом","Лыжные","Квадрицепсы, приводящие мышцы","Голень, корпус","На ровной учебной площадке и под контролем инструктора сближай носки, разводи пятки, мягко дави на внутренние рёбра.","Скрещивать лыжи, учиться на крутом склоне."),
 item("ski_herringbone","Подъём ёлочкой","Лыжные","Квадрицепсы, ягодичные, мышцы голени","Корпус, руки","На пологом подъёме разведи носки лыж наружу и делай короткие шаги на внутренних рёбрах.","Скрещивать задние концы лыж, выбирать слишком крутой склон."),
 item("ski_step","Поворот переступанием","Лыжные","Ягодичные, мышцы бедра","Корпус","Поворачивай небольшими шагами на ровной площадке и малой скорости.","Резко переставлять лыжи на скорости."),
 item("ski_one","Скольжение на одной лыже","Лыжные","Ягодичные, стабилизаторы таза","Голень, корпус","На ровной площадке с опорой попробуй короткий перенос веса над одной лыжей.","Долго удерживать баланс через усталость."),
 item("ski_legs","Имитация конькового отталкивания","Лыжные","Ягодичные, квадрицепсы","Корпус","Без лыж переноси вес в сторону и слегка сгибай опорное колено, избегая прыжков.","Колено заваливается внутрь."),
 item("ski_diagonal","Попеременный двухшажный ход","Лыжные","Ягодичные, квадрицепсы, широчайшие","Трицепс, корпус","В классической лыжне противоположные рука и нога работают согласованно, переноси вес на опорную лыжу.","Одновременная работа руки и ноги с одной стороны, толчок без переноса веса."),
 item("run_march","Марш с высоким бедром","Беговые","Сгибатели бедра, квадрицепсы","Корпус","Медленно поднимай бедро, держи корпус прямо и согласуй движения противоположных руки и ноги.","Откидываться назад, поднимать бедро через боль."),
 item("run_arms","Работа рук бегуна","Беговые","Плечи, верх спины","Корпус","Расслабь плечи, руки движутся вперёд и назад без жёсткой фиксации угла.","Сжимать кулаки, пересекать руками корпус."),
 item("run_balance","Баланс на одной ноге","Беговые","Ягодичные, стопа, голень","Корпус","У опоры удерживай равновесие 10–20 секунд, затем смени ногу.","Закрывать глаза без безопасной опоры."),
 item("run_side","Приставной шаг","Беговые","Отводящие мышцы бедра, ягодичные","Квадрицепсы, корпус","Небольшие шаги в сторону на ровной площадке, колени мягкие.","Скрещивать ноги, двигаться рывками."),
 item("swim","Плавание","Кардио","Широчайшие, плечи, грудные","Корпус, ягодичные, ноги","В безопасном бассейне держи ровное дыхание и комфортный темп.","Задержка дыхания, тренировка в одиночку при плохом самочувствии."),
 item("box","Бокс","Кардио","Плечи, трицепс, мышцы корпуса, ноги","Грудные, ягодичные, спина","Бой с тенью: устойчивые ноги, контролируемые удары, руки возвращаются в защитное положение.","Переразгибание локтя, удары через боль."),
 item("snow","Сноуборд","Кардио",L,"Корпус, икры, стабилизаторы таза","Согнутые колени, плавный перенос веса, шлем.","Жёсткие колени, скорость, не соответствующая уровню подготовки."),
 item("recovery","Восстановление","Кардио","Зависит от движения: ноги, плечи, спина","Корпус","Лёгкая ходьба и безболезненная подвижность.","Форсировать растяжку через боль."),
 item("fitness","Фитнес","Кардио","Ноги, грудные, спина","Корпус, плечи","Чередуй посильные упражнения и отдых.","Тренироваться до отказа без подготовки."),
 item("gympress","Жим гантелей лёжа","Зал","Грудные, трицепс","Передние дельты","Лопатки устойчивы на скамье, стопы на полу. Опускай гантели подконтрольно, выдыхай при жиме.","Рывок, болезненная глубина, чрезмерный прогиб."),
 item("gymrow","Тяга горизонтального блока","Зал","Широчайшие, ромбовидные","Бицепс, задние дельты","Сиди устойчиво, тяни локти назад, плавно возвращай рукоять. Выдох при тяге.","Раскачка корпуса, округление спины."),
 item("gympulldown","Тяга верхнего блока","Зал","Широчайшие, бицепс","Средняя трапеция, задние дельты","Тяни рукоять перед собой к верхней части груди, плечи не поднимай к ушам.","Тяга за голову, рывок и сильное отклонение назад."),
 item("gymlegpress","Жим ногами в тренажёре","Зал","Квадрицепсы, ягодичные","Задняя поверхность бедра","Настрой сиденье, стопы устойчивы, сгибай ноги в комфортной амплитуде.","Отрыв таза, колени внутрь, резкое разгибание."),
 item("gymgoblet","Приседание с гантелью","Зал","Квадрицепсы, ягодичные","Корпус, задняя поверхность бедра","Держи лёгкую гантель близко к груди, опускайся плавно, выдыхай при подъёме.","Потеря баланса, отрыв пяток."),
 item("gymrdl","Румынская тяга с гантелями","Зал","Ягодичные, задняя поверхность бедра","Мышцы спины, предплечья","Мягкие колени, отведи таз назад, гантели близко к ногам. Начни с лёгкого веса.","Округление спины, попытка достать пол любой ценой."),
 item("gymshoulder","Жим гантелей сидя","Зал","Дельты, трицепс","Верх грудных, корпус","Сядь с опорой спины, жми вверх в комфортной амплитуде, выдыхай.","Чрезмерный прогиб, рывок, боль в плечах."),
 item("gymcurl","Сгибание рук с гантелями","Зал","Бицепс","Предплечья","Локти рядом с корпусом, поднимай вес плавно, выдох при сгибании.","Раскачка и рывок спиной."),
 item("gymtriceps","Разгибание рук на блоке","Зал","Трицепс","Предплечья, корпус","Локти у корпуса, разгибай руки без раскачки.","Движение плечами, слишком большой вес."),
 item("gymcalf","Подъём на носки в тренажёре","Зал","Икроножная и камбаловидная мышцы","Мышцы стопы","Поднимай пятки плавно, опускайся до комфортной амплитуды.","Пружинить на нижней точке."),
 item("gymraise","Разведение гантелей в стороны","Зал","Средние дельты","Верх трапеции","Слегка согни локти, поднимай лёгкие гантели до комфортного уровня плеч.","Рывок и подъём плеч к ушам."),
 item("bars","Турники и брусья","Кардио",P+"; "+D,E,"Разминка и контролируемые подходы.","Рывки и работа через боль.")
 };
 static Item find(String n){for(Item x:ITEMS)if(x.name.equals(n))return x;return null;}
 static final class Player extends View{
 private static final java.util.concurrent.ExecutorService DECODER=java.util.concurrent.Executors.newFixedThreadPool(2);
 private final String id;private java.util.ArrayList<Bitmap> frames=new java.util.ArrayList<>();private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG|Paint.DITHER_FLAG);private final RectF targetRect=new RectF();
 private Movie movie;private FrameTiming timing;private long last;private double elapsed;private boolean playing=true,slow=false,smooth=false,canSmooth=false,sourceFrames=false,loading=false,loaded=false;
 private int generation;private java.util.concurrent.Future<?> pending;private final String smoothFolder;private DenseFrames dense;private final boolean muscleAvailable;private boolean showMuscles=true;
 private final Paint guidePaint=new Paint(Paint.ANTI_ALIAS_FLAG);
 private com.google.mlkit.vision.pose.PoseDetector poseDetector;
 private float[][] poseFrames;
 private boolean guides=false,poseBusy=false;
 private int poseEpoch,poseNext;
 private static final int[][] LINKS={{11,13},{13,15},{12,14},{14,16},{11,23},{12,24},{23,25},{25,27},{24,26},{26,28}};
 void toggleGuides(){guides=!guides;if(guides)scanPose();invalidate();}
 private void resetPose(){
  poseEpoch++;poseFrames=null;poseNext=0;
  if(poseDetector!=null){poseDetector.close();poseDetector=null;}
 }
 private void scanPose(){
  if(!guides||poseBusy||loading||frames.isEmpty()||!isAttachedToWindow())return;
  if(poseFrames==null)poseFrames=new float[frames.size()][];
  if(poseNext>=frames.size())return;
  final int epoch=poseEpoch,index=poseNext++;
  final Bitmap frame=frames.get(index);
  Bitmap image=null;
  try{
   int w=frame.getWidth(),h=frame.getHeight();float scale=Math.min(1f,512f/Math.max(w,h));
   image=Bitmap.createScaledBitmap(frame,Math.max(1,Math.round(w*scale)),Math.max(1,Math.round(h*scale)),true);
   if(image==frame)image=frame.copy(Bitmap.Config.ARGB_8888,false);
   if(image==null)return;
   final Bitmap input=image;final int iw=input.getWidth(),ih=input.getHeight();
   if(poseDetector==null)poseDetector=com.google.mlkit.vision.pose.PoseDetection.getClient(new com.google.mlkit.vision.pose.defaults.PoseDetectorOptions.Builder().setDetectorMode(com.google.mlkit.vision.pose.defaults.PoseDetectorOptions.SINGLE_IMAGE_MODE).build());
   poseBusy=true;
   poseDetector.process(com.google.mlkit.vision.common.InputImage.fromBitmap(input,0)).addOnCompleteListener(task->{
    try{
     if(epoch==poseEpoch&&poseFrames!=null&&index<poseFrames.length&&task.isSuccessful()){
      float[] coords=new float[33*3];com.google.mlkit.vision.pose.Pose pose=task.getResult();
      if(pose!=null)for(int j=11;j<=28;j++){
       com.google.mlkit.vision.pose.PoseLandmark lm=pose.getPoseLandmark(j);
       if(lm!=null&&lm.getInFrameLikelihood()>=.85f){PointF pt=lm.getPosition();float x=pt.x/iw,y=pt.y/ih;
        if(x>=0&&x<=1&&y>=0&&y<=1){coords[j*3]=x;coords[j*3+1]=y;coords[j*3+2]=lm.getInFrameLikelihood();}
       }
      }
      poseFrames[index]=coords;invalidate();
     }
    }finally{input.recycle();poseBusy=false;if(isAttachedToWindow())postDelayed(this::scanPose,35);}
   });
  }catch(Exception e){if(image!=null&&!image.isRecycled())image.recycle();poseBusy=false;if(isAttachedToWindow())postDelayed(this::scanPose,80);}
 }
 private void drawGuides(Canvas c,int index){
  if(!guides||poseFrames==null||poseNext<poseFrames.length||poseBusy||index>=poseFrames.length||poseFrames[index]==null)return;
  float[] q=poseFrames[index];float w=targetRect.width(),h=targetRect.height();
  guidePaint.setColor(0xa6c8edff);guidePaint.setStrokeWidth(Math.max(1.2f,w/340f));guidePaint.setStrokeCap(Paint.Cap.ROUND);
  for(int[] edge:LINKS){int a=edge[0]*3,b=edge[1]*3;if(q[a+2]<.85f||q[b+2]<.85f)continue;
   if(Math.hypot((q[a]-q[b])*w,(q[a+1]-q[b+1])*h)>Math.max(w,h)*.42)continue;
   c.drawLine(targetRect.left+q[a]*w,targetRect.top+q[a+1]*h,targetRect.left+q[b]*w,targetRect.top+q[b+1]*h,guidePaint);
  }
  guidePaint.setColor(0xd0e1f4ff);
  for(int j:new int[]{11,12,13,14,15,16,23,24,25,26,27,28}){int k=j*3;if(q[k+2]>=.85f)c.drawCircle(targetRect.left+q[k]*w,targetRect.top+q[k+1]*h,Math.max(1.6f,w/180f),guidePaint);}
 }
 // Decode long HD clips in a bounded window instead of reducing every frame to a thumbnail.
 private final class DenseFrames {
  private final String folder;private final int count,sample,width,height;
  private final java.util.HashMap<Integer,Bitmap> cache=new java.util.HashMap<>();
  private final java.util.HashSet<Integer> failed=new java.util.HashSet<>();
  private final android.os.Handler handler=new android.os.Handler(android.os.Looper.getMainLooper());
  private java.util.concurrent.Future<?> request;
  private boolean closed,busy;private int wanted;private Bitmap lastFrame;
  DenseFrames(Clip c){folder=c.denseFolder;count=c.timing.starts.length;sample=c.denseSample;width=c.first.getWidth();height=c.first.getHeight();cache.put(0,c.first);lastFrame=c.first;}
  void close(){closed=true;if(request!=null)request.cancel(true);cache.clear();lastFrame=null;}
  private int distance(int i){return Math.floorMod(i-wanted,count);}
  void prepare(int index){
   if(closed)return;wanted=index;
   // At most ten frames ahead plus two behind. At 960px ARGB this stays within 48 MiB.
   java.util.Iterator<Integer> it=cache.keySet().iterator();
   while(it.hasNext()){int d=distance(it.next());if(d>9&&d<count-2)it.remove();}
   if(busy)return;
   int target=-1;for(int d=0;d<10;d++){int k=(wanted+d)%count;if(!cache.containsKey(k)&&!failed.contains(k)){target=k;break;}}
   if(target<0)return;final int k=target;busy=true;
   request=DECODER.submit(()->{
    Bitmap bitmap=null;
    try(InputStream in=LegacyMedia.open(getContext(),folder+k+".jpg")){
     BitmapFactory.Options opt=new BitmapFactory.Options();opt.inPreferredConfig=Bitmap.Config.ARGB_8888;opt.inSampleSize=sample;
     bitmap=BitmapFactory.decodeStream(in,null,opt);
     if(bitmap!=null&&(bitmap.getWidth()!=width||bitmap.getHeight()!=height)){bitmap.recycle();bitmap=null;}
    }catch(Exception ignored){}
    final Bitmap result=bitmap;
    handler.post(()->{busy=false;if(closed||dense!=this){if(result!=null)result.recycle();return;}
     if(result==null)failed.add(k);else if(distance(k)<10||distance(k)>=count-2)cache.put(k,result);
     // Keep the last successfully drawn frame while an exact seek is being decoded.
     invalidate();prepare(wanted);
    });
   });
  }
  Bitmap get(int index){Bitmap b=cache.get(index);if(b!=null)lastFrame=b;return lastFrame;}
  boolean ready(int index){return cache.containsKey(index)||failed.contains(index);}
 }
 private static final class Clip {java.util.ArrayList<Bitmap> frames=new java.util.ArrayList<>();Movie movie;FrameTiming timing;boolean smooth;boolean muscles;String denseFolder;int denseSample;Bitmap first;}
 Player(Context c,String id){this(c,id,false);}
 Player(Context c,String id,boolean legacyOnly){super(c);this.id=id;String found=null;String[] roots=legacyOnly?new String[]{"photo_motion","original_smooth","smooth"}:new String[]{"verified_motion","approved_motion","photo_motion","original_smooth","smooth"};for(String root:roots){String dir=root+"/"+id+"/";if(exists(dir+"timing.txt")&&exists(dir+"0.jpg")){found=dir;break;}}smoothFolder=found;canSmooth=found!=null;muscleAvailable=found!=null&&exists(found+"muscles/0.jpg");sourceFrames=exists("frames/"+id+"/0.jpg")||canSmooth;setContentDescription("Фотографическая анимация упражнения");}
 private boolean exists(String path){try(InputStream in=LegacyMedia.open(getContext(),path)){return true;}catch(Exception ignored){return false;}}
 boolean hasSmooth(){return canSmooth;}
 boolean hasMuscleMotion(){return muscleAvailable;}
 boolean hasGuideFrames(){return sourceFrames&&(smoothFolder==null||(!smoothFolder.startsWith("verified_motion/")&&!smoothFolder.startsWith("approved_motion/")&&!exists(smoothFolder+"96.jpg")));}
 void toggleMuscles(){if(!muscleAvailable||loading)return;showMuscles=!showMuscles;load(true);}
 boolean hasFrames(){return sourceFrames;}
 private Clip decode(boolean preferSmooth){
  if(preferSmooth&&smoothFolder==null)return decode(false);Clip clip=new Clip();clip.smooth=preferSmooth;String folder=preferSmooth?smoothFolder:"frames/"+id+"/";
  String timingFolder=folder;
  if(preferSmooth&&showMuscles&&muscleAvailable){
   int n=0;while(n<240&&exists(folder+n+".jpg"))n++;
   boolean complete=n>0&&!exists(folder+n+".jpg")&&!exists(folder+"muscles/"+n+".jpg");
   for(int i=0;complete&&i<n;i++)complete=exists(folder+"muscles/"+i+".jpg");
   if(complete){folder+="muscles/";clip.muscles=true;}
  }
  // Bound memory use for dense source sequences while preserving the original files.
  int count=0;
  while(count<240 && exists(folder+count+".jpg"))count++;
  if(count==240&&exists(folder+count+".jpg")){if(clip.muscles){showMuscles=false;return decode(true);}return preferSmooth?decode(false):clip;}
  int sample=1;BitmapFactory.Options bounds=new BitmapFactory.Options();bounds.inJustDecodeBounds=true;
  try(InputStream in=LegacyMedia.open(getContext(),folder+"0.jpg")){BitmapFactory.decodeStream(in,null,bounds);}catch(Exception ignored){}
  while(Math.max(bounds.outWidth,bounds.outHeight)/sample>960)sample*=2;
  boolean streaming=preferSmooth&&count>0&&(count>96||(long)bounds.outWidth*bounds.outHeight*count*4/(sample*(long)sample)>48L*1024*1024);
  if(streaming){
   try(java.io.BufferedReader in=new java.io.BufferedReader(new java.io.InputStreamReader(LegacyMedia.open(getContext(),timingFolder+"timing.txt"),java.nio.charset.StandardCharsets.UTF_8))){
    clip.timing=FrameTiming.parse(in.readLine(),in.readLine(),count);
    try(InputStream first=LegacyMedia.open(getContext(),folder+"0.jpg")){BitmapFactory.Options opt=new BitmapFactory.Options();opt.inPreferredConfig=Bitmap.Config.ARGB_8888;opt.inSampleSize=sample;clip.first=BitmapFactory.decodeStream(first,null,opt);}
    if(clip.first==null)throw new java.io.IOException("Invalid first frame");
    clip.denseFolder=folder;clip.denseSample=sample;return clip;
   }catch(Exception e){if(clip.first!=null)clip.first.recycle();if(clip.muscles){showMuscles=false;return decode(true);}return decode(false);}
  }
  while((long)bounds.outWidth*bounds.outHeight*count*4/(sample*(long)sample)>48L*1024*1024)sample*=2;
  for(int i=0;i<count;i++){if(Thread.currentThread().isInterrupted()){for(Bitmap old:clip.frames)old.recycle();return null;}try(InputStream in=LegacyMedia.open(getContext(),folder+i+".jpg")){BitmapFactory.Options opt=new BitmapFactory.Options();opt.inPreferredConfig=Bitmap.Config.ARGB_8888;opt.inSampleSize=sample;Bitmap b=BitmapFactory.decodeStream(in,null,opt);if(b==null)break;if(!clip.frames.isEmpty()&&(b.getWidth()!=clip.frames.get(0).getWidth()||b.getHeight()!=clip.frames.get(0).getHeight())){b.recycle();break;}clip.frames.add(b);}catch(Exception ex){break;}}
  if(preferSmooth&&clip.frames.size()!=count){for(Bitmap b:clip.frames)b.recycle();if(clip.muscles){showMuscles=false;return decode(true);}return decode(false);}
  if(!clip.frames.isEmpty()){
   try(java.io.BufferedReader in=new java.io.BufferedReader(new java.io.InputStreamReader(LegacyMedia.open(getContext(),preferSmooth?timingFolder+"timing.txt":"timing/"+id+".txt"),java.nio.charset.StandardCharsets.UTF_8))){clip.timing=FrameTiming.parse(in.readLine(),in.readLine(),clip.frames.size());}catch(Exception ex){if(preferSmooth){for(Bitmap b:clip.frames)b.recycle();if(clip.muscles){showMuscles=false;return decode(true);}return decode(false);}clip.timing=FrameTiming.uniform(clip.frames.size(),clip.frames.size()>=10?150:clip.frames.size()>=8?220:300);}
  }else if(preferSmooth)return decode(false);
  else{try(InputStream in=LegacyMedia.open(getContext(),"motion/"+id+".gif")){clip.movie=Movie.decodeStream(in);}catch(Exception ignored){}}
  return clip;
 }
 private void load(boolean preferSmooth){
  if(loading)return;loading=true;final int request=++generation;
  pending=DECODER.submit(()->{Clip clip=decode(preferSmooth);if(clip==null)return;post(()->{
   if(request!=generation||!isAttachedToWindow()){for(Bitmap b:clip.frames)b.recycle();if(clip.first!=null)clip.first.recycle();return;}
   advanceClock(SystemClock.uptimeMillis());double phase=timing==null?0.0:(elapsed%timing.duration)/timing.duration;
   resetPose();if(dense!=null)dense.close();dense=clip.denseFolder==null?null:new DenseFrames(clip);java.util.ArrayList<Bitmap> previous=frames;frames=clip.frames;for(Bitmap b:previous)b.recycle();movie=clip.movie;timing=clip.timing;smooth=clip.smooth;if(preferSmooth&&muscleAvailable)showMuscles=clip.muscles;if(preferSmooth&&!smooth)canSmooth=false;
   sourceFrames=dense!=null||!frames.isEmpty();loading=false;loaded=true;pending=null;elapsed=timing==null?0:phase*timing.duration;last=0;
   setLayerType(movie!=null?View.LAYER_TYPE_SOFTWARE:View.LAYER_TYPE_NONE,null);invalidate();post(this::scanPose);
  });});invalidate();
 }
 private boolean visibleForPlayback(){return isAttachedToWindow()&&isShown()&&getWindowVisibility()==VISIBLE;}
 private void advanceClock(long now){if(playing&&last!=0&&visibleForPlayback())elapsed+=Math.min(80,Math.max(0,now-last))*(slow?.5:1.);last=visibleForPlayback()?now:0;}
 void seek(int percent){
  if(loading || (timing==null && movie==null))return;
  long duration=timing!=null?timing.duration:Math.max(1,movie.duration());
  playing=false;last=0;
  elapsed=(duration-1)*Math.max(0,Math.min(100,percent))/100.;
  invalidate();
 }
 void toggle(){advanceClock(SystemClock.uptimeMillis());playing=!playing;last=0;invalidate();}
 void speed(){advanceClock(SystemClock.uptimeMillis());slow=!slow;last=0;invalidate();}
 void mode(){if(!canSmooth||loading)return;load(!smooth);}
 void step(int delta){if(timing==null)return;playing=false;last=0;int next=timing.step(timing.index((long)elapsed),delta);elapsed=timing.starts[next];invalidate();}
 @Override protected void onAttachedToWindow(){super.onAttachedToWindow();last=0;if(!loaded)load(canSmooth);else post(this::scanPose);invalidate();}
 @Override protected void onDetachedFromWindow(){last=0;generation++;if(pending!=null)pending.cancel(true);pending=null;loading=false;resetPose();if(dense!=null){dense.close();dense=null;loaded=false;}super.onDetachedFromWindow();}
 @Override protected void onWindowVisibilityChanged(int visibility){super.onWindowVisibilityChanged(visibility);last=0;if(visibility==VISIBLE)invalidate();}
 @Override protected void onVisibilityChanged(View changedView,int visibility){super.onVisibilityChanged(changedView,visibility);last=0;if(isShown())invalidate();}
 @Override protected void onDraw(Canvas c){
  super.onDraw(c);c.drawColor(0xff101024);
  if(dense==null&&frames.isEmpty()&&(movie==null||movie.width()<=0||movie.height()<=0)){paint.setColor(0xffb4b1c8);paint.setTextSize(15*getResources().getDisplayMetrics().scaledDensity);paint.setTextAlign(Paint.Align.CENTER);c.drawText(loading?"Подготовка кадров…":"Анимация недоступна",getWidth()/2f,getHeight()/2f,paint);return;}
  long now=SystemClock.uptimeMillis();double speed=slow?.5:1.;advanceClock(now);
  if(dense!=null&&timing!=null){
   elapsed=elapsed%timing.duration;int index=timing.index((long)elapsed);
   dense.prepare(index);if(!dense.ready(index))last=0;
   Bitmap b=dense.get(index);
   if(b!=null){float scale=Math.min(getWidth()/(float)b.getWidth(),getHeight()/(float)b.getHeight());float x=(getWidth()-b.getWidth()*scale)/2,y=(getHeight()-b.getHeight()*scale)/2;targetRect.set(x,y,x+b.getWidth()*scale,y+b.getHeight()*scale);c.drawBitmap(b,null,targetRect,paint);}
   if(playing&&visibleForPlayback())postInvalidateOnAnimation();return;
  }
  if(!frames.isEmpty()&&timing!=null){elapsed=elapsed%timing.duration;int index=timing.index((long)elapsed);Bitmap b=frames.get(index);float scale=Math.min(getWidth()/(float)b.getWidth(),getHeight()/(float)b.getHeight());float x=(getWidth()-b.getWidth()*scale)/2,y=(getHeight()-b.getHeight()*scale)/2;targetRect.set(x,y,x+b.getWidth()*scale,y+b.getHeight()*scale);c.drawBitmap(b,null,targetRect,paint);drawGuides(c,index);if(playing&&visibleForPlayback())postInvalidateOnAnimation();return;}
  movie.setTime((int)(elapsed%Math.max(1,movie.duration())));float scale=Math.min(getWidth()/(float)movie.width(),getHeight()/(float)movie.height());c.save();c.translate((getWidth()-movie.width()*scale)/2,(getHeight()-movie.height()*scale)/2);c.scale(scale,scale);movie.draw(c,0,0,paint);c.restore();if(playing&&visibleForPlayback())postInvalidateOnAnimation();
 }
 }
}
