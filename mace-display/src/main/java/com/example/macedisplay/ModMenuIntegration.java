package com.example.macedisplay;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ModMenuIntegration implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return this::createScreen;
	}

	private Screen createScreen(Screen parent) {
		Config cfg = Config.get();

		ConfigBuilder builder = ConfigBuilder.create()
			.setParentScreen(parent)
			.setTitle(Component.literal("Mace Display"))
			.setSavingRunnable(Config::save);

		ConfigEntryBuilder eb = builder.entryBuilder();

		// ---------- General ----------
		ConfigCategory general = builder.getOrCreateCategory(Component.literal("General"));

		general.addEntry(eb.startBooleanToggle(Component.literal("Enabled (fall height display)"), cfg.enabled)
			.setDefaultValue(true).setSaveConsumer(v -> cfg.enabled = v).build());
		general.addEntry(eb.startBooleanToggle(Component.literal("Totem pop prediction (POP / KILL / NO POP)"), cfg.showTotemPop)
			.setDefaultValue(true).setSaveConsumer(v -> cfg.showTotemPop = v).build());
		general.addEntry(eb.startBooleanToggle(Component.literal("Only while holding a mace"), cfg.onlyWithMace)
			.setDefaultValue(true).setSaveConsumer(v -> cfg.onlyWithMace = v).build());
		general.addEntry(eb.startBooleanToggle(Component.literal("Show hundredths"), cfg.hundredths)
			.setDefaultValue(true).setSaveConsumer(v -> cfg.hundredths = v).build());
		general.addEntry(eb.startBooleanToggle(Component.literal("Show brackets"), cfg.brackets)
			.setDefaultValue(true).setSaveConsumer(v -> cfg.brackets = v).build());

		general.addEntry(eb.startColorField(Component.literal("High color"), cfg.highColor)
			.setDefaultValue(0x55FF55).setSaveConsumer(v -> cfg.highColor = v).build());
		general.addEntry(eb.startDoubleField(Component.literal("High color starts at (blocks)"), cfg.highFrom)
			.setMin(0.0).setMax(60.0).setDefaultValue(8.0).setSaveConsumer(v -> cfg.highFrom = v).build());
		general.addEntry(eb.startColorField(Component.literal("Middle color"), cfg.middleColor)
			.setDefaultValue(0xFFAA00).setSaveConsumer(v -> cfg.middleColor = v).build());
		general.addEntry(eb.startDoubleField(Component.literal("Middle color starts at (blocks)"), cfg.middleFrom)
			.setMin(0.0).setMax(60.0).setDefaultValue(3.0).setSaveConsumer(v -> cfg.middleFrom = v).build());
		general.addEntry(eb.startColorField(Component.literal("Low color"), cfg.lowColor)
			.setDefaultValue(0xFF5555).setSaveConsumer(v -> cfg.lowColor = v).build());

		general.addEntry(eb.startDoubleField(Component.literal("Show from height (blocks)"), cfg.minHeight)
			.setMin(0.0).setMax(30.0).setDefaultValue(1.5).setSaveConsumer(v -> cfg.minHeight = v).build());
		general.addEntry(eb.startIntSlider(Component.literal("Keep showing after landing"), cfg.lingerMs, 0, 3000)
			.setDefaultValue(0)
			.setTextGetter(v -> Component.literal(v + " ms"))
			.setSaveConsumer(v -> cfg.lingerMs = v).build());

		general.addEntry(eb.startIntSlider(Component.literal("Size"), cfg.size, 50, 500)
			.setDefaultValue(100)
			.setTextGetter(v -> Component.literal(v + "%"))
			.setSaveConsumer(v -> cfg.size = v).build());
		general.addEntry(eb.startIntSlider(Component.literal("X position"), cfg.x, -500, 500)
			.setDefaultValue(0)
			.setTextGetter(v -> Component.literal(String.valueOf(v)))
			.setSaveConsumer(v -> cfg.x = v).build());
		general.addEntry(eb.startIntSlider(Component.literal("Y position"), cfg.y, -300, 300)
			.setDefaultValue(30)
			.setTextGetter(v -> Component.literal(String.valueOf(v)))
			.setSaveConsumer(v -> cfg.y = v).build());

		// ---------- Totem pop ----------
		ConfigCategory pop = builder.getOrCreateCategory(Component.literal("Totem Pop"));

		pop.addEntry(eb.startBooleanToggle(Component.literal("Show \"NO POP\" when the hit is not lethal"), cfg.showNoPop)
			.setDefaultValue(true).setSaveConsumer(v -> cfg.showNoPop = v).build());
		pop.addEntry(eb.startBooleanToggle(Component.literal("Show predicted damage"), cfg.showDamage)
			.setDefaultValue(true).setSaveConsumer(v -> cfg.showDamage = v).build());
		pop.addEntry(eb.startColorField(Component.literal("POP color (lethal, they hold a totem)"), cfg.popColor)
			.setDefaultValue(0x55FFFF).setSaveConsumer(v -> cfg.popColor = v).build());
		pop.addEntry(eb.startColorField(Component.literal("KILL color (lethal, no totem)"), cfg.killColor)
			.setDefaultValue(0xFF5555).setSaveConsumer(v -> cfg.killColor = v).build());
		pop.addEntry(eb.startColorField(Component.literal("NO POP color"), cfg.noPopColor)
			.setDefaultValue(0xAAAAAA).setSaveConsumer(v -> cfg.noPopColor = v).build());

		// ---------- Elytra pitch ----------
		ConfigCategory pitch = builder.getOrCreateCategory(Component.literal("Elytra Pitch"));

		pitch.addEntry(eb.startBooleanToggle(Component.literal("Show elytra pitch"), cfg.showPitch)
			.setDefaultValue(true).setSaveConsumer(v -> cfg.showPitch = v).build());
		pitch.addEntry(eb.startBooleanToggle(Component.literal("Show brackets"), cfg.pitchBrackets)
			.setDefaultValue(true).setSaveConsumer(v -> cfg.pitchBrackets = v).build());
		pitch.addEntry(eb.startColorField(Component.literal("Color"), cfg.pitchColor)
			.setDefaultValue(0xFFFFFF).setSaveConsumer(v -> cfg.pitchColor = v).build());
		pitch.addEntry(eb.startIntSlider(Component.literal("Size"), cfg.pitchSize, 50, 500)
			.setDefaultValue(100)
			.setTextGetter(v -> Component.literal(v + "%"))
			.setSaveConsumer(v -> cfg.pitchSize = v).build());
		pitch.addEntry(eb.startIntSlider(Component.literal("X position"), cfg.pitchX, -500, 500)
			.setDefaultValue(0)
			.setTextGetter(v -> Component.literal(String.valueOf(v)))
			.setSaveConsumer(v -> cfg.pitchX = v).build());
		pitch.addEntry(eb.startIntSlider(Component.literal("Y position"), cfg.pitchY, -300, 300)
			.setDefaultValue(30)
			.setTextGetter(v -> Component.literal(String.valueOf(v)))
			.setSaveConsumer(v -> cfg.pitchY = v).build());

		return builder.build();
	}
}
