package il.ac.tau.cs.software1.riddle.b;

/**
 * Question 8: complete the code of printA, printA2 and printA3,
 * without changing B and C.
 */
public class A {

	private B b;

	public A(B b) {
		this.b = b;
	}

	public static void printA(B b) {
		new B(b,""); // print s1 of b
	}

	public void printA2() {
		B.foo(this.b); // print s2 of b
	}

	public static void printA3(A a) {
		a.b.methodB(a.b); // print s3 of b
	}
	
}
