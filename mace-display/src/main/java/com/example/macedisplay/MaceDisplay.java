package com.example.macedisplay;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.Locale;

public class MaceDisplay implements ClientModInitializer {
	private static final EquipmentSlot[] ARMOR_SLOTS = {
		EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
	};

	// ---- Fall tracking (sampled once per client tick, like SkyVision) ----
	/** player.fallDistance at the moment the current fall started counting (landing, apex or mace hit). */
	private double baseline = 0.0;
	/** Fall distance shown on the HUD: player.fallDistance minus the baseline. */
	private double trackedFall = 0.0;
	private boolean airborne = false;

	// Last computed lines, kept so they can linger after landing.
	private final String[] lineText = new String[2];
	private final int[] lineColor = new int[2];
	private boolean hasSnapshot = false;
	private long lastActive = 0L;

	@Override
	public void onInitializeClient() {
		Config.load();

		ClientTickEvents.END_CLIENT_TICK.register(this::tick);

		// A mace smash resets your fall: start counting again from this moment.
		AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
			Minecraft mc = Minecraft.getInstance();
			LocalPlayer me = mc.player;
			if (me != null && player == me && entity instanceof LivingEntity
				&& me.getMainHandItem().is(Items.MACE)
				&& !me.isFallFlying()
				&& trackedFall > 1.5) {
				resetFall(me);
				hasSnapshot = false;
			}
			return InteractionResult.PASS;
		});

		HudElementRegistry.attachElementAfter(
			VanillaHudElements.CROSSHAIR,
			Identifier.fromNamespaceAndPath("macedisplay", "mace"),
			this::render
		);
	}

	private void resetFall(LocalPlayer player) {
		baseline = player.fallDistance;
		trackedFall = 0.0;
	}

	/**
	 * Fall distance comes from player.fallDistance, the same value SkyVision reads each tick.
	 * On top of that the count restarts whenever your fall momentum stops:
	 * landing, water/lava, climbing, gliding, creative flight, or no longer moving downward
	 * (for example the top of a wind charge launch). Vanilla only zeroes fallDistance in some of these.
	 */
	private void tick(Minecraft mc) {
		LocalPlayer player = mc.player;
		if (player == null) {
			baseline = 0.0;
			trackedFall = 0.0;
			airborne = false;
			hasSnapshot = false;
			return;
		}

		double raw = player.fallDistance;
		if (raw < baseline) {
			baseline = raw; // vanilla reset the value
		}

		boolean momentumStopped = player.onGround()
			|| player.isInWater()
			|| player.isInLava()
			|| player.onClimbable()
			|| player.isFallFlying()
			|| player.getAbilities().flying
			|| player.getDeltaMovement().y >= 0.0;
		if (momentumStopped) {
			baseline = raw;
		}

		trackedFall = Math.max(0.0, raw - baseline);
		airborne = !player.onGround();
	}

	private void render(GuiGraphics g, DeltaTracker delta) {
		Config cfg = Config.get();
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null || mc.options.hideGui) {
			return;
		}

		renderPitch(g, mc, player, cfg);
		if (!cfg.enabled) {
			return;
		}

		long now = System.currentTimeMillis();
		boolean holdingMace = player.getMainHandItem().is(Items.MACE);
		boolean eligible = (holdingMace || !cfg.onlyWithMace) && !player.isFallFlying() && !player.isSpectator();
		double fall = trackedFall;

		// Same visibility rule as SkyVision: while airborne or while there is fall distance.
		if (eligible && (airborne || fall > 0.0) && fall >= cfg.minHeight && fall > 0.0) {
			build(cfg, mc, player, holdingMace, fall);
			hasSnapshot = true;
			lastActive = now;
		} else if (!(eligible && hasSnapshot && now - lastActive <= cfg.lingerMs)) {
			hasSnapshot = false;
			return;
		}

		float scale = cfg.size / 100.0f;
		float px = g.guiWidth() / 2.0f + cfg.x;
		float py = g.guiHeight() / 2.0f + cfg.y;
		Font font = mc.font;

		g.pose().pushMatrix();
		g.pose().translate(px, py);
		g.pose().scale(scale, scale);
		for (int i = 0; i < 2; i++) {
			String text = lineText[i];
			if (text == null) {
				continue;
			}
			g.drawString(font, text, -font.width(text) / 2, -4 + i * 11, 0xFF000000 | (lineColor[i] & 0xFFFFFF), true);
		}
		g.pose().popMatrix();
	}

	/** Elytra pitch in degrees (positive = looking down), drawn only while gliding. */
	private void renderPitch(GuiGraphics g, Minecraft mc, LocalPlayer player, Config cfg) {
		if (!cfg.showPitch || !player.isFallFlying()) {
			return;
		}
		String value = String.format(Locale.ROOT, "%.1f", player.getXRot());
		String text = cfg.pitchBrackets ? "[ " + value + " ]" : value;

		float scale = cfg.pitchSize / 100.0f;
		float px = g.guiWidth() / 2.0f + cfg.pitchX;
		float py = g.guiHeight() / 2.0f + cfg.pitchY;
		Font font = mc.font;

		g.pose().pushMatrix();
		g.pose().translate(px, py);
		g.pose().scale(scale, scale);
		g.drawString(font, text, -font.width(text) / 2, -4, 0xFF000000 | (cfg.pitchColor & 0xFFFFFF), true);
		g.pose().popMatrix();
	}

	/** Fills lineText/lineColor: line 0 = height, line 1 = totem pop prediction. */
	private void build(Config cfg, Minecraft mc, LocalPlayer player, boolean holdingMace, double fall) {
		String height = String.format(Locale.ROOT, cfg.hundredths ? "%.2f" : "%.1f", fall);
		double shown = Double.parseDouble(height);
		lineText[0] = cfg.brackets ? "[ " + height + " ]" : height;
		lineColor[0] = shown >= cfg.highFrom ? cfg.highColor : shown >= cfg.middleFrom ? cfg.middleColor : cfg.lowColor;

		lineText[1] = null;
		boolean canSmash = fall > 1.5;
		if (!cfg.showTotemPop || !holdingMace || !canSmash) {
			return;
		}
		HitResult hit = mc.hitResult;
		if (!(hit instanceof EntityHitResult entityHit) || !(entityHit.getEntity() instanceof Player target) || target == player) {
			return;
		}

		double damage = predictDamage(player, target, fall);
		double health = target.getHealth() + target.getAbsorptionAmount();
		boolean lethal = damage >= health;
		boolean hasTotem = target.getMainHandItem().is(Items.TOTEM_OF_UNDYING)
			|| target.getOffhandItem().is(Items.TOTEM_OF_UNDYING);

		String label;
		int color;
		if (lethal && hasTotem) {
			label = "POP";
			color = cfg.popColor;
		} else if (lethal) {
			label = "KILL";
			color = cfg.killColor;
		} else if (cfg.showNoPop) {
			label = "NO POP";
			color = cfg.noPopColor;
		} else {
			return;
		}
		if (cfg.showDamage) {
			label = label + " " + String.format(Locale.ROOT, "%.1f", damage);
		}
		lineText[1] = cfg.brackets ? "[ " + label + " ]" : label;
		lineColor[1] = color;
	}

	/**
	 * Estimated damage of a full-charge smash attack against the target, after armor,
	 * Breach, Resistance and Protection. Shields and other external effects are ignored.
	 */
	private static double predictDamage(LocalPlayer me, Player target, double fall) {
		ItemStack mace = me.getMainHandItem();

		double raw = me.getAttributeValue(Attributes.ATTACK_DAMAGE);
		raw += Math.min(fall, 3.0) * 4.0
			+ Math.min(Math.max(fall - 3.0, 0.0), 5.0) * 2.0
			+ Math.max(fall - 8.0, 0.0);
		raw += 0.5 * enchantLevel(me, mace, Enchantments.DENSITY) * fall;

		// Armor (vanilla formula), with Breach reducing armor effectiveness by 15% per level.
		double armor = target.getAttributeValue(Attributes.ARMOR);
		double toughness = target.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
		double f = 2.0 + toughness / 4.0;
		double g = Mth.clamp(armor - raw / f, armor * 0.2, 20.0);
		double effectiveness = g / 25.0 - 0.15 * enchantLevel(me, mace, Enchantments.BREACH);
		effectiveness = Mth.clamp(effectiveness, 0.0, 1.0);
		double damage = raw * (1.0 - effectiveness);

		// Resistance effect.
		MobEffectInstance resistance = target.getEffect(MobEffects.RESISTANCE);
		if (resistance != null) {
			int reduction = (resistance.getAmplifier() + 1) * 5;
			damage = Math.max(damage * (25 - reduction) / 25.0, 0.0);
		}

		// Protection enchantment on worn armor (1 point per level, capped at 20).
		int protection = 0;
		for (EquipmentSlot slot : ARMOR_SLOTS) {
			protection += enchantLevel(me, target.getItemBySlot(slot), Enchantments.PROTECTION);
		}
		damage *= 1.0 - Math.min(protection, 20) / 25.0;

		return damage;
	}

	private static int enchantLevel(LocalPlayer me, ItemStack stack, ResourceKey<Enchantment> key) {
		if (stack.isEmpty()) {
			return 0;
		}
		try {
			Holder<Enchantment> holder = me.level().registryAccess()
				.lookupOrThrow(Registries.ENCHANTMENT)
				.getOrThrow(key);
			return EnchantmentHelper.getItemEnchantmentLevel(holder, stack);
		} catch (RuntimeException e) {
			return 0;
		}
	}
}
