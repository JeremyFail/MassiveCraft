package com.massivecraft.creativegates.integration.team;

import cc.javajobs.factionsbridge.bridge.events.FactionDisbandEvent;
import cc.javajobs.factionsbridge.bridge.infrastructure.struct.Faction;
import com.massivecraft.creativegates.entity.UGateColl;
import com.massivecraft.massivecore.Engine;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;

/**
 * Destroys FACTION-scoped gates when a faction is disbanded through FactionsBridge.
 */
public class EngineFactionsBridgeDisband extends Engine
{
	private static EngineFactionsBridgeDisband i = new EngineFactionsBridgeDisband();
	public static EngineFactionsBridgeDisband get() { return i; }
	
	/**
	 * FactionsBridge fires this before the faction is removed, and the provider's own event may still be
	 * cancelled afterwards. Wait a tick and confirm the faction is gone before removing its gates.
	 *
	 * @param event Disband event.
	 */
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onDisband(FactionDisbandEvent event)
	{
		// Higher-priority providers handle their own disbands.
		if (!(TeamBridgeRegistry.getActive() instanceof TeamBridgeFactionsBridgePlugin)) return;
		
		Faction faction = event.getFaction();
		if (faction == null) return;
		String factionId = faction.getId();
		if (factionId == null || factionId.isEmpty()) return;
		
		Bukkit.getScheduler().runTask(this.getPlugin(), () -> {
			TeamBridge bridge = TeamBridgeRegistry.getActive();
			if (!(bridge instanceof TeamBridgeFactionsBridgePlugin) || !bridge.isAvailable()) return;
			if (bridge.teamExists(factionId)) return;
			UGateColl.get().destroyFactionGatesForTeam(factionId);
		});
	}
}
