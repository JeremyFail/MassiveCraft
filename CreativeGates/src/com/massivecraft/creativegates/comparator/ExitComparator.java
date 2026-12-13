package com.massivecraft.creativegates.comparator;

import com.massivecraft.creativegates.entity.UGate;
import com.massivecraft.massivecore.ps.PS;

import java.util.Comparator;

public class ExitComparator implements Comparator<UGate>
{
	// -------------------------------------------- //
	// INSTANCE & CONSTRUCT
	// -------------------------------------------- //
	
	private static ExitComparator i = new ExitComparator();
	public static ExitComparator get() { return i; }
	public ExitComparator() {}
	
	// -------------------------------------------- //
	// OVERRIDE
	// -------------------------------------------- //
	
	@Override
	public int compare(UGate o1, UGate o2)
	{
		PS e1 = o1.getExit();
		PS e2 = o2.getExit();
		if (e1 == null && e2 == null) return 0;
		if (e1 == null) return -1;
		if (e2 == null) return 1;
		return e1.compareTo(e2);
	}

}
