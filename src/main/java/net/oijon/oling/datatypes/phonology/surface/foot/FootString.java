package net.oijon.oling.datatypes.phonology.surface.foot;

import java.util.Arrays;

public class FootString {
	private final Foot[] feet;
	private final FootAlignment fa;
	private final FootBinarity fb;
	
	public FootString() {
		feet = new Foot[0];
		fa = FootAlignment.LEFT;
		fb = FootBinarity.BINARY;
	}
	
	public FootString(Foot[] feet) {
		FootBinarity foundBinarity = FootBinarity.BINARY;
		FootAlignment foundAlignment = FootAlignment.LEFT;
		
		if (feet.length > 0) {
			Foot begin = feet[0];
			Foot end = feet[feet.length - 1];
			
			if (begin.getRight() == null) {
				foundAlignment = FootAlignment.RIGHT;
				foundBinarity = FootBinarity.PARSE;
			} else if (end.getRight() == null) {
				foundAlignment = FootAlignment.LEFT;
				foundBinarity = FootBinarity.PARSE;
			}
		}
		// if neither of the two options in the if block, assumes left alignment and binary syllables
		// note that this is somewhat arbitrary, this is just done so there's *something*
		this.feet = Arrays.copyOf(feet, feet.length);
		this.fb = foundBinarity;
		this.fa = foundAlignment;
	}
	
	public FootString(Foot[] feet, FootAlignment fa, FootBinarity fb, boolean isMoraSensitive) {
		this.fa = fa;
		this.fb = fb;
		this.feet = align(feet, fa, fb, isMoraSensitive);
	}
	
	
	// TODO: see if it makes sense to make this static
	/**
	 * Takes an array of feet, and optionally a left over syllable, and aligns it to a given FootAlignment and
	 * FootBinarity. If an alignment creates a leftover syllable, it will set returnSyll to it. It will also set
	 * isReturnSyllLeft if that leftover syllable is meant to be at the left of the foot array. This is very useful
	 * for things like concatenation, where there may be invalid, single mora feet in the middle that are meant to
	 * be a leftover.
	 * @param feet
	 * @param fa
	 * @param fb
	 * @param returnSyll
	 * @param isReturnSyllLeft
	 * @return
	 */
	private Foot[] align(Foot[] feet, FootAlignment fa, FootBinarity fb,
			boolean isMoraSensitive) {
		Foot[] newFeet = new Foot[feet.length];
		
		return newFeet;
	}
}
