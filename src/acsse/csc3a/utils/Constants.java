package acsse.csc3a.utils;

public final class Constants {
	public static final int PANEL_WIDTH = 1100;
	public static final int PANEL_HEIGHT = 760;
	public static final int SIDEBAR_WIDTH = 300;

	private Constants() {
	}

	public static int recommendedCellSize(int imageWidth, int imageHeight) {
		int longestSide = Math.max(imageWidth, imageHeight);
		if (longestSide >= 2200) {
			return 14;
		}
		if (longestSide >= 1400) {
			return 10;
		}
		if (longestSide >= 900) {
			return 8;
		}
		return 6;
	}
}
