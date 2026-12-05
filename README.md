# Лаборатори №12: Загварт суурилсан тест ба мини model checker

**Овог нэр:** Д.Алтанбагана
**Оюутны код:** B222270827
**Хичээл:** F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)

## Орчин

```
$ java -version
openjdk version "26.0.1" 2026-04-21
OpenJDK Runtime Environment (build 26.0.1+8-34)
OpenJDK 64-Bit Server VM (build 26.0.1+8-34, mixed mode, sharing)

$ mvn -version
Apache Maven 3.10.1 (3afd8084b5629f80b97750906a719879ed4cd283)
```

Хэрэгслүүд: JUnit 5.10.2 (Jupiter), Mermaid (GitHub README дээр рендерлэгдэнэ).

---

## Хэсэг A: FSM (Mermaid stateDiagram)

`GumballMachine.java`-ийн толгойн спецификациас зурсан. Шошго нь `event [guard] / activity (буцаах утга)` хэлбэртэй.
Өөр рүүгээ буцах (үл тоомсорлогдох) шилжилтүүдийг ч оруулсан.

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / үл тоомсорлоно (false)
    IDLE --> IDLE : turnCrank / үл тоомсорлоно (false)
    IDLE --> IDLE : refill(n) [n > 0] / gumballs+=n (true)

    READY --> READY : insertCoin / илүү зоос буцаана (false)
    READY --> IDLE : ejectCoin / зоос буцаана, hasCoin=false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана, hasCoin=false (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана, hasCoin=false (true)
    READY --> READY : refill(n) [n > 0] / gumballs+=n (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / зоосыг шууд буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / үл тоомсорлоно (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / үл тоомсорлоно (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs+=n (true)
```

Нийт: **13 шилжилт** (IDLE 4, READY 5, SOLD_OUT 4) + **эхлэлийн 2**.
Үүнээс гадна аль ч төлөвт `refill(n) [n <= 0]` → өөрчлөлтгүй, `false` буцаана (диаграмд давхардуулж зураагүй, хүснэгтэд нэг мөрөөр тэмдэглэв).

---

## Хэсэг B: Шилжилтийн 100% хамралттай тестүүд

Тест: [src/test/java/mn/edu/must/sqat/GumballMachineTest.java](src/test/java/mn/edu/must/sqat/GumballMachineTest.java) — шилжилт бүрд НЭГ тест.
Тест бүр тухайн төлөвт хүргэх богино бэлтгэл (`idle(n)`, `ready(n)`, `soldOut()`) + event + assert (очих төлөв, буцаах утга, `gumballs`, `dispensed`).

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|---|---|---|---|---|
| E1 | [*] | new GumballMachine(n) | n > 0 | IDLE | `init_nPositive_toIdle` |
| E2 | [*] | new GumballMachine(n) | n == 0 | SOLD_OUT | `init_nZero_toSoldOut` |
| 1 | IDLE | insertCoin | — | READY | `t01_idle_insertCoin_toReady` |
| 2 | IDLE | ejectCoin | — | IDLE (false) | `t02_idle_ejectCoin_ignored` |
| 3 | IDLE | turnCrank | — | IDLE (false) | `t03_idle_turnCrank_ignored` |
| 4 | IDLE | refill(n) | n > 0 | IDLE | `t04_idle_refill_staysIdle` |
| 5 | READY | insertCoin | — | READY (false) | `t05_ready_insertCoin_ignored` |
| 6 | READY | ejectCoin | — | IDLE | `t06_ready_ejectCoin_toIdle` |
| 7 | READY | turnCrank | gumballs > 1 | IDLE | `t07_ready_turnCrank_manyLeft_toIdle` |
| 8 | READY | turnCrank | gumballs == 1 | SOLD_OUT | `t08_ready_turnCrank_lastOne_toSoldOut` |
| 9 | READY | refill(n) | n > 0 | READY | `t09_ready_refill_staysReady` |
| 10 | SOLD_OUT | insertCoin | — | SOLD_OUT (false) | `t10_soldOut_insertCoin_rejected` |
| 11 | SOLD_OUT | ejectCoin | — | SOLD_OUT (false) | `t11_soldOut_ejectCoin_ignored` |
| 12 | SOLD_OUT | turnCrank | — | SOLD_OUT (false) | `t12_soldOut_turnCrank_ignored` |
| 13 | SOLD_OUT | refill(n) | n > 0 | IDLE | `t13_soldOut_refill_toIdle` |
| — | дурын | refill(n) | n <= 0 | өөрчлөлтгүй (false) | `refill_nonPositive_noChange` |

### Үр дүн

```
$ mvn clean test 2>&1 | tee results/mvn-test-B.txt
[INFO] Tests run: 16, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Бүтэн гаралт: [results/mvn-test-B.txt](results/mvn-test-B.txt). **Tests run: 16** (13 шилжилт + эхлэлийн 2 + `refill(n<=0)` 1), бүгд ногоон.

**Юу батлав, юу баталж чадахгүй вэ?** Тестүүд FSM-ийн 13 шилжилт (+ эхлэлийн 2) тус бүрийг НЭГ удаа, НЭГ тодорхой бэлтгэлээс ажиллуулахад очих төлөв, буцаах утга, үлдэгдэл, `dispensed` нь спецификацитай таарч байгааг баталж байна. Харин тест бүр зөвхөн өөрийн assert хийсэн талбаруудыг шалгадаг: `hasCoin`-ийг шалгаагүй, мөн шилжилтүүдийг өөр дараалалд холбосон (жишээ нь SOLD_OUT-д хүрсний ДАРАА юу болох) тохиолдлыг огт туршаагүй. Тиймээс «бүх шилжилт хамрагдсан» гэдэг нь «ямар ч дарааллын дараа инвариантууд I1–I3 үнэн хэвээр» гэдгийг баталж ЧАДАХГҮЙ.

---

## Хэсэг C: Мини bounded model checker

Checker: [src/test/java/mn/edu/must/sqat/ExplorerTest.java](src/test/java/mn/edu/must/sqat/ExplorerTest.java) — JUnit тест, `mvn test`-ээр ажиллана.

- Event-үүд: `insertCoin`, `ejectCoin`, `turnCrank`, `refill(2)`; эхлэл: `0, 1, 3` бохь.
- Гүн 0, 1, …, 5 гэж **өсгөж** хайна (iterative deepening). Гүн тус бүрд `4^гүн` дарааллыг 4-тын тооллын кодоор үүсгэнэ.
- Дараалал бүрийн төгсгөлд I1–I3-ийг шалгана; зөрчил олдсон ч хайлтыг зогсоохгүй, бүгдийг тоолно. Эхний олдсон зөрчлийг хадгална — гүн өсөх дарааллаар хайдаг тул энэ нь **хамгийн богино**.
- Нийт тоо 4095 биш бол, эсвэл зөрчил 0 биш бол тест УНАНА.

### Үр дүн (алдаатай код)

```
$ mvn test -Dtest=ExplorerTest 2>&1 | tee results/checker-bug.txt
гүн 0:    3 дараалал, зөрчилтэй 0
гүн 1:   12 дараалал, зөрчилтэй 0
гүн 2:   48 дараалал, зөрчилтэй 1
гүн 3:  192 дараалал, зөрчилтэй 7
гүн 4:  768 дараалал, зөрчилтэй 35
гүн 5: 3072 дараалал, зөрчилтэй 153
НИЙТ шалгасан гүйцэтгэл (хоосон орно): 4095
Хоосон бус дараалал: 4092
Зөрчилтэй дараалал: 196
Хамгийн богино сөрөг жишээ: new GumballMachine(1) -> insertCoin -> turnCrank  =>  state=SOLD_OUT, hasCoin=true, gumballs=0  зөрчсөн: [I3 hasCoin<=>READY]
[ERROR] Tests run: 1, Failures: 1, Errors: 0, Skipped: 0
[ERROR] BUILD FAILURE
```

Бүтэн гаралт: [results/checker-bug.txt](results/checker-bug.txt). **4095** гүйцэтгэл (хоосон бус **4092**), үүнээс **196** нь зөрчилтэй.

### Хамгийн богино сөрөг жишээ (2 алхам)

```
new GumballMachine(1) → insertCoin → turnCrank
  ⇒ state = SOLD_OUT, hasCoin = true, gumballs = 0     — I3 (hasCoin ⇔ READY) зөрчигдөв
```

Сүүлийн бохийг зарсны дараа машин SOLD_OUT болсон ч зоос «машин дотор үлдсэн» мэт `hasCoin == true` хэвээр байна.

**Хэсэг B яагаад алдсан бэ?** Гайхмаар нь Хэсэг B-ийн `t08_ready_turnCrank_lastOne_toSoldOut` тест ЯГ энэ дарааллыг (`ready(1)` = `new(1)` + `insertCoin`, дараа нь `turnCrank`) ажиллуулсан. Гэвч тэр тест зөвхөн очих төлөв (SOLD_OUT), буцаах утга, `gumballs`, `dispensed`-ийг assert хийсэн бөгөөд `hasCoin`-ийг шалгаагүй тул ногоон гарсан. Шилжилтийн хамралт «зөв замаар явсан» гэдгийг л баталдаг, харин замын төгсгөлд БҮХ төлөвийн хувьсагч хоорондоо уялдаатай эсэхийг (инвариант) шалгах нь assert-ийн сонголтоос хамаарна. Checker нь дараалал бүр дээр I1–I3-ийг бүгдийг нь автоматаар шалгадаг тул тестэд мартагдсан assert-ийг нөхөж, алдааг 2-р гүнд олов.

---

## Хэсэг D: Алдааг засах ба дахин баталгаажуулах

### Алдаа

Сөрөг жишээнээс харахад сүүлийн бохь зарагдсаны дараа `hasCoin` унтарсангүй. `turnCrank()`-д `hasCoin = false` нь зөвхөн `gumballs > 0` (→ IDLE) салбарт байсан бөгөөд SOLD_OUT салбарт **мартагдсан** байв.

### D1 — регресс тест (засварын өмнө УЛААН)

`GumballMachineTest.regression_lastGumball_soldOut_mustReleaseCoin`: `new GumballMachine(1)` → `insertCoin` → `turnCrank`, дараа нь `SOLD_OUT`, `gumballs == 0`, `hasCoin == false`-ийг шалгана.

```
$ mvn test -Dtest=GumballMachineTest 2>&1 | tee results/mvn-test-regression-red.txt
[ERROR]   GumballMachineTest.regression_lastGumball_soldOut_mustReleaseCoin:199 I3: SOLD_OUT төлөвт hasCoin false байх ёстой ==> expected: <false> but was: <true>
[ERROR] Tests run: 17, Failures: 1, Errors: 0, Skipped: 0
[ERROR] BUILD FAILURE
```

Бүтэн гаралт: [results/mvn-test-regression-red.txt](results/mvn-test-regression-red.txt).

### D2 — засвар (`src/main` зөвхөн энэ commit-д өөрчлөгдсөн)

```diff
@@ -60,8 +60,8 @@ public class GumballMachine {
         if (state != State.READY) return false;
         gumballs--;
         dispensed++;
+        hasCoin = false;            // зоос аль ч салбарт зарцуулагдана (I3)
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
             state = State.SOLD_OUT;
```

### Дахин баталгаажуулалт

```
$ mvn test -Dtest=ExplorerTest 2>&1 | tee results/checker-clean.txt
гүн 0:    3 дараалал, зөрчилтэй 0
гүн 1:   12 дараалал, зөрчилтэй 0
гүн 2:   48 дараалал, зөрчилтэй 0
гүн 3:  192 дараалал, зөрчилтэй 0
гүн 4:  768 дараалал, зөрчилтэй 0
гүн 5: 3072 дараалал, зөрчилтэй 0
НИЙТ шалгасан гүйцэтгэл (хоосон орно): 4095
Хоосон бус дараалал: 4092
Зөрчилтэй дараалал: 0
Хамгийн богино сөрөг жишээ: байхгүй
[INFO] BUILD SUCCESS

$ mvn clean test 2>&1 | tee results/mvn-test-final.txt
[INFO] Tests run: 17, Failures: 0, Errors: 0, Skipped: 0 -- in mn.edu.must.sqat.GumballMachineTest
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0 -- in mn.edu.must.sqat.ExplorerTest
[INFO] Tests run: 18, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Бүтэн гаралт: [results/checker-clean.txt](results/checker-clean.txt), [results/mvn-test-final.txt](results/mvn-test-final.txt). Регресс тест **улаан → ногоон**, checker **4095** гүйцэтгэл, **0** зөрчил («гүн 5 хүртэл зөрчилгүй»).

**«Гүн 5-д зөрчилгүй» = алдаагүйн баталгаа мөн үү?** Үгүй. Энэ нь зөвхөн бидний сонгосон загварын хүрээнд — 3 эхлэл (0, 1, 3), 4 event (`refill`-ийг зөвхөн `refill(2)`-оор), 5 хүртэлх урттай дараалал — бүх тохиолдолд I1–I3 үнэн гэдгийг баталдаг. Урт дараалал, өөр эхний тоо, `refill(n)`-ийн өөр утга (жишээ нь маш том n дээр `int` халих), мөн бидний бичээгүй инвариант (жишээ нь `dispensed + gumballs` тэнцвэр) дээрх алдааг энэ хайлт харахгүй. Энэ машины төлөв `gumballs`-аар хязгааргүй тул бүрэн нотолгоонд индукц эсвэл абстракц хэрэгтэй; bounded checker нь «жижиг хамрах хүрээний таамаглал» (ихэнх алдаа богино дараалалд илэрдэг) дээр тулгуурласан маш хүчтэй ТЕСТ юм.

---

## Дүгнэлт

Загвараас тест гаргах (Хэсэг B) нь FSM-ийн 13 шилжилт тус бүрийг нэг удаа ажиллуулж, шилжилтийн 100% хамралт, хүснэгт шиг ойлгомжтой баримтжуулалтыг өгсөн; гэвч тест бүр зөвхөн бидний санаж бичсэн assert-ийг шалгадаг тул `hasCoin`-ийг мартсан үед алдаатай шилжилтийг (t08) ногоон гэж үзсэн. Инвариант шалгах (Хэсэг C) нь «юу болох ёстой вэ» гэхийн оронд «юу хэзээ ч эвдрэх ёсгүй вэ» гэж асуудаг: I1–I3-ийг 4092 дараалал бүрийн төгсгөлд автоматаар шалгаж, алдааг хамгийн богино 2 алхамтай сөрөг жишээгээр шууд заасан. Шилжилтийн тест нь тодорхой оролтод зөв гаралт өгч байгааг харуулдаг бол checker нь хязгаарын дотор БҮХ замыг хамардаг тул хүн санаанд оруулаагүй дарааллыг ч олдог. Хоёр арга бие биеэ нөхдөг: checker-ийн олсон сөрөг жишээг энгийн регресс тест болгосноор (D1) алдаа дахин гарвал хурдан, ойлгомжтой тест барина. Бидний checker ердөө 4^5 дараалал × 3 эхлэл буюу хэдэн мянган төлөвийг хүч түрэн шалгасан бөгөөд event-ийн параметр, эхлэлийн утгыг гараар хязгаарласан. TLA+ (TLC) шиг багаж энэ лабын Хэсэг C-г «том» болгодог: загварыг тусад нь тодорхойлж, бүх хүрэх боломжтой төлөвийг (давхардсан төлөвийг нэгтгэж) BFS-ээр хайдаг тул дарааллын тоо биш төлөвийн тоогоор хэмжигдэж, хамаагүй гүн хайлт хийнэ. Мөн TLA+ нь safety-оос гадна liveness (жишээ нь «зоос оруулсан бол эцэст нь бохь эсвэл зоосоо авна») шинж чанар, олон процессын зэрэгцээ ажиллагааг шалгаж, TLAPS-ээр индукцийн нотолгоо хүртэл хийх боломжтой. Ингэснээр «гүн 5 хүртэл» гэсэн хязгаарыг илүү өргөн, эсвэл бүрэн баталгаа руу ойртуулна.
