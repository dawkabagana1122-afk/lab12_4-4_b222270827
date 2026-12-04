package mn.edu.must.sqat;

import static mn.edu.must.sqat.GumballMachine.State.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Хэсэг C: мини bounded model checker.
 * 4 event-ийн гүн 0..5 хүртэлх БҮХ дарааллыг 3 эхлэлээс ажиллуулж,
 * дараалал бүрийн төгсгөлд I1–I3 инвариантыг шалгана.
 * Гүнийг өсгөж хайдаг (iterative deepening) тул эхний олдсон зөрчил = хамгийн богино.
 */
class ExplorerTest {

    static final String[] EVENTS = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    static final int[] STARTS = {0, 1, 3};
    static final int MAX_DEPTH = 5;

    static void apply(GumballMachine m, int e) {
        switch (e) {
            case 0 -> m.insertCoin();
            case 1 -> m.ejectCoin();
            case 2 -> m.turnCrank();
            case 3 -> m.refill(2);
            default -> throw new IllegalArgumentException();
        }
    }

    /** Зөрчигдсөн инвариантуудын нэрс (хоосон бол зөрчилгүй). */
    static List<String> violations(GumballMachine m) {
        List<String> v = new ArrayList<>();
        if (!(m.getGumballs() >= 0)) v.add("I1 gumballs>=0");
        if ((m.getState() == SOLD_OUT) != (m.getGumballs() == 0)) v.add("I2 SOLD_OUT<=>gumballs==0");
        if (m.hasCoin() != (m.getState() == READY)) v.add("I3 hasCoin<=>READY");
        return v;
    }

    static String describe(int start, int[] seq, GumballMachine m, List<String> v) {
        StringBuilder sb = new StringBuilder("new GumballMachine(" + start + ")");
        for (int e : seq) sb.append(" -> ").append(EVENTS[e]);
        return sb + "  =>  state=" + m.getState() + ", hasCoin=" + m.hasCoin()
                + ", gumballs=" + m.getGumballs() + "  зөрчсөн: " + v;
    }

    @Test
    void allSequencesUpToDepth5_satisfyInvariants() {
        long total = 0, nonEmpty = 0, violating = 0;
        String shortest = null;

        for (int depth = 0; depth <= MAX_DEPTH; depth++) {
            long depthViolating = 0;
            int count = (int) Math.pow(EVENTS.length, depth);
            for (int start : STARTS) {
                for (int code = 0; code < count; code++) {
                    // code-ийг 4-тын тооллын системээр задалж depth урттай дараалал болгоно
                    int[] seq = new int[depth];
                    for (int i = depth - 1, c = code; i >= 0; i--, c /= EVENTS.length) {
                        seq[i] = c % EVENTS.length;
                    }
                    GumballMachine m = new GumballMachine(start);
                    for (int e : seq) apply(m, e);
                    total++;
                    if (depth > 0) nonEmpty++;

                    List<String> v = violations(m);
                    if (!v.isEmpty()) {
                        violating++;
                        depthViolating++;
                        if (shortest == null) shortest = describe(start, seq, m, v);
                    }
                }
            }
            System.out.printf("гүн %d: %4d дараалал, зөрчилтэй %d%n",
                    depth, count * STARTS.length, depthViolating);
        }

        System.out.println("НИЙТ шалгасан гүйцэтгэл (хоосон орно): " + total);
        System.out.println("Хоосон бус дараалал: " + nonEmpty);
        System.out.println("Зөрчилтэй дараалал: " + violating);
        System.out.println("Хамгийн богино сөрөг жишээ: " + (shortest == null ? "байхгүй" : shortest));

        assertEquals(4095, total, "бүх дарааллыг шалгаагүй байна");
        assertEquals(0, violating, "Инвариант зөрчигдлөө. Хамгийн богино сөрөг жишээ: " + shortest);
    }
}
