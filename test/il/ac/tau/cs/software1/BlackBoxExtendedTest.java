package il.ac.tau.cs.software1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import il.ac.tau.cs.software1.collections.CollectionsExercise;
import il.ac.tau.cs.software1.components.IComponent;
import il.ac.tau.cs.software1.components.ImageComponent;
import il.ac.tau.cs.software1.core.GameObject;
import il.ac.tau.cs.software1.core.GameObjects;
import il.ac.tau.cs.software1.inventory.InventoryComponent;
import il.ac.tau.cs.software1.pacman.PacmanBonus;
import il.ac.tau.cs.software1.pacman.PacmanBonusCherry;
import il.ac.tau.cs.software1.pacman.PacmanBonusDot;
import il.ac.tau.cs.software1.pacman.PacmanGridComponent;
import il.ac.tau.cs.software1.pacman.PacmanObstacle;
import il.ac.tau.cs.software1.pacman.PacmanPlayer;
import il.ac.tau.cs.software1.polynomial.Polynomial;

/*
 * Comprehensive black-box tests for Parts A - D based strictly on the assignment specification.
 */
@TestMethodOrder(MethodOrderer.MethodName.class)
class BlackBoxExtendedTest {

    private static final double EPSILON = 1e-9;

    // ------------------------------------------------------------ Part A: Polynomial

    private static void assertPoly(Polynomial p, int expectedDegree, double... expectedCoeffs) {
        assertNotNull(p);
        assertEquals(expectedDegree, p.getDegree());
        for (int i = 0; i < expectedCoeffs.length; i++) {
            assertEquals(expectedCoeffs[i], p.getCoefficient(i), EPSILON, "coeff x^" + i);
        }
        assertEquals(0.0, p.getCoefficient(expectedCoeffs.length), EPSILON);
        assertEquals(0.0, p.getCoefficient(expectedCoeffs.length + 10), EPSILON);
    }

    @Test
    void partA_q1_zeroAndTrailingAndIntermediateZeros() {
        assertPoly(new Polynomial(), 0, 0.0);
        assertPoly(new Polynomial(new double[]{0.0, 0.0, 0.0}), 0, 0.0);
        assertPoly(new Polynomial(new double[]{4.0, 5.0, 0.0, 0.0}), 1, 4.0, 5.0, 0.0, 0.0);
        assertPoly(new Polynomial(new double[]{1.0, 0.0, 0.0, -4.5}), 3, 1.0, 0.0, 0.0, -4.5);

        double[] raw = {1.0, -2.5, 3.0};
        Polynomial p = new Polynomial(raw);
        raw[0] = 100.0;
        raw[2] = -100.0;
        assertPoly(p, 2, 1.0, -2.5, 3.0);
    }

    @Test
    void partA_q2_setCoefficientExpandShrinkAndZeroOut() {
        Polynomial p = new Polynomial(new double[]{1.0, 2.0, 3.0});
        p.setCoefficient(5, 2.5);
        assertPoly(p, 5, 1.0, 2.0, 3.0, 0.0, 0.0, 2.5);

        p.setCoefficient(10, 0.0);
        assertPoly(p, 5, 1.0, 2.0, 3.0, 0.0, 0.0, 2.5);

        p.setCoefficient(5, 0.0);
        assertPoly(p, 2, 1.0, 2.0, 3.0);

        p.setCoefficient(2, 0.0);
        p.setCoefficient(1, 0.0);
        p.setCoefficient(0, 0.0);
        assertPoly(p, 0, 0.0);
    }

    @Test
    void partA_q3_addsAndMultiplyImmutabilityAndCancellation() {
        Polynomial a = new Polynomial(new double[]{1.0, 2.0, 3.0});
        Polynomial b = new Polynomial(new double[]{4.0, 5.0, -3.0});
        Polynomial sum = a.adds(b);
        assertPoly(sum, 1, 5.0, 7.0);
        assertPoly(a, 2, 1.0, 2.0, 3.0);
        assertPoly(b, 2, 4.0, 5.0, -3.0);

        Polynomial negA = a.multiply(-1.0);
        assertPoly(negA, 2, -1.0, -2.0, -3.0);
        assertPoly(a.adds(negA), 0, 0.0);

        Polynomial scaledZero = a.multiply(0.0);
        assertPoly(scaledZero, 0, 0.0);
        assertPoly(a, 2, 1.0, 2.0, 3.0);

        sum.setCoefficient(0, 999.0);
        negA.setCoefficient(0, 888.0);
        assertPoly(a, 2, 1.0, 2.0, 3.0);
    }

    @Test
    void partA_q4_computePolynomial() {
        Polynomial zero = new Polynomial();
        Polynomial constant = new Polynomial(new double[]{7.5});
        Polynomial p = new Polynomial(new double[]{1.0, 2.0, 3.0});

        assertEquals(0.0, zero.computePolynomial(12.34), EPSILON);
        assertEquals(7.5, constant.computePolynomial(-5.0), EPSILON);
        assertEquals(1.0, p.computePolynomial(0.0), EPSILON);
        assertEquals(34.0, p.computePolynomial(3.0), EPSILON);
        assertEquals(9.0, p.computePolynomial(-2.0), EPSILON);
    }

    @Test
    void partA_q5_getFirstDerivation() {
        Polynomial zero = new Polynomial();
        Polynomial constant = new Polynomial(new double[]{7.0});
        assertPoly(zero.getFirstDerivation(), 0, 0.0);
        assertPoly(constant.getFirstDerivation(), 0, 0.0);

        Polynomial p = new Polynomial(new double[]{5.0, 0.0, 0.0, 2.0, 0.0});
        Polynomial deriv = p.getFirstDerivation();
        assertPoly(deriv, 2, 0.0, 0.0, 6.0);
        assertPoly(p, 3, 5.0, 0.0, 0.0, 2.0);
    }

    @Test
    void partA_q6_isExtrema() {
        Polynomial minParabola = new Polynomial(new double[]{0.0, -2.0, 1.0}); // x^2 - 2x
        assertTrue(minParabola.isExtrema(1.0));
        assertFalse(minParabola.isExtrema(0.0));

        Polynomial maxParabola = new Polynomial(new double[]{-1.0, 4.0, -1.0}); // -x^2 + 4x - 1
        assertTrue(maxParabola.isExtrema(2.0));

        Polynomial inflection = new Polynomial(new double[]{0.0, 0.0, 0.0, 1.0}); // x^3
        assertFalse(inflection.isExtrema(0.0));

        Polynomial cubic = new Polynomial(new double[]{0.0, -3.0, 0.0, 1.0}); // x^3 - 3x
        assertTrue(cubic.isExtrema(1.0));
        assertTrue(cubic.isExtrema(-1.0));
        assertFalse(cubic.isExtrema(0.0));

        assertFalse(new Polynomial().isExtrema(0.0));
        assertFalse(new Polynomial(new double[]{5.0}).isExtrema(2.0));
        assertFalse(new Polynomial(new double[]{1.0, 2.0}).isExtrema(0.0));
    }

    // ------------------------------------------------------------ Part B: Riddles

    private static List<String> runRiddle(String className, String... args) throws Throwable {
        Class<?> cls;
        try {
            cls = Class.forName("il.ac.tau.cs.software1.riddle." + className);
        } catch (ClassNotFoundException e) {
            return fail("Riddle " + className.charAt(0) + " does not compile yet");
        }
        Method main = cls.getMethod("main", String[].class);
        PrintStream oldOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));
        try {
            main.invoke(null, (Object) args);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        } finally {
            System.out.flush();
            System.setOut(oldOut);
        }
        return baos.toString().lines().toList();
    }

    @Test
    void partB_riddlesBlackBox() throws Throwable {
        assertEquals(List.of("B", "A1", "0", "A2"), runRiddle("a.B", "0"));
        assertEquals(List.of("B", "A1", "-42", "A2"), runRiddle("a.B", "-42"));

        assertEquals(List.of("alpha", "***", "beta", "***", "alpha"),
                runRiddle("b.C", "alpha", "beta", "alpha"));

        List<String> cOut = runRiddle("c.B");
        assertFalse(cOut.isEmpty());
        assertEquals("success!", cOut.get(cOut.size() - 1));

        assertEquals(List.of("210"), runRiddle("d.A"));
    }

    // ------------------------------------------------------------ Part C: Components & GameObjects

    private static class DummyObject extends GameObject {
        @Override
        public void update() {
        }
    }

    private static class CompA implements IComponent {
        final String id;

        CompA(String id) {
            this.id = id;
        }
    }

    private static class CompB extends CompA {
        CompB(String id) {
            super(id);
        }
    }

    @Test
    void partC_q11_multipleSameTypeAndSubtypes() {
        GameObject obj = new DummyObject();
        CompB first = new CompB("first");
        CompA second = new CompA("second");
        obj.addComponent(first);
        obj.addComponent(second);

        assertSame(first, obj.getComponent(CompA.class));
        assertSame(first, obj.getComponent(CompB.class));
        assertNull(obj.getComponent(ImageComponent.class));

        GameObject other = new DummyObject();
        assertNull(other.getComponent(CompA.class));
    }

    @Test
    void partC_q12_playerInventoryComponentAndWeightLimit() {
        PacmanPlayer player = new PacmanPlayer(new PacmanGridComponent(1, 1));
        InventoryComponent invComp = player.getComponent(InventoryComponent.class);
        assertNotNull(invComp);

        // Question 12 requires removing getInventoryComponent()
        assertThrows(NoSuchMethodException.class,
                () -> PacmanPlayer.class.getDeclaredMethod("getInventoryComponent"));

        // Max weight is 10: cherry weighs 2.0 (30 pts), dot weighs 1.0 (10 pts)
        for (int i = 0; i < 5; i++) {
            player.onHit(new PacmanBonusCherry(new PacmanGridComponent(1, 1)));
        }
        assertEquals(150, player.getScore());
        assertEquals(10.0, invComp.getInventory().getTotalWeight(), EPSILON);

        // Inventory is full; collecting another dot should not change score or weight
        player.onHit(new PacmanBonusDot(new PacmanGridComponent(1, 1)));
        assertEquals(150, player.getScore());
        assertEquals(10.0, invComp.getInventory().getTotalWeight(), EPSILON);
    }

    @Test
    void partC_q13_findAllEdgeCases() {
        PacmanBonusCherry c1 = new PacmanBonusCherry(new PacmanGridComponent(0, 0));
        PacmanBonusDot d1 = new PacmanBonusDot(new PacmanGridComponent(1, 0));
        PacmanObstacle w1 = new PacmanObstacle(new PacmanGridComponent(2, 0));
        PacmanBonusCherry c2 = new PacmanBonusCherry(new PacmanGridComponent(3, 0));

        List<GameObject> input = new ArrayList<>(List.of(c1, d1, w1, c2));
        List<PacmanBonus> bonuses = GameObjects.findAll(input, PacmanBonus.class);

        assertEquals(3, bonuses.size());
        assertSame(c1, bonuses.get(0));
        assertSame(d1, bonuses.get(1));
        assertSame(c2, bonuses.get(2));
        assertEquals(4, input.size());

        assertTrue(GameObjects.findAll(input, PacmanPlayer.class).isEmpty());
        assertTrue(GameObjects.findAll(List.<GameObject>of(), GameObject.class).isEmpty());
    }

    // ------------------------------------------------------------ Part D: Collections

    @Test
    void partD_q14_processDictsEdgeCases() {
        List<Map<Character, Set<String>>> emptySetsOnly = List.of(
                Map.of('k', Set.of()),
                Map.of('k', Set.of(), 'm', Set.of("one")));
        assertEquals(Map.of('k', 0, 'm', 1), CollectionsExercise.processDicts(emptySetsOnly));

        List<Map<Character, Set<String>>> tiesAndSingle = List.of(
                Map.of('a', Set.of("x", "y")),
                Map.of('a', Set.of("y", "z")),
                Map.of('a', Set.of("x", "z")));
        assertEquals(Map.of('a', 2), CollectionsExercise.processDicts(tiesAndSingle));
    }

    @Test
    void partD_q15_weirdSortEdgeCases() {
        List<Integer> empty = List.of();
        List<Integer> sortedEmpty = CollectionsExercise.weirdSort(empty, 5);
        assertEquals(List.of(), sortedEmpty);
        assertNotSame(empty, sortedEmpty);

        List<Integer> single = List.of(42);
        List<Integer> sortedSingle = CollectionsExercise.weirdSort(single, 5);
        assertEquals(List.of(42), sortedSingle);
        assertNotSame(single, sortedSingle);

        // Prime p = 2: remainders are 0 or 1; cos(1) < cos(0)
        List<Integer> mod2 = List.of(4, 3, 2, 1, 0, 5);
        assertEquals(List.of(3, 1, 5, 4, 2, 0), CollectionsExercise.weirdSort(mod2, 2));
        assertEquals(List.of(4, 3, 2, 1, 0, 5), mod2);
    }
}
