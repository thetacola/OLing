package net.oijon.oling.datatypes.phonology.surface.syllable;

import net.oijon.oling.datatypes.language.Language;
import net.oijon.oling.datatypes.phonology.Phonology;
import net.oijon.oling.datatypes.phonology.surface.sound.SoundString;
import net.oijon.oling.info.Info;
import net.oijon.olog.Log;

public class Syllable {

	final static Log log = Info.log;
	
	private final SoundString onset;
	private final SoundString nucleus;
	private final SoundString coda;
	private final Phonology linkedPhono;
	private final Stress stress;

	// TODO: add various levels of stress

	private int nucleusWeight = 0;
	private int codaWeight = 0;

	public Syllable() {
		this.onset = new SoundString();
		this.nucleus = new SoundString();
		this.coda = new SoundString();
		this.linkedPhono = Language.NULL.getPhono();
		this.stress = Stress.UNSTRESSED;
	}
	
	public Syllable(SoundString onset, SoundString nucleus, SoundString coda, Phonology p, Stress stress) {
		this.onset = onset;
		this.nucleus = nucleus;
		this.coda = coda;
		this.linkedPhono = p;
		this.stress = stress;
		
		this.nucleusWeight = p.getMoraicRuleset().getNucleusWeight(nucleus);
		this.codaWeight = p.getMoraicRuleset().getCodaWeight(coda);
	}
	
	public int getMoraicWeight() {
		return nucleusWeight + codaWeight;
	}

	public SoundString getOnset() {
		return onset;
	}

	public Syllable setOnset(SoundString onset) {
		return new Syllable(onset, this.nucleus, this.coda, this.linkedPhono, this.stress);
	}

	public SoundString getNucleus() {
		return nucleus;
	}

	public Syllable setNucleus(SoundString nucleus) {
		return new Syllable(this.onset, nucleus, this.coda, this.linkedPhono, this.stress);
	}

	public SoundString getCoda() {
		return coda;
	}

	public Syllable setCoda(SoundString coda) {
		return new Syllable(this.onset, this.nucleus, coda, this.linkedPhono, this.stress);
	}
	
	public Stress getStress() {
		return stress;
	}
	
	public Syllable setStress(Stress stress) {
		return new Syllable(this.onset, this.nucleus, this.coda, this.linkedPhono, stress);
	}

	@Override
	public String toString() {
		String returnString = "";
		returnString += onset.toString();
		returnString += nucleus.toString();
		returnString += coda.toString();
		return returnString;
	}
}
