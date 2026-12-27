package com.massivecraft.creativegates.engine.create;

import com.massivecraft.creativegates.CreativeGates;
import com.massivecraft.creativegates.Perm;
import com.massivecraft.creativegates.cmd.CmdCg;
import com.massivecraft.creativegates.engine.EngineGateOverride;
import com.massivecraft.creativegates.engine.PendingGateCreates;
import com.massivecraft.creativegates.entity.GateScopeType;
import com.massivecraft.creativegates.entity.MConf;
import com.massivecraft.creativegates.entity.MPlayer;
import com.massivecraft.creativegates.entity.UGate;
import com.massivecraft.creativegates.entity.UGateColl;
import com.massivecraft.creativegates.gate.fill.GateType;
import com.massivecraft.creativegates.util.FactionTerm;
import com.massivecraft.creativegates.util.GateAccessUtil;
import com.massivecraft.creativegates.util.GateLimitUtil;
import com.massivecraft.creativegates.util.GateScopeUtil;
import com.massivecraft.massivecore.mixin.MixinMessage;
import com.massivecraft.massivecore.ps.PS;
import com.massivecraft.massivecore.util.IdUtil;
import com.massivecraft.massivecore.util.InventoryUtil;
import com.massivecraft.massivecore.util.Txt;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/**
 * Shared gate creation completion after fill type is known.
 */
public final class GateCreate
{
	private GateCreate()
	{
	}
	
	/**
	 * Creates the gate from a pending snapshot and selected fill type.
	 *
	 * @param player Creating player.
	 * @param pending Snapshot.
	 * @param gateType Selected fill.
	 * @return True if the gate was created.
	 */
	public static boolean complete(Player player, PendingGateCreate pending, GateType gateType)
	{
		return complete(player, pending, gateType, MConf.get().getGateFillParticleAmountDefault());
	}
	
	/**
	 * Creates the gate from a pending snapshot, fill type, and particle amount.
	 *
	 * @param player Creating player.
	 * @param pending Snapshot.
	 * @param gateType Selected fill.
	 * @param particleAmount Particle spawn count (used when {@code gateType} is a particle fill).
	 * @return True if the gate was created.
	 */
	public static boolean complete(Player player, PendingGateCreate pending, GateType gateType, int particleAmount)
	{
		if (player == null || pending == null || gateType == null) return false;
		
		PendingGateCreates.get().remove(player);
		
		if (!Perm.CREATE.has(player, MConf.get().verboseCreatePermission)) return false;
		
		GateScopeType scope = MPlayer.get(player).getCreateScope();
		if (scope == GateScopeType.FACTION && !GateScopeUtil.isFactionScopeAvailable())
		{
			MixinMessage.get().messageOne(player, Txt.parse(
				"<b>%s gates are temporarily disabled. Use <h>%s<b> to choose another scope.",
				FactionTerm.capital(),
				CmdCg.get().cmdCgScope.getCommandLine()
			));
			return false;
		}
		if (!GateScopeUtil.isScopeOffered(player, scope, true)) return false;
		
		String networkOwnerId = GateScopeUtil.resolveOwnerIdForCreate(player, scope, true);
		if (networkOwnerId != null && networkOwnerId.isEmpty()) return false;
		
		if (!GateLimitUtil.checkNameLength(player, scope, networkOwnerId, pending.getNetworkId(), null, true)) return false;
		
		String creatorId = IdUtil.getId(player);
		if (!GateLimitUtil.checkCanAdd(player, scope, networkOwnerId, pending.getNetworkId(), creatorId, null, true))
		{
			return false;
		}
		
		if (scope == GateScopeType.FACTION)
		{
			Location landLoc = pending.getExit() != null ? pending.getExit().asBukkitLocation() : player.getLocation();
			if (!GateAccessUtil.isFactionLandOk(networkOwnerId, landLoc))
			{
				MixinMessage.get().messageOne(player, Txt.parse("<b>%s gates must be created in your %s land.", FactionTerm.capital(), FactionTerm.possessive()));
				return false;
			}
		}
		
		if (!player.getUniqueId().equals(pending.getPlayerId())) return false;
		if (!player.getWorld().getName().equals(pending.getWorldName()))
		{
			MixinMessage.get().messageOne(player, Txt.parse("<b>Gate creation cancelled because you changed worlds."));
			return false;
		}
		
		if (MConf.get().isGateCreationDisabledIn(pending.getWorldName())
			&& !EngineGateOverride.canBypassCreationWorldRestriction(player))
		{
			MixinMessage.get().messageOne(player, Txt.parse("<b>Gate creation is disabled in this world."));
			return false;
		}
		
		World world = Bukkit.getWorld(pending.getWorldName());
		if (world == null)
		{
			MixinMessage.get().messageOne(player, Txt.parse("<b>Gate creation cancelled because the world is unavailable."));
			return false;
		}
		
		if (!MConf.get().isGateTypeAllowed(gateType, pending.getOrientation()))
		{
			MixinMessage.get().messageOne(player, Txt.parse("<b>That gate fill is no longer allowed."));
			return false;
		}
		
		for (PS coord : pending.getCoords())
		{
			Block block = world.getBlockAt(coord.getBlockX(), coord.getBlockY(), coord.getBlockZ());
			if (UGate.get(block) != null)
			{
				MixinMessage.get().messageOne(player, Txt.parse("<b>There is no room for a new gate since there is already one here."));
				return false;
			}
		}
		
		for (PS coord : pending.getInteriorCoords())
		{
			Block block = world.getBlockAt(coord.getBlockX(), coord.getBlockY(), coord.getBlockZ());
			if (!CreativeGates.isVoid(block))
			{
				MixinMessage.get().messageOne(player, Txt.parse("<b>The gate frame is no longer clear."));
				return false;
			}
		}
		
		EquipmentSlot hand = pending.getHand() != null ? pending.getHand() : EquipmentSlot.HAND;
		ItemStack currentItem = InventoryUtil.getSlot(player, hand);
		Material createMaterial = MConf.get().getMaterialCreate();
		if (currentItem == null || currentItem.getType() != createMaterial)
		{
			MixinMessage.get().messageOne(player, Txt.parse("<b>Gate creation cancelled because you are no longer holding the create tool."));
			return false;
		}
		
		ItemMeta meta = InventoryUtil.createMeta(currentItem);
		if (!meta.hasDisplayName())
		{
			MixinMessage.get().messageOne(player, Txt.parse("<b>Gate creation cancelled because the create tool is no longer named."));
			return false;
		}
		String networkId = ChatColor.stripColor(meta.getDisplayName());
		if (!pending.getNetworkId().equals(networkId))
		{
			MixinMessage.get().messageOne(player, Txt.parse("<b>Gate creation cancelled because the create tool name changed."));
			return false;
		}
		
		PS exit = pending.getExit();
		if (exit == null)
		{
			MixinMessage.get().messageOne(player, Txt.parse("<b>Gate creation failed because the exit location is missing."));
			return false;
		}
		
		// Populate before attach so a crash mid-create cannot persist a null-exit entity.
		UGate newGate = UGateColl.get().createNewInstance();
		if (newGate == null)
		{
			MixinMessage.get().messageOne(player, Txt.parse("<b>Gate creation failed."));
			return false;
		}
		
		newGate.setCreatorId(creatorId);
		newGate.setNetworkId(pending.getNetworkId());
		newGate.setScopeType(scope);
		newGate.setNetworkOwnerId(networkOwnerId);
		newGate.setChainIndex(UGateColl.get().nextChainIndex(scope, networkOwnerId, pending.getNetworkId()));
		newGate.setExit(exit);
		newGate.setCoords(pending.getCoords());
		newGate.setInteriorCoords(pending.getInteriorCoords());
		newGate.setOrientation(pending.getOrientation());
		newGate.setFillType(gateType);
		if (gateType.isParticleFill())
		{
			newGate.setFillParticleAmount(particleAmount);
		}
		
		if (UGateColl.get().attach(newGate) == null)
		{
			MixinMessage.get().messageOne(player, Txt.parse("<b>Gate creation failed."));
			return false;
		}
		
		try
		{
			newGate.fill();
			newGate.fxKitCreate(player);
			GateAccessUtil.ensureAccess(newGate);
		}
		catch (RuntimeException ex)
		{
			ex.printStackTrace();
			newGate.destroy();
			MixinMessage.get().messageOne(player, Txt.parse("<b>Gate creation failed."));
			return false;
		}
		
		MixinMessage.get().messageOne(player, Txt.parse(
			"<g>A <h>%s<g> \"<h>%s<g>\" gate takes form in front of you.",
			scope.name(),
			pending.getNetworkId()
		));
		
		applyCreateToolCost(player, hand, currentItem, createMaterial);
		return true;
	}
	
	public static void cancel(Player player, boolean message)
	{
		PendingGateCreate removed = PendingGateCreates.get().remove(player);
		if (removed == null) return;
		if (message)
		{
			MixinMessage.get().messageOne(player, Txt.parse("<i>Gate creation cancelled."));
		}
	}
	
	private static void applyCreateToolCost(Player player, EquipmentSlot hand, ItemStack currentItem, Material createMaterial)
	{
		if (MConf.get().isRemovingCreateToolItem())
		{
			decreaseOne(player, hand, currentItem);
			MixinMessage.get().messageOne(player, Txt.parse("<i>The %s disappears.", Txt.getMaterialName(createMaterial)));
		}
		else if (MConf.get().isRemovingCreateToolName())
		{
			decreaseOne(player, hand, currentItem);
			
			ItemStack newItemUnnamed = new ItemStack(currentItem);
			ItemMeta newItemUnnamedMeta = InventoryUtil.createMeta(newItemUnnamed);
			newItemUnnamedMeta.setDisplayName(null);
			newItemUnnamed.setItemMeta(newItemUnnamedMeta);
			newItemUnnamed.setAmount(1);
			if (player.getInventory().addItem(newItemUnnamed).size() > 0)
			{
				player.getWorld().dropItemNaturally(player.getLocation(), newItemUnnamed);
			}
			
			InventoryUtil.updateSoon(player);
			MixinMessage.get().messageOne(player, Txt.parse("<i>The %s seems to have lost it's power.", Txt.getMaterialName(createMaterial)));
		}
	}
	
	private static void decreaseOne(Player player, EquipmentSlot hand, ItemStack currentItem)
	{
		ItemStack newItem = new ItemStack(currentItem);
		newItem.setAmount(newItem.getAmount() - 1);
		InventoryUtil.setSlot(player, newItem, hand);
	}
}
