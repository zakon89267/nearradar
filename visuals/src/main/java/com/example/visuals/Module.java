package com.example.visuals;

public enum Module {
	KEYS(false, "Клавиши и CPS", 6, 76, true),
	ARMOR(false, "Броня", 6, 160, true),
	EFFECTS(false, "Эффекты", 320, 6, true),
	CROSSHAIR(false, "Свой прицел", 0, 0, true),
	ISLAND(false, "Island", 0, 0, true),
	JUMP_CIRCLE(false, "JumpCircle", 0, 0, false),
	TRAILS(false, "Trails", 0, 0, false),
	PARTICLES(false, "WorldParticles", 0, 0, false),
	INFO(true, "FPS и пинг", 6, 6, true),
	COORDS(true, "Координаты", 6, 24, true),
	CLOCK(true, "Время суток", 6, 56, true),
	COOLDOWNS(true, "Cooldowns", 320, 60, true),
	SPRINT(true, "Sprint", 0, 0, false),
	MAIN_MENU(true, "Своё гл. меню", 0, 0, true);

	public final boolean utils;
	public final String title;
	public boolean enabled;
	public int x;
	public int y;
	public int width = 60;
	public int height = 16;

	Module(boolean utils, String title, int x, int y, boolean enabled) {
		this.utils = utils;
		this.title = title;
		this.x = x;
		this.y = y;
		this.enabled = enabled;
	}
}
