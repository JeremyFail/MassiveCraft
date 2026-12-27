package com.massivecraft.creativegates.engine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Recent gate travel for one player, tracked per gate id so that using or leaving one gate never
 * blocks a different one. Times are epoch millis supplied by the caller.
 */
final class GateTravelState
{
	/** Minimum time between any two gate uses. */
	static final long USE_DEBOUNCE_MILLIS = 250L;
	
	/** After arriving at a horizontal gate, how long that gate ignores the player. */
	static final long ARRIVAL_BLOCK_MILLIS = 1000L;
	
	/** After leaving a horizontal gate, how long that gate ignores the player (climb-out bobbing). */
	static final long EXIT_BLOCK_MILLIS = 2500L;
	
	/**
	 * Gate uses closer together than this belong to the same streak. Longer than a fall through the
	 * full world height, so a drop between gates cannot reset the streak.
	 */
	static final long LOOP_WINDOW_MILLIS = 10000L;
	
	/** How many times in a row the same gate sequence may be travelled within one streak. */
	static final int LOOP_MAX_REPEATS = 2;
	
	/** Longest gate sequence that is recognized as a loop. */
	static final int LOOP_MAX_SEQUENCE_LENGTH = 32;
	
	private Long lastUseMillis = null;
	private final Map<String, Long> blockedUntilByGate = new HashMap<>();
	
	/** Gates entered in the current streak, oldest first. */
	private final List<String> streakGateIds = new ArrayList<>();
	private boolean loopMessageSent = false;
	
	/** Horizontal gate the player arrived inside of and has not left yet. */
	private String arrivedInsideGateId = null;
	
	/** Horizontal gate entered during the debounce, to be used once the debounce ends. */
	private String pendingGateId = null;
	
	// -------------------------------------------- //
	// USE
	// -------------------------------------------- //
	
	boolean isDebounced(long now)
	{
		return this.lastUseMillis != null && now - this.lastUseMillis < USE_DEBOUNCE_MILLIS;
	}
	
	void recordUse(String gateId, long now)
	{
		this.expireStreak(now);
		this.streakGateIds.add(gateId);
		if (this.streakGateIds.size() > LOOP_MAX_SEQUENCE_LENGTH * LOOP_MAX_REPEATS) this.streakGateIds.remove(0);
		this.lastUseMillis = now;
		this.pendingGateId = null;
		this.arrivedInsideGateId = null;
	}
	
	// -------------------------------------------- //
	// PER GATE BLOCK
	// -------------------------------------------- //
	
	boolean isBlocked(String gateId, long now)
	{
		Long until = this.blockedUntilByGate.get(gateId);
		return until != null && now < until;
	}
	
	void recordArrival(String gateId, boolean inside, long now)
	{
		this.block(gateId, now, ARRIVAL_BLOCK_MILLIS);
		this.arrivedInsideGateId = inside ? gateId : null;
	}
	
	void recordExit(String gateId, long now)
	{
		this.block(gateId, now, EXIT_BLOCK_MILLIS);
		if (gateId.equals(this.arrivedInsideGateId)) this.arrivedInsideGateId = null;
		if (gateId.equals(this.pendingGateId)) this.pendingGateId = null;
	}
	
	private void block(String gateId, long now, long millis)
	{
		this.blockedUntilByGate.values().removeIf(until -> now >= until);
		this.blockedUntilByGate.merge(gateId, now + millis, Math::max);
	}
	
	// -------------------------------------------- //
	// ARRIVED INSIDE
	// -------------------------------------------- //
	
	boolean hasArrivedInside(String gateId)
	{
		return gateId.equals(this.arrivedInsideGateId);
	}
	
	void clearArrivedInside()
	{
		this.arrivedInsideGateId = null;
	}
	
	// -------------------------------------------- //
	// PENDING ENTRY
	// -------------------------------------------- //
	
	void setPending(String gateId)
	{
		this.pendingGateId = gateId;
	}
	
	/**
	 * Takes the pending entry for this gate once the debounce has ended.
	 *
	 * @return True if the gate should be used now.
	 */
	boolean takePending(String gateId, long now)
	{
		if (!gateId.equals(this.pendingGateId)) return false;
		if (this.isDebounced(now)) return false;
		this.pendingGateId = null;
		return true;
	}
	
	// -------------------------------------------- //
	// LOOP
	// -------------------------------------------- //
	
	/**
	 * Whether using this gate would start yet another repeat of the sequence just travelled, such as
	 * A after A-B-A-B or after A-B-C-A-B-C. Revisiting a gate in a different order is not a loop.
	 */
	boolean isLooping(String gateId, long now)
	{
		this.expireStreak(now);
		int size = this.streakGateIds.size();
		for (int length = 1; length * LOOP_MAX_REPEATS <= size; length++)
		{
			if (!gateId.equals(this.streakGateIds.get(size - length))) continue;
			if (this.endsWithRepeats(length)) return true;
		}
		return false;
	}
	
	/** Whether the streak ends with {@link #LOOP_MAX_REPEATS} identical sequences of this length. */
	private boolean endsWithRepeats(int length)
	{
		int size = this.streakGateIds.size();
		for (int i = size - length * LOOP_MAX_REPEATS; i < size - length; i++)
		{
			if (!this.streakGateIds.get(i).equals(this.streakGateIds.get(i + length))) return false;
		}
		return true;
	}
	
	/**
	 * @return True the first time it is called in a streak, so the player is only told once.
	 */
	boolean takeLoopMessage()
	{
		if (this.loopMessageSent) return false;
		this.loopMessageSent = true;
		return true;
	}
	
	private void expireStreak(long now)
	{
		if (this.lastUseMillis != null && now - this.lastUseMillis < LOOP_WINDOW_MILLIS) return;
		this.streakGateIds.clear();
		this.loopMessageSent = false;
	}
	
}
