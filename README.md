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
