package com.massivecraft.creativegates.util;

import com.massivecraft.creativegates.Perm;
import com.massivecraft.creativegates.entity.GateScopeType;
import com.massivecraft.creativegates.entity.UGate;
import com.massivecraft.creativegates.integration.team.TeamBridge;
import com.massivecraft.creativegates.integration.team.TeamBridgeRegistry;
import com.massivecraft.massivecore.MassiveException;
import com.massivecraft.massivecore.collections.MassiveList;
import com.massivecraft.massivecore.mixin.MixinMessage;
import com.massivecraft.massivecore.util.IdData;
import com.massivecraft.massivecore.util.IdUtil;
import com.massivecraft.massivecore.util.MUtil;
import com.massivecraft.massivecore.util.Txt;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.permissions.Permissible;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Scope permission and owner-resolution helpers for create/convert.
 */
public final class GateScopeUtil
{
	/** Display / cycle order for create preference and manage pickers. */
	private static final GateScopeType[] SCOPE_ORDER = {
		GateScopeType.PLAYER,
		GateScopeType.SHARED,
		GateScopeType.FACTION,
		GateScopeType.GLOBAL
	};
	
	private GateScopeUtil()
	{
	}
	
	/**
	 * Scopes the player may create/convert into, in UI order.
	 *
	 * @param player Actor.
	 * @return Offered scopes; never null (may be empty).
	 */
	public static List<GateScopeType> listOfferedScopes(Player player)
	{
		if (player == null) return Collections.emptyList();
		List<GateScopeType> out = new MassiveList<>();
		for (GateScopeType scope : SCOPE_ORDER)
		{
			if (isScopeOffered(player, scope, false)) out.add(scope);
		}
		return out;
	}
	
	/**
	 * Scope-specific create permission for the given scope.
	 *
	 * @param scope Scope type.
	 * @return Matching perm, or null if scope is null.
	 */
	public static Perm getCreatePerm(GateScopeType scope)
	{
		if (scope == null) return null;
		switch (scope)
		{
			case SHARED: return Perm.CREATE_SCOPE_SHARED;
			case PLAYER: return Perm.CREATE_SCOPE_PLAYER;
			case FACTION: return Perm.CREATE_SCOPE_FACTION;
			case GLOBAL: return Perm.CREATE_SCOPE_GLOBAL;
			default: return null;
		}
	}
	
	/**
	 * True if FACTION scope can be offered (a team bridge is active).
	 *
	 * @return True when a factions/teams integration is available.
	 */
	public static boolean isFactionScopeAvailable()
	{
		TeamBridge bridge = TeamBridgeRegistry.getActive();
		return bridge != null && bridge.isAvailable();
	}
	
	/**
	 * True when the gate's owning team can currently be resolved. Always true for non-FACTION gates.
	 * False means the gate is disabled, not that it should be removed: the provider may be down or still loading.
	 *
	 * @param gate Gate to check.
	 * @return True if the gate is operational.
	 */
	public static boolean isFactionResolvable(UGate gate)
	{
		if (gate == null) return false;
		if (gate.getScopeType() != GateScopeType.FACTION) return true;
		if (!isFactionScopeAvailable()) return false;
		try
		{
			return TeamBridgeRegistry.getActive().teamExists(gate.getNetworkOwnerId());
		}
		catch (Throwable t)
		{
			return false;
		}
	}
	
	/**
	 * Tells the recipient why a FACTION gate is disabled (see {@link #isFactionResolvable(UGate)}).
	 *
	 * @param sender Recipient; ignored if null.
	 */
	public static void tellFactionUnresolvable(CommandSender sender)
	{
		if (sender == null) return;
		String message = isFactionScopeAvailable()
			? Txt.parse("<b>This %s gate is disabled because its %s could not be found.", FactionTerm.get(), FactionTerm.get())
			: Txt.parse("<b>%s gates are temporarily disabled.", FactionTerm.capital());
		MixinMessage.get().messageOne(sender, message);
	}
	
	/**
	 * True if the scope is currently selectable for create/convert (perms + bridge for FACTION).
	 *
	 * @param permissible Actor.
	 * @param scope Target scope.
	 * @param verbose Whether to message on deny.
	 * @return True if the scope may be used.
	 */
	public static boolean isScopeOffered(Permissible permissible, GateScopeType scope, boolean verbose)
	{
		if (scope == null) return false;
		if (!com.massivecraft.creativegates.entity.MConf.get().isScopeEnabled(scope))
		{
			if (verbose && permissible instanceof CommandSender)
			{
				MixinMessage.get().messageOne((CommandSender) permissible, Txt.parse("<b>Scope <h>%s<b> is disabled on this server.", scope.name()));
			}
			return false;
		}
		if (scope == GateScopeType.FACTION)
		{
			if (!isFactionScopeAvailable())
			{
				if (verbose && permissible instanceof CommandSender)
				{
					MixinMessage.get().messageOne((CommandSender) permissible, Txt.parse("<b>%s scope is not available.", FactionTerm.capital()));
				}
				return false;
			}
			// Skip FACTION in create/cycle UI when the actor is not in a team.
			if (permissible instanceof Player)
			{
				TeamBridge bridge = TeamBridgeRegistry.getActive();
				String teamId = bridge != null ? bridge.getTeamId((Player) permissible) : null;
				if (teamId == null || teamId.isEmpty())
				{
					if (verbose)
					{
						MixinMessage.get().messageOne((Player) permissible, Txt.parse("<b>You must be in a %s to use %s scope.", FactionTerm.get(), FactionTerm.get()));
					}
					return false;
				}
			}
		}
		return hasCreateScopePerm(permissible, scope, verbose);
	}
	
	/**
	 * True if the permissible may create/convert into the scope (permission only).
	 *
	 * @param permissible Actor.
	 * @param scope Target scope.
	 * @param verbose Whether to message on deny.
	 * @return True if permitted.
	 */
	public static boolean hasCreateScopePerm(Permissible permissible, GateScopeType scope, boolean verbose)
	{
		Perm perm = getCreatePerm(scope);
		if (perm == null) return false;
		return perm.has(permissible, verbose);
	}
	
	/**
	 * Resolves network owner id for a create under the given scope for the player.
	 * Returns null for GLOBAL/SHARED. For FACTION requires an active bridge and team.
	 *
	 * @param player Creating player.
	 * @param scope Target scope.
	 * @param messageOnFail Whether to message failures.
	 * @return Owner id, empty string means validation failed, or null for no-owner scopes.
	 */
	public static String resolveOwnerIdForCreate(Player player, GateScopeType scope, boolean messageOnFail)
	{
		if (player == null || scope == null) return "";
		if (!scope.requiresOwnerId()) return null;
		
		if (scope == GateScopeType.PLAYER)
		{
			return IdUtil.getId(player);
		}
		
		if (!isFactionScopeAvailable())
		{
			if (messageOnFail)
			{
				MixinMessage.get().messageOne(player, Txt.parse("<b>%s scope is not available.", FactionTerm.capital()));
			}
			return "";
		}
		TeamBridge bridge = TeamBridgeRegistry.getActive();
		
		String teamId = bridge.getTeamId(player);
		if (teamId == null || teamId.isEmpty())
		{
			if (messageOnFail)
			{
				MixinMessage.get().messageOne(player, Txt.parse("<b>You must be in a %s to create a %s network.", FactionTerm.get(), FactionTerm.get()));
			}
			return "";
		}
		
		if (!bridge.canCreate(player, teamId))
		{
			if (messageOnFail)
			{
				MixinMessage.get().messageOne(player, Txt.parse("<b>You may not create gates for that %s.", FactionTerm.get()));
			}
			return "";
		}
		
		return teamId;
	}
	
	/**
	 * Turns a typed network owner (name or id) into the owner id to store.
	 * Names must never be stored: gates only link when their owner ids are equal.
	 *
	 * @param scope Destination scope.
	 * @param ownerArg Typed owner; null, "auto" or "me" means the acting player's own id.
	 * @return Owner id, or null when it should be taken from the acting player or the scope has no owner.
	 * @throws MassiveException If no such player or faction is known.
	 */
	public static String resolveOwnerArg(GateScopeType scope, String ownerArg) throws MassiveException
	{
		if (scope == null || !scope.requiresOwnerId()) return null;
		if (ownerArg == null || ownerArg.equalsIgnoreCase("auto") || ownerArg.equalsIgnoreCase("me")) return null;
		
		boolean player = scope == GateScopeType.PLAYER;
		String ownerId = player ? resolvePlayerId(ownerArg) : resolveTeamId(ownerArg);
		if (ownerId == null)
		{
			throw new MassiveException().addMsg("<b>No %s found for <h>%s<b>.", player ? "player" : FactionTerm.get(), ownerArg);
		}
		return ownerId;
	}
	
	/**
	 * Id of a known player, by name or UUID.
	 *
	 * @param nameOrId Player name or UUID.
	 * @return Player id, or null if unknown.
	 */
	public static String resolvePlayerId(String nameOrId)
	{
		if (nameOrId == null || nameOrId.isEmpty()) return null;
		// Not IdUtil.getName: it returns unknown input as is, so faction ids would pass as players.
		IdData data = IdUtil.getData(normalizeUuid(nameOrId));
		if (data == null || data.getId() == null || !MUtil.isUuid(data.getId())) return null;
		return data.getId();
	}
	
	/**
	 * Id of an existing faction/team, by name or id.
	 *
	 * @param nameOrId Faction/team name or id.
	 * @return Team id, or null if unknown or no provider is available.
	 */
	public static String resolveTeamId(String nameOrId)
	{
		if (nameOrId == null || nameOrId.isEmpty() || !isFactionScopeAvailable()) return null;
		return TeamBridgeRegistry.getActive().resolveTeamId(normalizeUuid(nameOrId));
	}
	
	/** Ids are stored in lower case, so typed UUIDs must match that. Other text is unchanged. */
	private static String normalizeUuid(String text)
	{
		return MUtil.isUuid(text) ? text.toLowerCase(Locale.ROOT) : text;
	}
	
	/**
	 * Human-readable owner label for inspect/manage.
	 *
	 * @param scope Scope type.
	 * @param networkOwnerId Owner id or null.
	 * @return Display string.
	 */
	public static String describeOwner(GateScopeType scope, String networkOwnerId)
	{
		if (scope == null) scope = GateScopeType.SHARED;
		switch (scope)
		{
			case GLOBAL:
				return "server";
			case SHARED:
				return "shared";
			case PLAYER:
			{
				String name = IdUtil.getName(networkOwnerId);
				return name != null && !name.isEmpty() ? name : String.valueOf(networkOwnerId);
			}
			case FACTION:
			{
				TeamBridge bridge = TeamBridgeRegistry.getActive();
				if (bridge != null && networkOwnerId != null)
				{
					String display = bridge.getTeamDisplayName(networkOwnerId);
					if (display != null && !display.isEmpty()) return display;
				}
				return networkOwnerId != null ? networkOwnerId : ("unknown " + FactionTerm.get());
			}
			default:
				return "unknown";
		}
	}
	
	/**
	 * True if the player may convert this gate into a different offered scope.
	 *
	 * @param player Actor.
	 * @param gate Gate being managed.
	 * @return True when a scope picker/button should be shown.
	 */
	public static boolean canChangeGateScope(Player player, UGate gate)
	{
		if (player == null || gate == null) return false;
		if (!com.massivecraft.creativegates.engine.EngineGateOverride.canManage(player, gate)) return false;
		GateScopeType current = gate.getScopeType();
		for (GateScopeType scope : listOfferedScopes(player))
		{
			if (scope != current) return true;
		}
		return false;
	}
	
	/**
	 * Next scope after {@code current} that the player may create/convert into.
	 *
	 * @param player Actor.
	 * @param current Current scope (may be null).
	 * @return Next offered scope, or null if none.
	 */
	public static GateScopeType nextOfferedScope(Player player, GateScopeType current)
	{
		if (player == null) return null;
		int start = 0;
		if (current != null)
		{
			for (int i = 0; i < SCOPE_ORDER.length; i++)
			{
				if (SCOPE_ORDER[i] == current)
				{
					start = i;
					break;
				}
			}
		}
		for (int offset = 1; offset <= SCOPE_ORDER.length; offset++)
		{
			GateScopeType next = SCOPE_ORDER[(start + offset) % SCOPE_ORDER.length];
			if (!isScopeOffered(player, next, false)) continue;
			return next;
		}
		return null;
	}
	
	/**
	 * Cycles create-scope preference for the player among scopes they may use.
	 *
	 * @param player Player.
	 * @return Newly selected scope, or null if none available.
	 */
	public static GateScopeType cycleCreateScope(Player player)
	{
		if (player == null) return null;
		com.massivecraft.creativegates.entity.MPlayer mplayer = com.massivecraft.creativegates.entity.MPlayer.get(player);
		GateScopeType current = mplayer.getCreateScope();
		GateScopeType next = nextOfferedScope(player, current);
		if (next == null) return current;
		mplayer.setCreateScope(next);
		return next;
	}
	
	/**
	 * Messages the sender about a selected create scope.
	 *
	 * @param sender Recipient.
	 * @param scope Selected scope.
	 */
	public static void tellCreateScope(CommandSender sender, GateScopeType scope)
	{
		if (sender == null || scope == null) return;
		MixinMessage.get().messageOne(sender, Txt.parse("<i>Create scope set to <h>%s<i>.", scope.name()));
	}
}
