package com.example.visuals;

public enum Module {
	INFO("FPS и пинг", 6, 6),
	COORDS("Координаты", 6, 24),
	CLOCK("Время суток", 6, 56),
	KEYS("Клавиши и CPS", 6, 76),
	ARMOR("Броня", 6, 160),
	EFFECTS("Эффекты", 320, 6),
	CROSSHAIR("Свой прицел", 0, 0);

	public final String title;
	public boolean enabled = true;
	public int x;
	public int y;
	public int width = 60;
	public int height = 16;

	Module(String title, int x, int y) {
		this.title = title;
		this.x = x;
		this.y = y;
	}
}
