package game;

import java.util.List;
import java.util.stream.IntStream;

// В левом верхнем углу доски находится a8.
public record Cell(int x, int y) {
	public static final List<Cell> ALL = IntStream.range(0, 64)
			.mapToObj(i -> new Cell(i % 8, i / 8)).toList();

	int index() {
		return y * 8 + x;
	}

	@Override
	public String toString() {
		return "" + (char) ('a' + x) + (8 - y);
	}
}
