package com.massivecraft.creativegates.integration.team;

import com.massivecraft.massivecore.Engine;
import com.massivecraft.massivecore.Integration;
import com.massivecraft.massivecore.MassivePlugin;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

/**
 * Soft MassiveCraft Factions integration (disband cleanup + bridge priority).
 */
public class IntegrationFactions extends Integration
{
	private static final String PLUGIN_NAME = "Factions";
	
	private static IntegrationFactions i = new IntegrationFactions();
	public static IntegrationFactions get() { return i; }
	private IntegrationFactions()
	{
		this.setPluginName(PLUGIN_NAME);
		this.setPredicate(integration -> isMassiveCraftFactionsEnabled());
	}
	
	/**
	 * True when the enabled "Factions" plugin is MassiveCraft Factions.
	 * FactionsUUID and other forks share the plugin name, but only ours is a {@link MassivePlugin}.
	 *
	 * @return True if MassiveCraft Factions is enabled.
	 */
	public static boolean isMassiveCraftFactionsEnabled()
	{
		Plugin plugin = Bukkit.getPluginManager().getPlugin(PLUGIN_NAME);
		return plugin instanceof MassivePlugin && plugin.isEnabled();
	}
	
	@Override
	public Engine getEngine()
	{
		return EngineFactionsDisband.get();
	}
	
	@Override
	public void setIntegrationActiveInner(boolean active)
	{
		TeamBridgeBootstrap.refresh();
	}
	
	@Override
	public void run()
	{
		super.run();
		if (this.isIntegrationActive()) TeamBridgeBootstrap.refresh();
	}
}
