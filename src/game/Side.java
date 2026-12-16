package game;

public enum Side {
	WHITE(-1, 7), BLACK(1, 0);

	public final int step;
	public final int home;

	Side(int step, int home) {
		this.step = step;
		this.home = home;
	}

	public Side opposite() {
		return this == WHITE ? BLACK : WHITE;
	}
}
