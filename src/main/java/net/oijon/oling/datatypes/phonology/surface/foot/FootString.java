package net.oijon.oling.datatypes.phonology.surface.foot;

import java.util.Arrays;

import net.oijon.oling.datatypes.phonology.surface.syllable.Syllable;
import net.oijon.oling.datatypes.phonology.surface.syllable.SyllableString;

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
	
	
	// TODO: solve this via the optimality theory calculator once that's implemented
	private Foot[] align(Foot[] feet, FootAlignment fa, FootBinarity fb,
			boolean isMoraSensitive) {
		if (isMoraSensitive) {
			return alignMora(feet, fa, fb);
		} else {
			return alignSyll(feet, fa, fb);
		}
	}
	
	private Foot[] alignSyll(Foot[] feet, FootAlignment fa, FootBinarity fb) {
		Foot[] newFeet = new Foot[feet.length];
		
		return newFeet;
	}
	
	private Foot[] alignMora(Foot[] feet, FootAlignment fa, FootBinarity fb) {
		Foot[] newFeet = new Foot[feet.length];
		SyllableString ss = new SyllableString();
		for (Foot f : feet) {
			ss = ss.concat(f.getSyllables());
		}
		// TODO: trochee/iamb
		if (fa == FootAlignment.LEFT) {
			int currentMorae = 0;
			Foot currentFoot;
			boolean partial = false;
			for (int i = 0; i < ss.length(); i++) {
				Syllable s = ss.syllableAt(i);
				if (!partial) {
					
				} else {
					
				}
			}
		} else {
			
		}
		
		return newFeet;
	}
}
