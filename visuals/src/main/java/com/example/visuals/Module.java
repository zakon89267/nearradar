package com.example.visuals;

public enum Module {
	CROSSHAIR(Tab.RENDER, "Свой прицел", "Меняет прицел на цветной крестик", 0, 0, true),
	JUMP_CIRCLE(Tab.RENDER, "JumpCircle", "Круг из частиц, когда прыгаешь", 0, 0, false),
	TRAILS(Tab.RENDER, "Trails", "След из частиц за тобой", 0, 0, false),
	PARTICLES(Tab.RENDER, "WorldParticles", "Летающие частицы вокруг тебя", 0, 0, false),
	CHINA_HAT(Tab.RENDER, "ChinaHat", "Шляпа из частиц (от 3-го лица)", 0, 0, false),
	HIT_COLOR(Tab.RENDER, "HitColor", "Цветные частицы при ударе", 0, 0, false),
	ANIMATIONS(Tab.RENDER, "Animations", "Положение рук: ползунки в Setup", 0, 0, false),
	ASPECT(Tab.RENDER, "AspectRatio", "Растяжение экрана: ползунок в Setup", 0, 0, false),
	BLOCK_OVERLAY(Tab.RENDER, "BlockOverlay", "Цветные края у блока под прицелом", 0, 0, false),
	REMOVALS(Tab.RENDER, "Removals", "Убирает огонь на экране и тряску", 0, 0, false),
	KEYS(Tab.HUD, "Клавиши и CPS", "Показывает WASD, пробел и клики", 6, 76, true),
	ARMOR(Tab.HUD, "Броня", "Прочность брони и предмета в руке", 6, 160, true),
	EFFECTS(Tab.HUD, "Эффекты", "Сколько ещё действуют эффекты", 320, 6, true),
	ISLAND(Tab.HUD, "Island", "Плашка сверху: ник и FPS", 0, 0, true),
	INFO(Tab.HUD, "FPS и пинг", "Показывает FPS и пинг", 6, 6, true),
	COORDS(Tab.HUD, "Координаты", "Где ты и куда смотришь", 6, 24, true),
	CLOCK(Tab.HUD, "Время суток", "Сколько осталось до ночи или утра", 6, 56, true),
	COOLDOWNS(Tab.HUD, "Cooldowns", "Перезарядка предметов в хотбаре", 320, 60, true),
	TARGET_HUD(Tab.HUD, "TargetHUD", "Ник и здоровье того, на кого смотришь", 260, 150, true),
	KEYBINDS(Tab.HUD, "Keybinds", "Клавиша меню на экране", 320, 100, false),
	TOTEM(Tab.UTILS, "Totem Sounds", "Звук тотема. ПКМ - выбрать файл", 0, 0, false),
	SPRINT(Tab.UTILS, "Sprint", "Бежишь сам, когда идёшь вперёд", 0, 0, false),
	HIT_SOUND(Tab.UTILS, "HitSound", "Звук, когда попадаешь", 0, 0, false),
	SHULKER(Tab.UTILS, "ShulkerPreview", "Всё содержимое шалкера в подсказке", 0, 0, false),
	STREAMER(Tab.UTILS, "StreamerMode", "Прячет твой ник на экране", 0, 0, false),
	AUTO_RESPAWN(Tab.UTILS, "AutoRespawn", "Возрождает через секунду после смерти", 0, 0, false);

	public enum Tab { RENDER, HUD, UTILS, SETUP }

	public final Tab tab;
	public final String title;
	public final String about;
	public boolean enabled;
	public int x;
	public int y;
	public int width = 60;
	public int height = 16;

	Module(Tab tab, String title, String about, int x, int y, boolean enabled) {
		this.tab = tab;
		this.title = title;
		this.about = about;
		this.x = x;
		this.y = y;
		this.enabled = enabled;
	}
}
