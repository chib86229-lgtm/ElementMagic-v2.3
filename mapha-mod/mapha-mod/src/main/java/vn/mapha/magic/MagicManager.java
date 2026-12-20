package vn.mapha.magic;

import java.util.Random;
import java.util.UUID;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

/**
 * Quy tắc mod (file "nguyên tắc mod"):
 *  - Vừa vào thế giới: random 20% không có ma pháp, 80% có (độ hiếm 60/40/10/2/0.1).
 *  - Cấp ma pháp = 1 + (cấp kinh nghiệm Minecraft / 5)  -> mỗi 5 cấp kinh nghiệm là 1 level.
 *  - Mỗi level tăng máu tối đa và mana tối đa.
 */
public final class MagicManager {
	public static final String MOD_ID = "mapha";
	public static final double CHANCE_NO_MAGIC = 0.20;
	private static final Random RND = new Random();
	private static final Identifier HP_MOD = Identifier.of(MOD_ID, "level_health");
	private static final Identifier KB_MOD = Identifier.of(MOD_ID, "ice_knockback_resist");

	private MagicManager() {}

	public static MagicData get(MinecraftServer server, UUID id) {
		return MagicState.get(server).players.computeIfAbsent(id, k -> new MagicData());
	}

	public static MagicData get(ServerPlayerEntity p) {
		return get(p.getServer(), p.getUuid());
	}

	/** Cấp ma pháp: mỗi 5 cấp kinh nghiệm = 1 level. */
	public static int level(int xpLevel) {
		return 1 + Math.max(0, xpLevel) / 5;
	}

	public static int level(ServerPlayerEntity p) {
		return level(p.experienceLevel);
	}

	public static double maxMana(MagicData d, int level) {
		return (100 + 15.0 * (level - 1)) * d.rarity.manaMult;
	}

	public static double maxMana(ServerPlayerEntity p) {
		return maxMana(get(p), level(p));
	}

	public static double regenPerSecond(double maxMana) {
		return 3 + maxMana * 0.02;
	}

	public static float levelScale(int level) {
		return 1f + 0.04f * (level - 1);
	}

	public static void rollIfNeeded(ServerPlayerEntity p) {
		MagicData d = get(p);
		if (!d.rolled) reroll(p, d);
	}

	public static void reroll(ServerPlayerEntity p, MagicData d) {
		d.rolled = true;
		if (RND.nextDouble() < CHANCE_NO_MAGIC) {
			d.hasMagic = false;
			d.mask = 0;
			d.mana = 0;
			d.dirty = true;
			p.sendMessage(Text.literal("✦ Bạn sinh ra không có ma pháp... nhưng số phận vẫn còn nhiều điều bất ngờ.").formatted(Formatting.GRAY), false);
			return;
		}
		d.hasMagic = true;
		d.rarity = MagicRarity.roll(RND);
		if (d.rarity == MagicRarity.VO_DICH) {
			d.mask = (1 << Element.values().length) - 1;
			d.active = RND.nextInt(Element.values().length);
		} else {
			Element[] pool = Element.ofRarity(d.rarity);
			Element e = pool[RND.nextInt(pool.length)];
			d.mask = 1 << e.ordinal();
			d.active = e.ordinal();
		}
		d.mana = maxMana(d, level(p));
		d.dirty = true;
		announce(p, d);
	}

	/** Dùng cho lệnh admin. */
	public static void setElement(ServerPlayerEntity p, MagicData d, Element e) {
		d.hasMagic = true;
		d.rolled = true;
		d.mask = 1 << e.ordinal();
		d.active = e.ordinal();
		d.rarity = e.rarity;
		d.mana = maxMana(d, level(p));
		d.dirty = true;
	}

	public static void setAll(ServerPlayerEntity p, MagicData d) {
		d.hasMagic = true;
		d.rolled = true;
		d.mask = (1 << Element.values().length) - 1;
		d.rarity = MagicRarity.VO_DICH;
		d.mana = maxMana(d, level(p));
		d.dirty = true;
	}

	private static void announce(ServerPlayerEntity p, MagicData d) {
		Element e = d.activeElement();
		String name = d.rarity == MagicRarity.VO_DICH ? "VẠN NGUYÊN (MỌI NGUYÊN TỐ)" : "MA PHÁP " + e.vi.toUpperCase();
		p.sendMessage(Text.literal("═══════════════════════════").withColor(d.rarity.color), false);
		p.sendMessage(Text.literal("  ✦ BẠN THỨC TỈNH " + name + " ✦").withColor(d.rarity.color).formatted(Formatting.BOLD), false);
		p.sendMessage(Text.literal("  Độ hiếm: " + d.rarity.vi).withColor(d.rarity.color), false);
		p.sendMessage(Text.literal("  Nhấn K mở Bảng Ma Pháp • Z X C V B N dùng chiêu • G đổi nguyên tố").formatted(Formatting.GRAY), false);
		p.sendMessage(Text.literal("═══════════════════════════").withColor(d.rarity.color), false);
		p.getServerWorld().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 1f, 1f);
	}

	public static boolean consumeMana(ServerPlayerEntity p, double amount) {
		MagicData d = get(p);
		if (d.mana + 1e-6 < amount) return false;
		d.mana -= amount;
		d.dirty = true;
		return true;
	}

	public static void drainMana(ServerPlayerEntity p, double amount) {
		MagicData d = get(p);
		if (!d.hasMagic) return;
		d.mana = Math.max(0, d.mana - amount);
		d.dirty = true;
	}

	public static void restoreMana(ServerPlayerEntity p, double amount) {
		MagicData d = get(p);
		d.mana = Math.min(maxMana(d, level(p)), d.mana + amount);
		d.dirty = true;
	}

	/** Gọi mỗi tick cho từng người chơi. */
	public static void tick(ServerPlayerEntity p) {
		MagicData d = get(p);
		if (!d.hasMagic) {
			if (p.age % 40 == 0) applyPassives(p, d);
			return;
		}
		double max = maxMana(d, level(p));
		if (d.mana < max) {
			d.mana = Math.min(max, d.mana + regenPerSecond(max) / 20.0);
			d.dirty = true;
		} else if (d.mana > max + 0.01) {
			d.mana = max;
			d.dirty = true;
		}
		if (p.age % 20 == 0) applyPassives(p, d);
	}

	/** Máu theo level, kháng lửa (Lửa), kháng đẩy lùi (Băng). */
	public static void applyPassives(ServerPlayerEntity p, MagicData d) {
		EntityAttributeInstance hp = p.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
		if (hp != null) {
			double bonus = d.hasMagic ? 2.0 * (level(p) - 1) : 0;
			EntityAttributeModifier old = hp.getModifier(HP_MOD);
			if ((old == null && bonus > 0) || (old != null && old.value() != bonus)) {
				hp.removeModifier(HP_MOD);
				if (bonus > 0) hp.addPersistentModifier(new EntityAttributeModifier(HP_MOD, bonus, EntityAttributeModifier.Operation.ADD_VALUE));
			}
		}
		EntityAttributeInstance kb = p.getAttributeInstance(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE);
		if (kb != null) {
			boolean ice = d.hasMagic && d.activeElement() == Element.BANG;
			boolean has = kb.hasModifier(KB_MOD);
			if (ice && !has) kb.addPersistentModifier(new EntityAttributeModifier(KB_MOD, 0.7, EntityAttributeModifier.Operation.ADD_VALUE));
			else if (!ice && has) kb.removeModifier(KB_MOD);
		}
		if (d.hasMagic && d.activeElement() == Element.LUA) {
			p.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 60, 0, true, false, false));
			if (p.isOnFire()) p.extinguish();
		}
	}
}
