package net.oijon.oling.datatypes.phonology.surface.foot;

import java.util.ArrayList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import net.oijon.oling.datatypes.InvalidXMLException;
import net.oijon.oling.datatypes.XMLDatatype;
import net.oijon.oling.datatypes.phonology.Phonology;
import net.oijon.oling.datatypes.phonology.surface.syllable.Stress;
import net.oijon.oling.datatypes.phonology.surface.syllable.Syllable;
import net.oijon.oling.datatypes.phonology.surface.syllable.SyllableString;

public class Foot {
	
	private final Syllable syll1;
	private final Syllable syll2;
	
	public Foot(Syllable syll1) {
		this.syll1 = syll1;
		this.syll2 = null;
	}
	
	public Foot(Syllable syll1, Syllable syll2) {
		this.syll1 = syll1;
		this.syll2 = syll2;
	}
	
	public Foot trochee() {
		if (syll2 != null) {
			return new Foot(syll1.setStress(Stress.PRIMARY), syll2.setStress(Stress.UNSTRESSED));
		} else {
			return new Foot(syll1);
		}
	}
	
	public Foot iambic() {
		if (syll2 != null) {
			return new Foot(syll1.setStress(Stress.UNSTRESSED), syll2.setStress(Stress.PRIMARY));
		} else {
			return new Foot(syll1);
		}
	}
	
	public Syllable getLeft() {
		return syll1;
	}
	
	public Syllable getRight() {
		return syll2;
	}
	
	public SyllableString getSyllables() {
		SyllableString s = new SyllableString();
		s = s.concat(syll1);
		if (syll2 != null) {
			s = s.concat(syll2);
		}
		return s;
	}
	
	/**
	 * Checks if the given foot is a true foot, or if the given foot is instead just a footless syllable put into a
	 * foot when needed for a given datastructure (ex. FootString)
	 * @return true if a real foot, false otherwise
	 */
	public boolean isTrueFoot() {
		return (syll1 != null && syll1.getStress() != Stress.UNSTRESSED) || (syll2 != null);
	}
	
	public static ArrayList<Foot> getFeetFromString(String string, Phonology p) {
		ArrayList<Foot> feet = new ArrayList<>();
		
		SyllableString sylls = new SyllableString(p, string);
		ArrayList<Syllable> lefts = new ArrayList<>();
		ArrayList<Syllable> rights = new ArrayList<>();
		for (int i = 0; i < sylls.length(); i++) {
			if (i % 2 == 0) {
				lefts.add(sylls.syllableAt(i));
			} else {
				rights.add(sylls.syllableAt(i));
			}
		}
		
		// rights will always be smaller than/equal to lefts
		for (int i = 0; i < rights.size(); i++) {
			Foot foot = new Foot(lefts.get(i), rights.get(i));
			feet.add(foot);
		}
		if (lefts.size() > rights.size()) {
			Foot foot = new Foot(lefts.get(rights.size()));
			feet.add(foot);
		}
		
		return feet;
	}
	
	@Override
	public String toString() {
		String returnString = "";
		returnString += syll1.toString();
		if (syll2 != null) {
			returnString += "." + syll2.toString();
		}
		return returnString;
	}

}
