package com.massivecraft.creativegates.integration.team;

import com.massivecraft.massivecore.Engine;
import com.massivecraft.massivecore.Integration;

/**
 * Soft FactionsBridge plugin integration for FACTION scope as lowest priority.
 */
public class IntegrationFactionsBridge extends Integration
{
	private static IntegrationFactionsBridge i = new IntegrationFactionsBridge();
	public static IntegrationFactionsBridge get() { return i; }
	private IntegrationFactionsBridge()
	{
		this.setPluginName("FactionsBridge");
	}
	
	@Override
	public Engine getEngine()
	{
		return EngineFactionsBridgeDisband.get();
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
		// The FactionsBridge API may become ready some time after the plugin enables.
		if (this.isIntegrationActive())
		{
			TeamBridgeBootstrap.refresh();
		}
	}
}
