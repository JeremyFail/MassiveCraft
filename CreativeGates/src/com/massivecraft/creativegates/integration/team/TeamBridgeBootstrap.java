package com.massivecraft.creativegates.integration.team;

/**
 * Refreshes {@link TeamBridgeRegistry} with priority Factions -> TeamsAPI -> FactionsBridge.
 */
public final class TeamBridgeBootstrap
{
	private TeamBridgeBootstrap()
	{
	}
	
	/**
	 * Recomputes and stores the active team bridge.
	 * Called repeatedly by the integrations, so lower priorities are only probed when needed.
	 *
	 * @return Active bridge or null.
	 */
	public static TeamBridge refresh()
	{
		TeamBridge factions = null;
		try
		{
			// Check the plugin first so forks named "Factions" never load our Factions classes.
			if (IntegrationFactions.isMassiveCraftFactionsEnabled() && TeamBridgeFactions.get().isAvailable())
			{
				factions = TeamBridgeFactions.get();
			}
		}
		catch (Throwable ignored)
		{
			factions = null;
		}
		// If Factions is enabled and the Factions bridge is available, use it.
		if (factions != null) return TeamBridgeRegistry.select(factions, null, null);
		
		TeamBridge teams = null;
		try
		{
			teams = TeamBridgeTeamsApi.tryCreate();
		}
		catch (Throwable ignored)
		{
			teams = null;
		}
		// If TeamsAPI is enabled and the TeamsAPI bridge is available, use it.
		if (teams != null) return TeamBridgeRegistry.select(null, teams, null);
		
		TeamBridge bridge = null;
		try
		{
			bridge = TeamBridgeFactionsBridgePlugin.tryCreate();
		}
		catch (Throwable ignored)
		{
			bridge = null;
		}
		// If FactionsBridge is enabled and the FactionsBridge bridge is available, use it.
		return TeamBridgeRegistry.select(null, null, bridge);
	}
}
