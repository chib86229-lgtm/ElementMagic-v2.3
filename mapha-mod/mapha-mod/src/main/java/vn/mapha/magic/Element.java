package vn.mapha.magic;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;

/** 6 nguyên tố và bảng khắc chế gộp từ các file thiết kế. */
public enum Element {
	LUA("lua", "Lửa", 0xFF5A1F, MagicRarity.HIEM, 5),
	BANG("bang", "Băng", 0x7FDFFF, MagicRarity.SU_THI, 5),
	NUOC("nuoc", "Nước", 0x2F7BFF, MagicRarity.SU_THI, 5),
	CAY("cay", "Cây", 0x4CD14C, MagicRarity.PHO_THONG, 5),
	DAT("dat", "Đất", 0xA9743F, MagicRarity.PHO_THONG, 5),
	LOI("loi", "Lôi", 0xFFE94A, MagicRarity.HUYEN_THOAI, 6);

	public final String id;
	public final String vi;
	public final int color;
	public final MagicRarity rarity;
	public final int skillCount;
	private Set<Element> beats = EnumSet.noneOf(Element.class);

	static {
		LUA.beats = EnumSet.of(CAY, BANG);
		BANG.beats = EnumSet.of(NUOC, CAY);
		NUOC.beats = EnumSet.of(LUA, DAT);
		CAY.beats = EnumSet.of(NUOC, DAT);
		DAT.beats = EnumSet.of(LUA, LOI);
		LOI.beats = EnumSet.of(NUOC, CAY);
	}

	Element(String id, String vi, int color, MagicRarity rarity, int skillCount) {
		this.id = id;
		this.vi = vi;
		this.color = color;
		this.rarity = rarity;
		this.skillCount = skillCount;
	}

	public boolean beats(Element other) {
		return other != null && beats.contains(other);
	}

	public Set<Element> beatsSet() {
		return beats;
	}

	/** x1.5 khi khắc chế, x0.5 khi bị khắc chế, còn lại x1. */
	public static float multiplier(Element attacker, Element defender) {
		if (attacker == null || defender == null) return 1.0f;
		if (attacker.beats(defender)) return 1.5f;
		if (defender.beats(attacker)) return 0.5f;
		return 1.0f;
	}

	public static Element byId(String id) {
		for (Element e : values()) if (e.id.equals(id)) return e;
		return null;
	}

	public static Element[] ofRarity(MagicRarity r) {
		return Arrays.stream(values()).filter(e -> e.rarity == r).toArray(Element[]::new);
	}
}
