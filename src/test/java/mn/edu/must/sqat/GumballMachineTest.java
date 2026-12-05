package mn.edu.must.sqat;

import static mn.edu.must.sqat.GumballMachine.State.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Хэсэг B: FSM-ийн шилжилт бүрд НЭГ тест (шилжилтийн 100% хамралт).
 * Тест бүр: тухайн төлөвт хүргэх богино бэлтгэл + event + assert
 * (очих төлөв, буцаах утга, үлдэгдэл, dispensed).
 */
class GumballMachineTest {

    // ---------- Бэлтгэл (тухайн төлөвт хүргэх) ----------

    private GumballMachine idle(int n) {
        GumballMachine m = new GumballMachine(n);
        assertEquals(IDLE, m.getState());
        return m;
    }

    private GumballMachine ready(int n) {
        GumballMachine m = idle(n);
        assertTrue(m.insertCoin());
        assertEquals(READY, m.getState());
        return m;
    }

    private GumballMachine soldOut() {
        GumballMachine m = new GumballMachine(0);
        assertEquals(SOLD_OUT, m.getState());
        return m;
    }

    // ---------- Эхлэлийн 2 шилжилт ----------

    @Test
    void init_nPositive_toIdle() {
        GumballMachine m = new GumballMachine(3);
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void init_nZero_toSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // ---------- IDLE (4) ----------

    @Test
    void t01_idle_insertCoin_toReady() {
        GumballMachine m = idle(3);
        assertTrue(m.insertCoin());
        assertEquals(READY, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t02_idle_ejectCoin_ignored() {
        GumballMachine m = idle(3);
        assertFalse(m.ejectCoin());
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t03_idle_turnCrank_ignored() {
        GumballMachine m = idle(3);
        assertFalse(m.turnCrank());
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t04_idle_refill_staysIdle() {
        GumballMachine m = idle(3);
        assertTrue(m.refill(2));
        assertEquals(IDLE, m.getState());
        assertEquals(5, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // ---------- READY (5) ----------

    @Test
    void t05_ready_insertCoin_ignored() {
        GumballMachine m = ready(3);
        assertFalse(m.insertCoin());
        assertEquals(READY, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t06_ready_ejectCoin_toIdle() {
        GumballMachine m = ready(3);
        assertTrue(m.ejectCoin());
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t07_ready_turnCrank_manyLeft_toIdle() {
        GumballMachine m = ready(3);          // guard: gumballs > 1
        assertTrue(m.turnCrank());
        assertEquals(IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    void t08_ready_turnCrank_lastOne_toSoldOut() {
        GumballMachine m = ready(1);          // guard: gumballs == 1
        assertTrue(m.turnCrank());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    void t09_ready_refill_staysReady() {
        GumballMachine m = ready(3);
        assertTrue(m.refill(2));
        assertEquals(READY, m.getState());
        assertEquals(5, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // ---------- SOLD_OUT (4) ----------

    @Test
    void t10_soldOut_insertCoin_rejected() {
        GumballMachine m = soldOut();
        assertFalse(m.insertCoin());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t11_soldOut_ejectCoin_ignored() {
        GumballMachine m = soldOut();
        assertFalse(m.ejectCoin());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t12_soldOut_turnCrank_ignored() {
        GumballMachine m = soldOut();
        assertFalse(m.turnCrank());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t13_soldOut_refill_toIdle() {
        GumballMachine m = soldOut();
        assertTrue(m.refill(2));
        assertEquals(IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // ---------- refill(n <= 0): өөрчлөлтгүй, false ----------

    @Test
    void refill_nonPositive_noChange() {
        GumballMachine m = idle(3);
        assertFalse(m.refill(0));
        assertFalse(m.refill(-1));
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // ---------- Хэсэг D: регресс тест (ExplorerTest-ийн хамгийн богино сөрөг жишээ) ----------

    @Test
    void regression_lastGumball_soldOut_mustReleaseCoin() {
        // new GumballMachine(1) -> insertCoin -> turnCrank
        GumballMachine m = new GumballMachine(1);
        m.insertCoin();
        assertTrue(m.turnCrank());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertFalse(m.hasCoin(), "I3: SOLD_OUT төлөвт hasCoin false байх ёстой");
    }
}
