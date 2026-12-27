package com.massivecraft.creativegates.entity;

import com.massivecraft.creativegates.Perm;
import com.massivecraft.creativegates.gate.GateOrientation;
import com.massivecraft.creativegates.gate.fill.GateType;
import com.massivecraft.creativegates.gate.fill.GateTypeResolve;
import com.massivecraft.creativegates.gate.fill.ParticleGateType;
import com.massivecraft.creativegates.gate.fill.SupportedGateType;
import com.massivecraft.massivecore.collections.MassiveSet;
import com.massivecraft.massivecore.command.editor.annotation.EditorName;
import com.massivecraft.massivecore.store.Entity;
import com.massivecraft.massivecore.util.MUtil;
import com.massivecraft.massivecore.util.PermissionUtil;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.permissions.PermissionDefault;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@EditorName("config")
public class MConf extends Entity<MConf>
{
	// -------------------------------------------- //
	// META
	// -------------------------------------------- //
	
	protected static transient MConf i;
	public static MConf get() { return i; }
	
	@Override
	public MConf load(MConf that)
	{
		super.load(that);
		this.allowedGateTypes = sanitizeGateTypeIds(this.allowedGateTypes, false);
		this.allowedHorizontalGateTypes = sanitizeGateTypeIds(this.allowedHorizontalGateTypes, true);
		this.allowedGateParticleTypes = ParticleGateType.sanitizeIds(this.allowedGateParticleTypes);
		this.allowedHorizontalGateParticleTypes = ParticleGateType.sanitizeIds(this.allowedHorizontalGateParticleTypes);
		this.normalizeParticleAmountConfig();
		this.updatePerms();
		return this;
	}
	
	// -------------------------------------------- //
	// VERSION
	// -------------------------------------------- //
	
	public int version = 1;
	
	// -------------------------------------------- //
	// FIELDS
	// -------------------------------------------- //

	private boolean enabled = true;
	public boolean isEnabled() { return this.enabled; }
	public void setEnabled(boolean enabled)
	{
		this.changed(this.enabled, enabled);
		this.enabled = enabled;
	}

	// Aliases
	private Set<String> aliasesCg = MUtil.set("cg", "creativegates", "creativegate");
	public Set<String> getAliasesCg() { return this.aliasesCg; }
	public void setAliasesCg(Set<String> aliasesCg) { this.aliasesCg = aliasesCg; }
	
	private Set<String> aliasesCgWorld = MUtil.set("world");
	public Set<String> getAliasesCgWorld() { return this.aliasesCgWorld; }
	public void setAliasesCgWorld(Set<String> aliasesCgWorld) { this.aliasesCgWorld = aliasesCgWorld; }

	private Set<String> aliasesCgWorldList = MUtil.set("list");
	public Set<String> getAliasesCgWorldList() { return this.aliasesCgWorldList; }
	public void setAliasesCgWorldList(Set<String> aliasesCgWorldList) { this.aliasesCgWorldList = aliasesCgWorldList; }
	
	private Set<String> aliasesCgWorldDelete = MUtil.set("delete");
	public Set<String> getAliasesCgWorldDelete() { return this.aliasesCgWorldDelete; }
	public void setAliasesCgWorldDelete(Set<String> aliasesCgWorldDelete) { this.aliasesCgWorldDelete = aliasesCgWorldDelete; }
	
	private Set<String> aliasesCgConfig = MUtil.set("config");
	public Set<String> getAliasesCgConfig() { return this.aliasesCgConfig; }
	public void setAliasesCgConfig(Set<String> aliasesCgConfig) { this.aliasesCgConfig = aliasesCgConfig; }

	private Set<String> aliasesCgVersion = MUtil.set("v", "version");
	public Set<String> getAliasesCgVersion() { return this.aliasesCgVersion; }
	public void setAliasesCgVersion(Set<String> aliasesCgVersion) { this.aliasesCgVersion = aliasesCgVersion; }
	
	private Set<String> aliasesCgInspect = MUtil.set("inspect", "view", "show");
	public Set<String> getAliasesCgInspect() { return this.aliasesCgInspect; }
	public void setAliasesCgInspect(Set<String> aliasesCgInspect) { this.aliasesCgInspect = aliasesCgInspect; }
	
	private Set<String> aliasesCgManage = MUtil.set("manage");
	public Set<String> getAliasesCgManage() { return this.aliasesCgManage; }
	public void setAliasesCgManage(Set<String> aliasesCgManage) { this.aliasesCgManage = aliasesCgManage; }
	
	private Set<String> aliasesCgManageSet = MUtil.set("set");
	public Set<String> getAliasesCgManageSet() { return this.aliasesCgManageSet; }
	public void setAliasesCgManageSet(Set<String> aliasesCgManageSet) { this.aliasesCgManageSet = aliasesCgManageSet; }
	
	private Set<String> aliasesCgManageFill = MUtil.set("fill");
	public Set<String> getAliasesCgManageFill() { return this.aliasesCgManageFill; }
	public void setAliasesCgManageFill(Set<String> aliasesCgManageFill) { this.aliasesCgManageFill = aliasesCgManageFill; }
	
	private Set<String> aliasesCgManageScope = MUtil.set("scope");
	public Set<String> getAliasesCgManageScope() { return this.aliasesCgManageScope; }
	public void setAliasesCgManageScope(Set<String> aliasesCgManageScope) { this.aliasesCgManageScope = aliasesCgManageScope; }
	
	private Set<String> aliasesCgManageReorder = MUtil.set("reorder", "order", "chain");
	public Set<String> getAliasesCgManageReorder() { return this.aliasesCgManageReorder; }
	public void setAliasesCgManageReorder(Set<String> aliasesCgManageReorder) { this.aliasesCgManageReorder = aliasesCgManageReorder; }
	
	private Set<String> aliasesCgManageTransferNetwork = MUtil.set("transfernetwork", "movenetwork");
	public Set<String> getAliasesCgManageTransferNetwork() { return this.aliasesCgManageTransferNetwork; }
	public void setAliasesCgManageTransferNetwork(Set<String> aliasesCgManageTransferNetwork) { this.aliasesCgManageTransferNetwork = aliasesCgManageTransferNetwork; }
	
	private Set<String> aliasesCgManageAccess = MUtil.set("access");
	public Set<String> getAliasesCgManageAccess() { return this.aliasesCgManageAccess; }
	public void setAliasesCgManageAccess(Set<String> aliasesCgManageAccess) { this.aliasesCgManageAccess = aliasesCgManageAccess; }
	
	private Set<String> aliasesCgManageNetwork = MUtil.set("network", "rename", "name");
	public Set<String> getAliasesCgManageNetwork() { return this.aliasesCgManageNetwork; }
	public void setAliasesCgManageNetwork(Set<String> aliasesCgManageNetwork) { this.aliasesCgManageNetwork = aliasesCgManageNetwork; }
	
	private Set<String> aliasesCgPerm = MUtil.set("perm", "perms");
	public Set<String> getAliasesCgPerm() { return this.aliasesCgPerm; }
	public void setAliasesCgPerm(Set<String> aliasesCgPerm) { this.aliasesCgPerm = aliasesCgPerm; }

	private Set<String> aliasesCgScope = MUtil.set("createscope", "scope");
	public Set<String> getAliasesCgScope() { return this.aliasesCgScope; }
	public void setAliasesCgScope(Set<String> aliasesCgScope) { this.aliasesCgScope = aliasesCgScope; }
	
	private Set<String> aliasesCgOverride = MUtil.set("override", "admin");
	public Set<String> getAliasesCgOverride() { return this.aliasesCgOverride; }
	public void setAliasesCgOverride(Set<String> aliasesCgOverride) { this.aliasesCgOverride = aliasesCgOverride; }
	
	private Set<String> aliasesCgTool = MUtil.set("tool", "tooltoggle", "toggletool");
	public Set<String> getAliasesCgTool() { return this.aliasesCgTool; }
	public void setAliasesCgTool(Set<String> aliasesCgTool) { this.aliasesCgTool = aliasesCgTool; }

	public boolean teleportationSoundActive = true;
	public String teleportationSound = "ENTITY_GHAST_SHOOT";
	public float teleportationSoundVolume = 1.0f;
	public float teleportationSoundPitch = 1.0f;
	public boolean teleportationMessageActive = true;
	
	public Sound resolveTeleportationSound()
	{
		if (this.teleportationSound == null || this.teleportationSound.isEmpty())
		{
			return Sound.ENTITY_GHAST_SHOOT;
		}
		
		try
		{
			return Sound.valueOf(this.teleportationSound.trim().toUpperCase());
		}
		catch (IllegalArgumentException ex)
		{
			return Sound.ENTITY_GHAST_SHOOT;
		}
	}
	
	public PermissionDefault permissionDefaultCreate = PermissionDefault.TRUE;
	public PermissionDefault permissionDefaultSetGateFill = PermissionDefault.TRUE;
	public PermissionDefault permissionDefaultSetFillParticleCount = PermissionDefault.TRUE;
	public PermissionDefault permissionDefaultUse = PermissionDefault.TRUE;
	
	public boolean verboseCreatePermission = true;
	public boolean verboseSetGateFillPermission = false;
	public boolean verboseSetFillParticleCountPermission = false;
	public boolean verboseUsePermission = true;

	public void updatePerms()
	{
		PermissionUtil.getPermission(false, true, Perm.CREATE.getId(), "create a gate", this.permissionDefaultCreate);
		PermissionUtil.getPermission(false, true, Perm.SET_GATE_FILL.getId(), "choose gate fill when creating or managing", this.permissionDefaultSetGateFill);
		PermissionUtil.getPermission(false, true, Perm.SET_FILL_PARTICLE_COUNT.getId(), "choose particle fill amount when creating or managing", this.permissionDefaultSetFillParticleCount);
		PermissionUtil.getPermission(false, true, Perm.USE.getId(), "use a gate", this.permissionDefaultUse);
	}

	// -------------------------------------------- //
	// FIELDS
	// -------------------------------------------- //

	/**
	 * Vertical gate <em>block</em> fill allow-list as config ids ({@link SupportedGateType} names
	 * or material names). Particle fills use {@link #getAllowedGateParticleTypes()} instead.
	 * Resolved via {@link GateTypeResolve}.
	 */
	private Set<String> allowedGateTypes = MUtil.set(
		SupportedGateType.NETHER_PORTAL.name(),
		SupportedGateType.END_GATEWAY.name(),
		SupportedGateType.WATER.name(),
		SupportedGateType.LAVA.name(),
		Material.POWDER_SNOW.name(),
		Material.ICE.name(),
		Material.SCULK.name(),
		// ItemDisplay face-attached fills (see GateFillDisplayUtil). Strings avoid enum coupling.
		"SCULK_VEIN",
		"RESIN_CLUMP",
		"VINE",
		"WEEPING_VINES",
		"TWISTING_VINES",
		"PALE_HANGING_MOSS"
		// LEAF_LITTER (26.3): listed in GateFillDisplayUtil for ItemDisplay, but omitted here until
		// sanitizeGateTypeIds won't strip it on older runtimes / min version is ≥ 26.3.
	);
	public Set<String> getAllowedGateTypes() { return new LinkedHashSet<>(this.allowedGateTypes); }
	public void setAllowedGateTypes(Set<String> allowedGateTypes)
	{
		Set<String> sanitized = sanitizeGateTypeIds(allowedGateTypes, false);
		this.changed(this.allowedGateTypes, sanitized);
		this.allowedGateTypes = sanitized;
	}

	/**
	 * Horizontal gate <em>block</em> fill allow-list as config ids (includes nether portal via
	 * BlockDisplay rotation; animation can freeze at some camera pitches). Particle fills use
	 * {@link #getAllowedHorizontalGateParticleTypes()}.
	 */
	private Set<String> allowedHorizontalGateTypes = MUtil.set(
		SupportedGateType.NETHER_PORTAL.name(),
		SupportedGateType.END_GATEWAY.name(),
		SupportedGateType.WATER.name(),
		SupportedGateType.LAVA.name(),
		Material.POWDER_SNOW.name(),
		Material.ICE.name(),
		Material.SCULK.name(),
		// ItemDisplay face-attached fills (see GateFillDisplayUtil). Strings avoid enum coupling.
		"SCULK_VEIN",
		"RESIN_CLUMP",
		"VINE",
		"WEEPING_VINES",
		"TWISTING_VINES",
		"PALE_HANGING_MOSS"
		// LEAF_LITTER (26.3): see vertical allow-list note / GateFillDisplayUtil TODO.
	);
	public Set<String> getAllowedHorizontalGateTypes() { return new LinkedHashSet<>(this.allowedHorizontalGateTypes); }
	public void setAllowedHorizontalGateTypes(Set<String> allowedHorizontalGateTypes)
	{
		Set<String> sanitized = sanitizeGateTypeIds(allowedHorizontalGateTypes, true);
		this.changed(this.allowedHorizontalGateTypes, sanitized);
		this.allowedHorizontalGateTypes = sanitized;
	}

	/**
	 * Vertical gate particle fill allow-list as {@code PARTICLE_*} (or bare enum) ids.
	 */
	private Set<String> allowedGateParticleTypes = ParticleGateType.defaultConfigIds();
	public Set<String> getAllowedGateParticleTypes() { return new LinkedHashSet<>(this.allowedGateParticleTypes); }
	public void setAllowedGateParticleTypes(Set<String> allowedGateParticleTypes)
	{
		Set<String> sanitized = ParticleGateType.sanitizeIds(allowedGateParticleTypes);
		this.changed(this.allowedGateParticleTypes, sanitized);
		this.allowedGateParticleTypes = sanitized;
	}

	/**
	 * Horizontal gate particle fill allow-list as {@code PARTICLE_*} (or bare enum) ids.
	 */
	private Set<String> allowedHorizontalGateParticleTypes = ParticleGateType.defaultConfigIds();
	public Set<String> getAllowedHorizontalGateParticleTypes() { return new LinkedHashSet<>(this.allowedHorizontalGateParticleTypes); }
	public void setAllowedHorizontalGateParticleTypes(Set<String> allowedHorizontalGateParticleTypes)
	{
		Set<String> sanitized = ParticleGateType.sanitizeIds(allowedHorizontalGateParticleTypes);
		this.changed(this.allowedHorizontalGateParticleTypes, sanitized);
		this.allowedHorizontalGateParticleTypes = sanitized;
	}

	/**
	 * Minimum particle-fill spawn count (slider floor).
	 */
	private int gateFillParticleAmountMin = 16;
	public int getGateFillParticleAmountMin() { return this.gateFillParticleAmountMin; }
	public void setGateFillParticleAmountMin(int gateFillParticleAmountMin)
	{
		this.gateFillParticleAmountMin = gateFillParticleAmountMin;
		this.normalizeParticleAmountConfig();
		this.changed();
	}
	
	/**
	 * Maximum particle-fill spawn count (slider ceiling).
	 */
	private int gateFillParticleAmountMax = 32;
	public int getGateFillParticleAmountMax() { return this.gateFillParticleAmountMax; }
	public void setGateFillParticleAmountMax(int gateFillParticleAmountMax)
	{
		this.gateFillParticleAmountMax = gateFillParticleAmountMax;
		this.normalizeParticleAmountConfig();
		this.changed();
	}
	
	/**
	 * Default particle-fill spawn count for new gates / players who cannot set amount.
	 */
	private int gateFillParticleAmountDefault = 16;
	public int getGateFillParticleAmountDefault() { return this.gateFillParticleAmountDefault; }
	public void setGateFillParticleAmountDefault(int gateFillParticleAmountDefault)
	{
		this.gateFillParticleAmountDefault = gateFillParticleAmountDefault;
		this.normalizeParticleAmountConfig();
		this.changed();
	}

	/**
	 * Returns whether a fill type is allowed for the orientation.
	 *
	 * @param gateType Type to check.
	 * @param orientation Gate orientation; null treats as vertical.
	 * @return True if its config id is listed and compatible.
	 */
	public boolean isGateTypeAllowed(GateType gateType, GateOrientation orientation)
	{
		if (gateType == null) return false;
		if (!gateType.isCompatibleWith(orientation)) return false;
		String id = gateType.getConfigId();
		boolean horizontal = orientation != null && orientation.isHorizontal();
		if (gateType.isParticleFill())
		{
			return horizontal
				? this.allowedHorizontalGateParticleTypes.contains(id)
				: this.allowedGateParticleTypes.contains(id);
		}
		return horizontal
			? this.allowedHorizontalGateTypes.contains(id)
			: this.allowedGateTypes.contains(id);
	}

	/**
	 * Resolved selectable <em>block</em> fills for UI / creation for the given orientation.
	 *
	 * @param orientation Gate orientation; null treats as vertical.
	 * @return Ordered list of resolved block types (invalid ids omitted).
	 */
	public List<GateType> getSelectableBlockGateTypes(GateOrientation orientation)
	{
		boolean horizontal = orientation != null && orientation.isHorizontal();
		Set<String> ids = horizontal ? this.allowedHorizontalGateTypes : this.allowedGateTypes;
		List<GateType> ret = new ArrayList<>();
		for (String id : ids)
		{
			GateType type = GateTypeResolve.parse(id);
			if (type == null || type.isParticleFill()) continue;
			if (!type.isCompatibleWith(orientation)) continue;
			ret.add(type);
		}
		return ret;
	}

	/**
	 * Resolved selectable <em>particle</em> fills for UI / creation for the given orientation.
	 *
	 * @param orientation Gate orientation; null treats as vertical.
	 * @return Ordered list of resolved particle types (invalid ids omitted).
	 */
	public List<GateType> getSelectableParticleGateTypes(GateOrientation orientation)
	{
		boolean horizontal = orientation != null && orientation.isHorizontal();
		Set<String> ids = horizontal ? this.allowedHorizontalGateParticleTypes : this.allowedGateParticleTypes;
		List<GateType> ret = new ArrayList<>();
		for (String id : ids)
		{
			ParticleGateType type = ParticleGateType.parse(id);
			if (type == null) continue;
			ret.add(type);
		}
		return ret;
	}

	/**
	 * Resolved selectable fills (blocks then particles) for UI / creation for the given orientation.
	 *
	 * @param orientation Gate orientation; null treats as vertical.
	 * @return Ordered list of resolved types (invalid ids omitted).
	 */
	public List<GateType> getSelectableGateTypes(GateOrientation orientation)
	{
		List<GateType> ret = new ArrayList<>();
		ret.addAll(this.getSelectableBlockGateTypes(orientation));
		ret.addAll(this.getSelectableParticleGateTypes(orientation));
		return ret;
	}

	/**
	 * When true, {@link SupportedGateType#WATER} gates place lava in the nether instead of water.
	 * Does not require {@link SupportedGateType#LAVA} to be in the allow-list; that type is separate
	 * for explicitly selectable lava gates (including overworld).
	 */
	private boolean replaceWaterWithLavaInNether = true;
	public boolean isReplaceWaterWithLavaInNether() { return this.replaceWaterWithLavaInNether; }
	public void setReplaceWaterWithLavaInNether(boolean replaceWaterWithLavaInNether)
	{
		this.changed(this.replaceWaterWithLavaInNether, replaceWaterWithLavaInNether);
		this.replaceWaterWithLavaInNether = replaceWaterWithLavaInNether;
	}

	// Floor/ceiling portals (Portal-style). Nether portal fill uses rotated BlockDisplays
	// (client animation can freeze at some camera pitches - BlockDisplay limitation).
	private boolean horizontalGatesEnabled = true;
	public boolean isHorizontalGatesEnabled() { return this.horizontalGatesEnabled; }
	public void setHorizontalGatesEnabled(boolean horizontalGatesEnabled)
	{
		this.changed(this.horizontalGatesEnabled, horizontalGatesEnabled);
		this.horizontalGatesEnabled = horizontalGatesEnabled;
	}

	// Keep player momentum when passing through horizontal gates.
	private boolean horizontalGatesPreserveVelocity = true;
	public boolean isHorizontalGatesPreserveVelocity() { return this.horizontalGatesPreserveVelocity; }
	public void setHorizontalGatesPreserveVelocity(boolean horizontalGatesPreserveVelocity)
	{
		this.changed(this.horizontalGatesPreserveVelocity, horizontalGatesPreserveVelocity);
		this.horizontalGatesPreserveVelocity = horizontalGatesPreserveVelocity;
	}

	/**
	 * When true, living mobs may use gates (wandering, on leads, and as living mounts).
	 * Individual gates may further disable via {@link UGate#isAllowMobs()}.
	 */
	private boolean gatesAllowMobs = true;
	public boolean isGatesAllowMobs() { return this.gatesAllowMobs; }
	public void setGatesAllowMobs(boolean gatesAllowMobs)
	{
		this.changed(this.gatesAllowMobs, gatesAllowMobs);
		this.gatesAllowMobs = gatesAllowMobs;
	}

	/**
	 * When true, non-living vehicles (boats, minecarts, etc.) may use gates.
	 * Individual gates may further disable via {@link UGate#isAllowVehicles()}.
	 * Living mounts are controlled by {@link #isGatesAllowMobs()} instead.
	 */
	private boolean gatesAllowVehicles = true;
	public boolean isGatesAllowVehicles() { return this.gatesAllowVehicles; }
	public void setGatesAllowVehicles(boolean gatesAllowVehicles)
	{
		this.changed(this.gatesAllowVehicles, gatesAllowVehicles);
		this.gatesAllowVehicles = gatesAllowVehicles;
	}

	/**
	 * Spigot backend only: how often to scan loaded-chunk gates for wandering mobs.
	 * Ignored on Paper ({@code EntityMoveEvent} backend). 20 ticks = 1 second. Default 10.
	 */
	private int gatesAllowMobsScanTicks = 10;
	public int getGatesAllowMobsScanTicks() { return this.gatesAllowMobsScanTicks; }
	public void setGatesAllowMobsScanTicks(int gatesAllowMobsScanTicks)
	{
		int sanitized = Math.max(1, gatesAllowMobsScanTicks);
		this.changed(this.gatesAllowMobsScanTicks, sanitized);
		this.gatesAllowMobsScanTicks = sanitized;
	}

	/**
	 * Configured default fill for vertical gates. Blank / invalid falls back to the first
	 * entry in {@link #getSelectableGateTypes(GateOrientation)}.
	 */
	private String defaultGateType = "";
	public String getDefaultGateType() { return this.defaultGateType; }
	public void setDefaultGateType(String defaultGateType)
	{
		String sanitized = defaultGateType == null ? "" : defaultGateType.trim().toUpperCase();
		this.changed(this.defaultGateType, sanitized);
		this.defaultGateType = sanitized;
	}

	/**
	 * Configured default fill for horizontal gates. Blank / invalid falls back to the first
	 * entry in {@link #getSelectableGateTypes(GateOrientation)}.
	 */
	private String defaultHorizontalGateType = "";
	public String getDefaultHorizontalGateType() { return this.defaultHorizontalGateType; }
	public void setDefaultHorizontalGateType(String defaultHorizontalGateType)
	{
		String sanitized = defaultHorizontalGateType == null ? "" : defaultHorizontalGateType.trim().toUpperCase();
		this.changed(this.defaultHorizontalGateType, sanitized);
		this.defaultHorizontalGateType = sanitized;
	}

	/**
	 * Picks the default fill for newly created gates (when the player cannot or need not pick).
	 *
	 * @param orientation Gate orientation.
	 * @param world World the gate is created in (unused; reserved for future preference).
	 * @return An allowed compatible type, or null if none are configured.
	 */
	public GateType resolveDefaultGateType(GateOrientation orientation, World world)
	{
		List<GateType> selectable = this.getSelectableGateTypes(orientation);
		if (selectable.isEmpty()) return null;

		boolean horizontal = orientation != null && orientation.isHorizontal();
		String configuredId = horizontal ? this.defaultHorizontalGateType : this.defaultGateType;
		if (configuredId != null && !configuredId.isEmpty())
		{
			for (GateType type : selectable)
			{
				if (type.getConfigId().equals(configuredId)) return type;
			}
		}

		return selectable.get(0);
	}

	/**
	 * Normalizes allow-list ids: uppercase, resolvable only.
	 *
	 * @param ids Input ids; null becomes empty.
	 * @param horizontal When true, skips types incompatible with horizontal orientation.
	 * @return Sanitized mutable set of config ids.
	 */
	private static Set<String> sanitizeGateTypeIds(Set<String> ids, boolean horizontal)
	{
		Set<String> sanitized = new LinkedHashSet<>();
		if (ids == null) return sanitized;
		for (String raw : ids)
		{
			if (raw == null) continue;
			String id = raw.trim().toUpperCase();
			if (id.isEmpty()) continue;
			GateType type = GateTypeResolve.parse(id);
			if (type == null || type.isParticleFill()) continue;
			if (horizontal && !type.isCompatibleWith(GateOrientation.HORIZONTAL)) continue;
			sanitized.add(type.getConfigId());
		}
		return sanitized;
	}

	/**
	 * Clamps a raw particle amount into the absolute safe range {@code [1, 128]}.
	 *
	 * @param amount Raw value.
	 * @return Clamped value.
	 */
	private static int sanitizeParticleAmountAbsolute(int amount)
	{
		return Math.max(1, Math.min(128, amount));
	}
	
	/**
	 * Ensures min ≤ default ≤ max within the absolute safe range.
	 */
	private void normalizeParticleAmountConfig()
	{
		int min = sanitizeParticleAmountAbsolute(this.gateFillParticleAmountMin);
		int max = sanitizeParticleAmountAbsolute(this.gateFillParticleAmountMax);
		if (max < min) max = min;
		int def = sanitizeParticleAmountAbsolute(this.gateFillParticleAmountDefault);
		def = Math.max(min, Math.min(max, def));
		this.gateFillParticleAmountMin = min;
		this.gateFillParticleAmountMax = max;
		this.gateFillParticleAmountDefault = def;
	}
	
	/**
	 * Clamps a per-gate amount into the configured min/max window.
	 *
	 * @param amount Raw amount.
	 * @return Value in {@code [min, max]}.
	 */
	public int clampParticleAmount(int amount)
	{
		return Math.max(this.gateFillParticleAmountMin, Math.min(this.gateFillParticleAmountMax, amount));
	}

	private int maxarea = 200;
	public int getMaxarea() { return this.maxarea; }
	public void setMaxarea(int maxarea)
	{
		this.changed(this.maxarea, maxarea);
		this.maxarea = maxarea;
	}

	private Map<Material, Integer> blocksrequired = MUtil.map(
		Material.EMERALD_BLOCK, 2
	);
	public Map<Material, Integer> getBlocksrequired() { return new HashMap<>(this.blocksrequired); }
	public void setBlocksrequired(Map<Material, Integer> blocksrequired)
	{
		this.changed(this.blocksrequired, blocksrequired);
		this.blocksrequired = new HashMap<>(blocksrequired);
	}

	private boolean removingCreateToolName = true;
	public boolean isRemovingCreateToolName() { return this.removingCreateToolName; }
	public void setRemovingCreateToolName(boolean removingCreateToolName)
	{
		this.changed(this.removingCreateToolName, removingCreateToolName);
		this.removingCreateToolName = removingCreateToolName;
	}

	private boolean removingCreateToolItem = false;
	public boolean isRemovingCreateToolItem() { return this.removingCreateToolItem; }
	public void setRemovingCreateToolItem(boolean removingCreateToolItem)
	{
		this.changed(this.removingCreateToolItem, removingCreateToolItem);
		this.removingCreateToolItem = removingCreateToolItem;
	}

	private Material materialCreate = Material.CLOCK;
	public Material getMaterialCreate() { return this.materialCreate; }
	public void setMaterialCreate(Material materialCreate)
	{
		this.changed(this.materialCreate, materialCreate);
		this.materialCreate = materialCreate;
	}

	private Material materialInspect = Material.BLAZE_POWDER;
	public Material getMaterialInspect() { return this.materialInspect; }
	public void setMaterialInspect(Material materialInspect)
	{
		this.changed(this.materialInspect, materialInspect);
		this.materialInspect = materialInspect;
	}

	private Material materialManage = Material.BLAZE_ROD;
	public Material getMaterialManage() { return this.materialManage; }
	public void setMaterialManage(Material materialManage)
	{
		this.changed(this.materialManage, materialManage);
		this.materialManage = materialManage;
	}

	// Prevent gate creation in these worlds (by Bukkit world name).
	// Bypassed by creativegates.create.bypassdisabled, override mode, or cg.override.bypass.
	// Existing gates in these worlds can still be used.
	private Set<String> gateCreationDisabledWorlds = new MassiveSet<>();
	public Set<String> getGateCreationDisabledWorlds() { return new MassiveSet<>(this.gateCreationDisabledWorlds); }
	public void setGateCreationDisabledWorlds(Set<String> gateCreationDisabledWorlds)
	{
		this.changed(this.gateCreationDisabledWorlds, gateCreationDisabledWorlds);
		this.gateCreationDisabledWorlds = new MassiveSet<>(gateCreationDisabledWorlds);
	}
	
	/**
	 * True if gate creation is disabled in the named world (unless the player bypasses).
	 *
	 * @param worldName Bukkit world name.
	 * @return True if creation is disabled there.
	 */
	public boolean isGateCreationDisabledIn(String worldName)
	{
		if (worldName == null) return false;
		return this.gateCreationDisabledWorlds.contains(worldName);
	}
	
	// -------------------------------------------- //
	// EXPLOITS
	// -------------------------------------------- //
	
	// Stop players from being trapped in an endless gate loop (e.g. a gate exit placed above another gate).
	// When true, the same sequence of gates can only be repeated twice in rapid succession before it stops teleporting.
	public boolean handleExploitGateLoops = true;
	
	// -------------------------------------------- //
	// NETWORK SCOPE & LIMITS
	// -------------------------------------------- //
	
	/** Default scope for new creates when the player does not override. */
	private String defaultCreateScope = GateScopeType.PLAYER.name();
	public GateScopeType getDefaultCreateScope()
	{
		GateScopeType parsed = GateScopeType.parse(this.defaultCreateScope, GateScopeType.PLAYER);
		if (this.isScopeEnabled(parsed)) return parsed;
		return this.firstEnabledScope(GateScopeType.SHARED, GateScopeType.PLAYER, GateScopeType.GLOBAL, GateScopeType.FACTION);
	}
	public void setDefaultCreateScope(GateScopeType defaultCreateScope)
	{
		GateScopeType next = defaultCreateScope != null ? defaultCreateScope : GateScopeType.PLAYER;
		this.changed(this.defaultCreateScope, next.name());
		this.defaultCreateScope = next.name();
	}
	
	/** Scopes players may create/convert into. Empty/null treated as all scopes. */
	private Set<String> enabledScopes = MUtil.set(
		GateScopeType.PLAYER.name(),
		GateScopeType.SHARED.name(),
		GateScopeType.GLOBAL.name(),
		GateScopeType.FACTION.name()
	);
	public Set<String> getEnabledScopes() { return this.enabledScopes; }
	public void setEnabledScopes(Set<String> enabledScopes)
	{
		this.changed(this.enabledScopes, enabledScopes);
		this.enabledScopes = enabledScopes;
	}
	
	/**
	 * True if the scope is enabled in config (FACTION still needs a team bridge to be offered).
	 *
	 * @param scope Scope type.
	 * @return True when enabled.
	 */
	public boolean isScopeEnabled(GateScopeType scope)
	{
		if (scope == null) return false;
		if (this.enabledScopes == null || this.enabledScopes.isEmpty()) return true;
		for (String raw : this.enabledScopes)
		{
			if (scope == GateScopeType.parse(raw, null)) return true;
		}
		return false;
	}
	
	private GateScopeType firstEnabledScope(GateScopeType... order)
	{
		if (order != null)
		{
			for (GateScopeType scope : order)
			{
				if (this.isScopeEnabled(scope)) return scope;
			}
		}
		return GateScopeType.SHARED;
	}
	
	/**
	 * Display word used in player messaging for FACTION scope (e.g. faction, guild, nation).
	 * Does not rename the FACTION scope id itself.
	 */
	private String factionTerm = "faction";
	public String getFactionTerm() { return this.factionTerm; }
	public void setFactionTerm(String factionTerm)
	{
		this.changed(this.factionTerm, factionTerm);
		this.factionTerm = factionTerm;
	}
	
	/**
	 * When true, FACTION gates must sit in that team's claimed land for create/scope-change,
	 * and travel skips destinations (refuses entry) outside own land. Gates stay in the network.
	 */
	private boolean factionGatesRequireOwnLand = true;
	public boolean isFactionGatesRequireOwnLand() { return this.factionGatesRequireOwnLand; }
	public void setFactionGatesRequireOwnLand(boolean factionGatesRequireOwnLand)
	{
		this.changed(this.factionGatesRequireOwnLand, factionGatesRequireOwnLand);
		this.factionGatesRequireOwnLand = factionGatesRequireOwnLand;
	}
	
	/** Default use-access relations for new FACTION networks. */
	private Set<String> defaultFactionUseRelations = MUtil.set(GateTeamRelation.MEMBER.name());
	public Set<String> getDefaultFactionUseRelations() { return this.defaultFactionUseRelations; }
	public void setDefaultFactionUseRelations(Set<String> defaultFactionUseRelations)
	{
		this.changed(this.defaultFactionUseRelations, defaultFactionUseRelations);
		this.defaultFactionUseRelations = defaultFactionUseRelations;
	}
	
	/**
	 * Default portable ranks allowed to create/manage FACTION gates for a team
	 * ({@link GateTeamRank}: LEADER, OFFICER, MEMBER). Default is leader only.
	 */
	private Set<String> defaultFactionManageRanks = MUtil.set(GateTeamRank.LEADER.name());
	public Set<String> getDefaultFactionManageRanks() { return this.defaultFactionManageRanks; }
	public void setDefaultFactionManageRanks(Set<String> defaultFactionManageRanks)
	{
		this.changed(this.defaultFactionManageRanks, defaultFactionManageRanks);
		this.defaultFactionManageRanks = defaultFactionManageRanks;
	}
	
	/** Default use-access relations for new PLAYER networks (owner always allowed separately). */
	private Set<String> defaultPlayerUseRelations = new MassiveSet<>();
	public Set<String> getDefaultPlayerUseRelations() { return this.defaultPlayerUseRelations; }
	public void setDefaultPlayerUseRelations(Set<String> defaultPlayerUseRelations)
	{
		this.changed(this.defaultPlayerUseRelations, defaultPlayerUseRelations);
		this.defaultPlayerUseRelations = defaultPlayerUseRelations;
	}
	
	/** When true, renaming a gate's network costs XP levels (override bypasses). */
	private boolean networkRenameConsumesXp = false;
	public boolean isNetworkRenameConsumesXp() { return this.networkRenameConsumesXp; }
	public void setNetworkRenameConsumesXp(boolean networkRenameConsumesXp)
	{
		this.changed(this.networkRenameConsumesXp, networkRenameConsumesXp);
		this.networkRenameConsumesXp = networkRenameConsumesXp;
	}
	
	/** Levels charged when {@link #networkRenameConsumesXp} is true. */
	private int networkRenameXpLevels = 1;
	public int getNetworkRenameXpLevels() { return this.networkRenameXpLevels; }
	public void setNetworkRenameXpLevels(int networkRenameXpLevels)
	{
		this.changed(this.networkRenameXpLevels, networkRenameXpLevels);
		this.networkRenameXpLevels = networkRenameXpLevels;
	}
	
	/** Max characters in a new network name; 0 = unlimited. Existing longer networks keep working. */
	private int maxNetworkNameLength = 32;
	public int getMaxNetworkNameLength() { return this.maxNetworkNameLength; }
	public void setMaxNetworkNameLength(int maxNetworkNameLength)
	{
		this.changed(this.maxNetworkNameLength, maxNetworkNameLength);
		this.maxNetworkNameLength = maxNetworkNameLength;
	}
	
	/** When true, override mode also skips limit checks. */
	private boolean overrideBypassesLimits = false;
	public boolean isOverrideBypassesLimits() { return this.overrideBypassesLimits; }
	public void setOverrideBypassesLimits(boolean overrideBypassesLimits)
	{
		this.changed(this.overrideBypassesLimits, overrideBypassesLimits);
		this.overrideBypassesLimits = overrideBypassesLimits;
	}
	
	/** Max PLAYER-scoped gates per player owner; 0 = unlimited. */
	private int maxGatesPerPlayerOwner = 0;
	public int getMaxGatesPerPlayerOwner() { return this.maxGatesPerPlayerOwner; }
	public void setMaxGatesPerPlayerOwner(int maxGatesPerPlayerOwner)
	{
		this.changed(this.maxGatesPerPlayerOwner, maxGatesPerPlayerOwner);
		this.maxGatesPerPlayerOwner = maxGatesPerPlayerOwner;
	}
	
	/** Max distinct PLAYER network names per owner; 0 = unlimited. */
	private int maxNetworksPerPlayer = 0;
	public int getMaxNetworksPerPlayer() { return this.maxNetworksPerPlayer; }
	public void setMaxNetworksPerPlayer(int maxNetworksPerPlayer)
	{
		this.changed(this.maxNetworksPerPlayer, maxNetworksPerPlayer);
		this.maxNetworksPerPlayer = maxNetworksPerPlayer;
	}
	
	/** Max FACTION-scoped gates per team id; 0 = unlimited. */
	private int maxGatesPerFactionOwner = 0;
	public int getMaxGatesPerFactionOwner() { return this.maxGatesPerFactionOwner; }
	public void setMaxGatesPerFactionOwner(int maxGatesPerFactionOwner)
	{
		this.changed(this.maxGatesPerFactionOwner, maxGatesPerFactionOwner);
		this.maxGatesPerFactionOwner = maxGatesPerFactionOwner;
	}
	
	/** Max distinct FACTION network names per team; 0 = unlimited. */
	private int maxNetworksPerFaction = 0;
	public int getMaxNetworksPerFaction() { return this.maxNetworksPerFaction; }
	public void setMaxNetworksPerFaction(int maxNetworksPerFaction)
	{
		this.changed(this.maxNetworksPerFaction, maxNetworksPerFaction);
		this.maxNetworksPerFaction = maxNetworksPerFaction;
	}
	
	/** Max gates on one SHARED network identity; 0 = unlimited. */
	private int maxGatesPerNetworkShared = 0;
	public int getMaxGatesPerNetworkShared() { return this.maxGatesPerNetworkShared; }
	public void setMaxGatesPerNetworkShared(int maxGatesPerNetworkShared)
	{
		this.changed(this.maxGatesPerNetworkShared, maxGatesPerNetworkShared);
		this.maxGatesPerNetworkShared = maxGatesPerNetworkShared;
	}
	
	/** Max gates on one PLAYER network identity; 0 = unlimited. */
	private int maxGatesPerNetworkPlayer = 0;
	public int getMaxGatesPerNetworkPlayer() { return this.maxGatesPerNetworkPlayer; }
	public void setMaxGatesPerNetworkPlayer(int maxGatesPerNetworkPlayer)
	{
		this.changed(this.maxGatesPerNetworkPlayer, maxGatesPerNetworkPlayer);
		this.maxGatesPerNetworkPlayer = maxGatesPerNetworkPlayer;
	}
	
	/** Max gates on one FACTION network identity; 0 = unlimited. */
	private int maxGatesPerNetworkFaction = 0;
	public int getMaxGatesPerNetworkFaction() { return this.maxGatesPerNetworkFaction; }
	public void setMaxGatesPerNetworkFaction(int maxGatesPerNetworkFaction)
	{
		this.changed(this.maxGatesPerNetworkFaction, maxGatesPerNetworkFaction);
		this.maxGatesPerNetworkFaction = maxGatesPerNetworkFaction;
	}
	
	/** Max gates on one GLOBAL network identity; 0 = unlimited. */
	private int maxGatesPerNetworkGlobal = 0;
	public int getMaxGatesPerNetworkGlobal() { return this.maxGatesPerNetworkGlobal; }
	public void setMaxGatesPerNetworkGlobal(int maxGatesPerNetworkGlobal)
	{
		this.changed(this.maxGatesPerNetworkGlobal, maxGatesPerNetworkGlobal);
		this.maxGatesPerNetworkGlobal = maxGatesPerNetworkGlobal;
	}
	
	/** Max SHARED gates a player may create (by creatorId); 0 = unlimited. */
	private int maxSharedGatesCreatedPerPlayer = 0;
	public int getMaxSharedGatesCreatedPerPlayer() { return this.maxSharedGatesCreatedPerPlayer; }
	public void setMaxSharedGatesCreatedPerPlayer(int maxSharedGatesCreatedPerPlayer)
	{
		this.changed(this.maxSharedGatesCreatedPerPlayer, maxSharedGatesCreatedPerPlayer);
		this.maxSharedGatesCreatedPerPlayer = maxSharedGatesCreatedPerPlayer;
	}
	
	/**
	 * Max gates allowed on a single network identity for the given scope.
	 *
	 * @param scope Scope type.
	 * @return Cap, or 0 for unlimited.
	 */
	public int getMaxGatesPerNetwork(GateScopeType scope)
	{
		if (scope == null) return 0;
		switch (scope)
		{
			case SHARED: return this.maxGatesPerNetworkShared;
			case PLAYER: return this.maxGatesPerNetworkPlayer;
			case FACTION: return this.maxGatesPerNetworkFaction;
			case GLOBAL: return this.maxGatesPerNetworkGlobal;
			default: return 0;
		}
	}
}
