package net.oijon.oling.datatypes.phonology;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.oijon.oling.datatypes.phonology.feature.Feature;
import net.oijon.oling.datatypes.phonology.feature.FeatureLevel;
import net.oijon.oling.datatypes.phonology.surface.sound.Sound;
import net.oijon.oling.datatypes.phonology.surface.sound.SoundString;

public class MoraicRuleset {

	// TODO: revisit if onset should universally be considered weightless
	// in typical moraic theory it is, though some language like pirahã supposedly have onset moraic weight (at least, anecdotally)
	
	private ArrayList<Feature> nucleusFeatures = new ArrayList<>();
	private MoraicType nucleusType = MoraicType.NONE;
	private ArrayList<Feature> codaFeatures = new ArrayList<>();
	private MoraicType codaType = MoraicType.NONE;
	
	// A default moraic ruleset, assigning weight based off the count of both nucleus and coda, along with the long vowel feature
	public static final MoraicRuleset DEFAULT = new MoraicRuleset(
			MoraicType.BOTH,
			new ArrayList<Feature>(List.of(new Feature("long", true, FeatureLevel.OTHER))),
			MoraicType.COUNT,
			new ArrayList<Feature>()
	);
	
	public MoraicRuleset(MoraicType nucleusType, ArrayList<Feature> nucleusFeatures,
			MoraicType codaType, ArrayList<Feature> codaFeatures) {
		for (Feature f : nucleusFeatures) {
			this.nucleusFeatures.add(new Feature(f.getName(), f.getValue(), FeatureLevel.OTHER));
		}
		for (Feature f : codaFeatures) {
			this.nucleusFeatures.add(new Feature(f.getName(), f.getValue(), FeatureLevel.OTHER));
		}
	}
	
	public MoraicType getNucleusType() {
		return nucleusType;
	}
	
	public void setNucleusType(MoraicType nucleusType) {
		this.nucleusType = nucleusType;
	}
	
	public MoraicType getCodaType() {
		return codaType;
	}
	
	public void setCodaType(MoraicType codaType) {
		this.codaType = codaType;
	}
	
	public ArrayList<Feature> getNucleusFeatures() {
		ArrayList<Feature> feats = new ArrayList<>();
		for (Feature f : this.nucleusFeatures) {
			feats.add(new Feature(f.getName(), f.getValue(), FeatureLevel.OTHER));
		}
		return feats;
	}
	
	public ArrayList<Feature> getCodaFeatures() {
		ArrayList<Feature> feats = new ArrayList<>();
		for (Feature f : this.codaFeatures) {
			feats.add(new Feature(f.getName(), f.getValue(), FeatureLevel.OTHER));
		}
		return feats;
	}
	
	public void addNucleusFeature(Feature f) {
		nucleusFeatures.add(f);
	}
	
	public void addCodaFeature(Feature f) {
		codaFeatures.add(f);
	}
	
	public void setNucleusFeatures(ArrayList<Feature> nucleusFeatures) {
		this.nucleusFeatures.clear();
		for (Feature f : nucleusFeatures) {
			this.nucleusFeatures.add(new Feature(f.getName(), f.getValue(), FeatureLevel.OTHER));
		}
	}
	
	public void setCodaFeatures(ArrayList<Feature> codaFeatures) {
		this.codaFeatures.clear();
		for (Feature f : codaFeatures) {
			this.codaFeatures.add(new Feature(f.getName(), f.getValue(), FeatureLevel.OTHER));
		}
	}
	
	public int getNucleusWeight(SoundString ss) {
		return getWeight(ss, nucleusType, nucleusFeatures);
	}
	
	public int getCodaWeight(SoundString ss) {
		return getWeight(ss, codaType, codaFeatures);
	}
	
	private int getWeight(SoundString ss, MoraicType type, ArrayList<Feature> features) {
		int count = 0;
		for (Sound s : ss) {
			if (type == MoraicType.COUNT || type == MoraicType.BOTH) {
				count++;
			}
			if (type == MoraicType.FEATURE || type == MoraicType.BOTH) {
				for (Feature f : features) {
					Feature comp = s.getFeatures().get(f.getName());
					if (comp != null) {
						if (comp.getValue() == f.getValue()) {
							count++;
						}
					}
				}
			}
		}
		return count;
	}
	
}
