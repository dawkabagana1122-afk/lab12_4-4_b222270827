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
